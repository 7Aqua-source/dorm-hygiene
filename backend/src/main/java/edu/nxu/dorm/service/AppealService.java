package edu.nxu.dorm.service;

import edu.nxu.dorm.common.BusinessException;
import edu.nxu.dorm.common.ScoreCalculator;
import edu.nxu.dorm.dto.AppealRequest;
import edu.nxu.dorm.dto.AppealReviewRequest;
import edu.nxu.dorm.entity.Appeal;
import edu.nxu.dorm.entity.InspectionRecord;
import edu.nxu.dorm.entity.Room;
import edu.nxu.dorm.entity.Student;
import edu.nxu.dorm.repository.AppealRepository;
import edu.nxu.dorm.repository.InspectionRecordRepository;
import edu.nxu.dorm.repository.RoomRepository;
import edu.nxu.dorm.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 申诉（API-13、API-14，功能 F14、F15）：
 * 1）只有已发布（status=2）的记录能申诉，同一记录只允许一次有效申诉；
 * 2）学生只能为本房间申诉，复核只开放给辅导员与管理员；
 * 3）复核结论为通过或部分通过时，按撤销分值扣减扣分合计并重算得分与等级（这是「一条记录多状态」的关键闭环）。
 */
@Service
public class AppealService {

    private final AppealRepository appealRepository;
    private final InspectionRecordRepository recordRepository;
    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;
    private final LogService logService;

    public AppealService(AppealRepository appealRepository,
                         InspectionRecordRepository recordRepository,
                         RoomRepository roomRepository,
                         StudentRepository studentRepository,
                         LogService logService) {
        this.appealRepository = appealRepository;
        this.recordRepository = recordRepository;
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
        this.logService = logService;
    }

    @Transactional
    public Appeal submit(AppealRequest request, Long userId, Byte role, String ip) {
        if (role == null || (role != 1 && role != 4)) {
            throw new BusinessException(403, "只有学生可以提交申诉");
        }
        InspectionRecord record = recordRepository.findById(request.getRecordId())
                .orElseThrow(() -> new BusinessException(404, "检查记录不存在"));
        if (role == 1) {
            Student student = studentRepository.findByUserId(userId)
                    .orElseThrow(() -> new BusinessException(403, "当前账号未绑定学生住宿信息"));
            if (!student.getRoom().getRoomId().equals(record.getRoom().getRoomId())) {
                throw new BusinessException(403, "只能为本房间的检查记录提交申诉");
            }
        }
        if (record.getStatus() != 2) {
            throw new BusinessException(400, "只有已发布（status=2）的记录可以申诉，当前状态为 " + record.getStatus());
        }
        if (!appealRepository.findByRecordRecordIdOrderByApplyTimeDesc(record.getRecordId()).isEmpty()) {
            throw new BusinessException(400, "该记录已提交过申诉，不能重复提交");
        }

        Appeal appeal = new Appeal();
        appeal.setRecord(record);
        appeal.setApplicantId(userId);
        appeal.setReason(request.getReason().trim());
        appeal.setEvidenceUrl(request.getEvidenceUrl());
        appeal.setApplyTime(LocalDateTime.now());
        appeal.setStatus((byte) 0);
        appealRepository.save(appeal);

        record.setStatus((byte) 3);
        recordRepository.save(record);

        logService.success(userId, "appeal", "submit", String.valueOf(appeal.getAppealId()), ip);
        return appeal;
    }

    @Transactional
    public Appeal review(Long appealId, AppealReviewRequest request, Long userId, Byte role, String ip) {
        if (role == null || (role != 3 && role != 4)) {
            throw new BusinessException(403, "只有辅导员或管理员可以复核申诉");
        }
        Appeal appeal = appealRepository.findById(appealId)
                .orElseThrow(() -> new BusinessException(404, "申诉不存在"));
        if (appeal.getStatus() != 0) {
            throw new BusinessException(400, "该申诉已处理，不能重复复核");
        }

        int handleResult = request.getHandleResult();
        appeal.setHandlerId(userId);
        appeal.setHandleTime(LocalDateTime.now());
        appeal.setHandleResult((byte) handleResult);
        appeal.setReply(request.getReply());
        appeal.setCancelScore(handleResult == 3 ? BigDecimal.ZERO : nullToZero(request.getCancelScore()));
        appeal.setStatus((byte) 1);
        appealRepository.save(appeal);

        InspectionRecord record = appeal.getRecord();
        if (handleResult == 1 || handleResult == 2) {
            BigDecimal cancel = nullToZero(request.getCancelScore());
            BigDecimal deduct = record.getDeductTotal().subtract(cancel);
            if (deduct.compareTo(BigDecimal.ZERO) < 0) {
                deduct = BigDecimal.ZERO;
            }
            record.setDeductTotal(deduct);
            BigDecimal finalScore = ScoreCalculator.computeFinal(record.getBaseScore(), deduct);
            record.setFinalScore(finalScore);
            record.setGrade(ScoreCalculator.gradeOf(finalScore));
            recordRepository.save(record);

            Room room = record.getRoom();
            room.setLastScore(finalScore);
            roomRepository.save(room);
        }
        record.setStatus((byte) 2);
        recordRepository.save(record);

        logService.success(userId, "appeal", "review", String.valueOf(appealId), ip);
        return appeal;
    }

    public List<Appeal> list(Byte status) {
        return status == null ? appealRepository.findAll() : appealRepository.findByStatusOrderByApplyTimeDesc(status);
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
