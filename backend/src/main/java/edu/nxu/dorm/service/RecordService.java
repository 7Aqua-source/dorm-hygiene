package edu.nxu.dorm.service;

import edu.nxu.dorm.common.BusinessException;
import edu.nxu.dorm.common.PageResult;
import edu.nxu.dorm.common.ScoreCalculator;
import edu.nxu.dorm.dto.DetailRequest;
import edu.nxu.dorm.dto.RecordRequest;
import edu.nxu.dorm.entity.CheckItem;
import edu.nxu.dorm.entity.DeductionDetail;
import edu.nxu.dorm.entity.InspectionRecord;
import edu.nxu.dorm.entity.InspectionTask;
import edu.nxu.dorm.entity.Room;
import edu.nxu.dorm.entity.Student;
import edu.nxu.dorm.entity.SysUser;
import edu.nxu.dorm.repository.AppealRepository;
import edu.nxu.dorm.repository.CheckItemRepository;
import edu.nxu.dorm.repository.DeductionDetailRepository;
import edu.nxu.dorm.repository.InspectionRecordRepository;
import edu.nxu.dorm.repository.InspectionTaskRepository;
import edu.nxu.dorm.repository.RectificationRepository;
import edu.nxu.dorm.repository.RoomRepository;
import edu.nxu.dorm.repository.StudentRepository;
import edu.nxu.dorm.repository.SysUserRepository;
import edu.nxu.dorm.vo.RecordVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 检查记录核心服务（API-05 ~ API-09，功能 F06—F11、F13）：
 * 1）数据范围：学生只看本房间、检查员只看本人、辅导员只看本院系、管理员看全校，越权统一抛 403；
 * 2）得分与等级一律服务端计算，前端传的分数不采信；
 * 3）编辑前清空旧明细再插入新明细，保证扣分合计与明细永远对得上。
 */
@Service
public class RecordService {

    private static final BigDecimal BASE_SCORE = new BigDecimal("100.00");
    private static final byte STATUS_SUBMITTED = 1;

    private final InspectionRecordRepository recordRepository;
    private final DeductionDetailRepository detailRepository;
    private final CheckItemRepository itemRepository;
    private final RoomRepository roomRepository;
    private final InspectionTaskRepository taskRepository;
    private final StudentRepository studentRepository;
    private final SysUserRepository userRepository;
    private final AppealRepository appealRepository;
    private final RectificationRepository rectificationRepository;
    private final LogService logService;

    public RecordService(InspectionRecordRepository recordRepository,
                         DeductionDetailRepository detailRepository,
                         CheckItemRepository itemRepository,
                         RoomRepository roomRepository,
                         InspectionTaskRepository taskRepository,
                         StudentRepository studentRepository,
                         SysUserRepository userRepository,
                         AppealRepository appealRepository,
                         RectificationRepository rectificationRepository,
                         LogService logService) {
        this.recordRepository = recordRepository;
        this.detailRepository = detailRepository;
        this.itemRepository = itemRepository;
        this.roomRepository = roomRepository;
        this.taskRepository = taskRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.appealRepository = appealRepository;
        this.rectificationRepository = rectificationRepository;
        this.logService = logService;
    }

    /** 条件查询 + 分页：房间号、等级、日期区间、楼栋都可选，数据范围在服务端兜住 */
    public PageResult<RecordVO> page(String roomNo, String grade, LocalDate startDate, LocalDate endDate,
                                     Integer buildingId, int page, int size, Long userId, Byte role) {
        Long roomId = null;
        Long inspectorId = null;
        String college = null;
        if (role == 1) {
            roomId = currentRoomId(userId);
        } else if (role == 2) {
            inspectorId = userId;
        } else if (role == 3) {
            college = userRepository.findById(userId).map(SysUser::getDept).orElse(null);
            if (college == null || college.isBlank()) {
                throw new BusinessException(403, "当前辅导员账号未设置所属院系，无法查看记录");
            }
        }

        String gradeParam = (grade == null || grade.isBlank()) ? null : grade.trim().toUpperCase(Locale.ROOT);
        LocalDateTime startTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endTime = endDate == null ? null : endDate.atTime(LocalTime.of(23, 59, 59));

        Page<InspectionRecord> result = recordRepository.search(
                (roomNo == null || roomNo.isBlank()) ? null : roomNo.trim(),
                gradeParam, startTime, endTime, buildingId, inspectorId, roomId, college,
                PageRequest.of(Math.max(page, 0), Math.max(size, 1)));

        List<RecordVO> list = new ArrayList<>();
        for (InspectionRecord record : result.getContent()) {
            list.add(RecordVO.of(record));
        }
        return new PageResult<>(list, result.getTotalElements(), result.getNumber(), result.getSize());
    }

    /** 记录详情：记录本体 + 扣分明细 + 申诉 + 整改，一次返回，详情页不用再发三次请求 */
    public Map<String, Object> detail(Long recordId, Long userId, Byte role) {
        InspectionRecord record = mustGet(recordId);
        assertVisible(record, userId, role);

        RecordVO vo = RecordVO.of(record);
        vo.setDetails(detailRepository.findByRecordRecordIdOrderByDetailIdAsc(recordId));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("record", vo);
        data.put("appeals", appealRepository.findByRecordRecordIdOrderByApplyTimeDesc(recordId));
        data.put("rectifications", rectificationRepository.findByRecordRecordIdOrderByDeadlineAsc(recordId));
        return data;
    }

    @Transactional
    public RecordVO create(RecordRequest request, Long userId, Byte role, String ip) {
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以提交检查记录");
        }
        InspectionTask task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new BusinessException(404, "任务不存在"));
        if (role == 2 && !task.getInspectorId().equals(userId)) {
            throw new BusinessException(403, "只能提交本人任务下的检查记录");
        }
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new BusinessException(404, "房间不存在"));
        if (!room.getBuilding().getBuildingId().equals(task.getBuilding().getBuildingId())) {
            throw new BusinessException(400, "该房间不属于任务所在楼栋");
        }
        if (recordRepository.existsByTaskTaskIdAndRoomRoomId(task.getTaskId(), room.getRoomId())) {
            throw new BusinessException(400, "该任务下此房间已有检查记录，请直接编辑");
        }

        List<DeductionDetail> details = buildDetails(request.getDetails(), null);
        BigDecimal deductTotal = sumDeduct(details);
        BigDecimal finalScore = ScoreCalculator.computeFinal(BASE_SCORE, deductTotal);

        InspectionRecord record = new InspectionRecord();
        record.setTask(task);
        record.setRoom(room);
        record.setInspectorId(userId);
        record.setCheckTime(LocalDateTime.now());
        record.setBaseScore(BASE_SCORE);
        record.setDeductTotal(deductTotal);
        record.setFinalScore(finalScore);
        record.setGrade(ScoreCalculator.gradeOf(finalScore));
        record.setRemark(request.getRemark());
        record.setRoomPhoto(request.getRoomPhoto());
        record.setStatus(STATUS_SUBMITTED);
        recordRepository.save(record);

        for (DeductionDetail detail : details) {
            detail.setRecord(record);
            detailRepository.save(detail);
        }
        refreshRoomScore(room, finalScore);

        logService.success(userId, "record", "submit", String.valueOf(record.getRecordId()), ip);
        RecordVO vo = RecordVO.of(record);
        vo.setDetails(details);
        return vo;
    }

    @Transactional
    public RecordVO update(Long recordId, RecordRequest request, Long userId, Byte role, String ip) {
        InspectionRecord record = mustGet(recordId);
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以编辑检查记录");
        }
        if (role == 2 && !record.getInspectorId().equals(userId)) {
            throw new BusinessException(403, "只能编辑本人提交的检查记录");
        }
        if (record.getStatus() != STATUS_SUBMITTED) {
            throw new BusinessException(400, "只有未发布（status=1）的记录可以编辑");
        }

        List<DeductionDetail> details = buildDetails(request.getDetails(), record);
        detailRepository.deleteByRecordId(recordId);
        BigDecimal deductTotal = sumDeduct(details);
        BigDecimal finalScore = ScoreCalculator.computeFinal(record.getBaseScore(), deductTotal);

        record.setDeductTotal(deductTotal);
        record.setFinalScore(finalScore);
        record.setGrade(ScoreCalculator.gradeOf(finalScore));
        record.setRemark(request.getRemark());
        record.setRoomPhoto(request.getRoomPhoto());
        recordRepository.save(record);
        for (DeductionDetail detail : details) {
            detailRepository.save(detail);
        }
        refreshRoomScore(record.getRoom(), finalScore);

        logService.success(userId, "record", "update", String.valueOf(recordId), ip);
        RecordVO vo = RecordVO.of(record);
        vo.setDetails(details);
        return vo;
    }

    @Transactional
    public void delete(Long recordId, Long userId, Byte role, String ip) {
        InspectionRecord record = mustGet(recordId);
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以删除检查记录");
        }
        if (role == 2 && !record.getInspectorId().equals(userId)) {
            throw new BusinessException(403, "只能删除本人提交的检查记录");
        }
        if (record.getStatus() != STATUS_SUBMITTED) {
            throw new BusinessException(400, "只有草稿状态（未发布）的记录可以删除");
        }
        if (!rectificationRepository.findByRecordRecordIdOrderByDeadlineAsc(recordId).isEmpty()) {
            throw new BusinessException(400, "该记录已下达整改任务，不能删除");
        }
        detailRepository.deleteByRecordId(recordId);
        recordRepository.delete(record);
        logService.success(userId, "record", "delete", String.valueOf(recordId), ip);
    }

    private InspectionRecord mustGet(Long recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException(404, "检查记录不存在"));
    }

    /** 数据范围校验：越权统一 403，与表 19 的错误码约定一致 */
    private void assertVisible(InspectionRecord record, Long userId, Byte role) {
        if (role == null) {
            throw new BusinessException(403, "无权限查看该记录");
        }
        switch (role) {
            case 4 -> {
                return;
            }
            case 1 -> {
                if (!currentRoomId(userId).equals(record.getRoom().getRoomId())) {
                    throw new BusinessException(403, "只能查看本房间的检查记录");
                }
            }
            case 2 -> {
                if (!record.getInspectorId().equals(userId)) {
                    throw new BusinessException(403, "只能查看本人任务下的检查记录");
                }
            }
            case 3 -> {
                String dept = userRepository.findById(userId).map(SysUser::getDept).orElse(null);
                boolean sameCollege = studentRepository.findByRoomRoomIdOrderByBedNoAsc(record.getRoom().getRoomId())
                        .stream().anyMatch(s -> s.getCollege() != null && s.getCollege().equals(dept));
                if (!sameCollege) {
                    throw new BusinessException(403, "只能查看本学院房间的检查记录");
                }
            }
            default -> throw new BusinessException(403, "无权限查看该记录");
        }
    }

    private Long currentRoomId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(403, "当前账号未绑定学生住宿信息"));
        return student.getRoom().getRoomId();
    }

    /** 逐条明细做检查项存在性、启用状态与单项上限校验，同时把检查项名称快照进明细 */
    private List<DeductionDetail> buildDetails(List<DetailRequest> requests, InspectionRecord record) {
        List<DeductionDetail> details = new ArrayList<>();
        for (DetailRequest item : requests) {
            CheckItem checkItem = itemRepository.findById(item.getItemId())
                    .orElseThrow(() -> new BusinessException(400, "检查项不存在：" + item.getItemId()));
            if (checkItem.getStatus() == null || checkItem.getStatus() == 0) {
                throw new BusinessException(400, "检查项已停用：" + checkItem.getItemName());
            }
            if (item.getDeductScore().compareTo(checkItem.getMaxDeduct()) > 0) {
                throw new BusinessException(400, checkItem.getItemName() + " 单项扣分不能超过 "
                        + checkItem.getMaxDeduct().stripTrailingZeros().toPlainString() + " 分");
            }
            DeductionDetail detail = new DeductionDetail();
            detail.setRecord(record);
            detail.setItemId(checkItem.getItemId());
            detail.setItemName(checkItem.getItemName());
            detail.setDeductScore(item.getDeductScore());
            detail.setReason(item.getReason().trim());
            detail.setPhotoUrl(item.getPhotoUrl());
            detail.setCreateTime(LocalDateTime.now());
            details.add(detail);
        }
        return details;
    }

    private BigDecimal sumDeduct(List<DeductionDetail> details) {
        BigDecimal sum = BigDecimal.ZERO;
        for (DeductionDetail detail : details) {
            sum = sum.add(detail.getDeductScore());
        }
        return sum.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    /** 回写房间最近得分，列表页直接展示（表 9 last_score） */
    private void refreshRoomScore(Room room, BigDecimal finalScore) {
        room.setLastScore(finalScore);
        roomRepository.save(room);
    }
}
