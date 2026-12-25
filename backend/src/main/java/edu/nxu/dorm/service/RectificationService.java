package edu.nxu.dorm.service;

import edu.nxu.dorm.common.BusinessException;
import edu.nxu.dorm.dto.RectificationRequest;
import edu.nxu.dorm.dto.RectificationSubmitRequest;
import edu.nxu.dorm.dto.RectificationVerifyRequest;
import edu.nxu.dorm.entity.InspectionRecord;
import edu.nxu.dorm.entity.Rectification;
import edu.nxu.dorm.entity.Student;
import edu.nxu.dorm.repository.InspectionRecordRepository;
import edu.nxu.dorm.repository.RectificationRepository;
import edu.nxu.dorm.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 整改闭环（API-15 ~ API-17，功能 F16、F17）：
 * 检查员对 C、D 档记录下达整改 → 学生在期限内上传整改照片 → 检查员复检给出通过或驳回。
 * 状态流转：1 待整改 →（学生提交）2 已提交 →（复检通过）3 已通过 /（驳回）回 1 待整改。
 */
@Service
public class RectificationService {

    private final RectificationRepository rectificationRepository;
    private final InspectionRecordRepository recordRepository;
    private final StudentRepository studentRepository;
    private final LogService logService;

    public RectificationService(RectificationRepository rectificationRepository,
                                InspectionRecordRepository recordRepository,
                                StudentRepository studentRepository,
                                LogService logService) {
        this.rectificationRepository = rectificationRepository;
        this.recordRepository = recordRepository;
        this.studentRepository = studentRepository;
        this.logService = logService;
    }

    @Transactional
    public Rectification create(RectificationRequest request, Long userId, Byte role, String ip) {
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以下达整改任务");
        }
        InspectionRecord record = recordRepository.findById(request.getRecordId())
                .orElseThrow(() -> new BusinessException(404, "检查记录不存在"));
        if (role == 2 && !record.getInspectorId().equals(userId)) {
            throw new BusinessException(403, "只能对本人检查的记录下达整改");
        }
        if (!"C".equals(record.getGrade()) && !"D".equals(record.getGrade())) {
            throw new BusinessException(400, "只有 C、D 等级的记录需要下达整改，当前等级为 " + record.getGrade());
        }

        Rectification rectification = new Rectification();
        rectification.setRecord(record);
        rectification.setRoom(record.getRoom());
        rectification.setRequireDesc(request.getRequireDesc().trim());
        rectification.setDeadline(request.getDeadline());
        rectification.setStatus((byte) 1);
        rectificationRepository.save(rectification);

        logService.success(userId, "rectification", "create", String.valueOf(rectification.getRectId()), ip);
        return rectification;
    }

    @Transactional
    public Rectification submit(Long rectId, RectificationSubmitRequest request, Long userId, Byte role, String ip) {
        Rectification rectification = mustGet(rectId);
        if (role == null || (role != 1 && role != 4)) {
            throw new BusinessException(403, "只有学生可以提交整改材料");
        }
        if (role == 1) {
            Student student = studentRepository.findByUserId(userId)
                    .orElseThrow(() -> new BusinessException(403, "当前账号未绑定学生住宿信息"));
            if (!student.getRoom().getRoomId().equals(rectification.getRoom().getRoomId())) {
                throw new BusinessException(403, "只能提交本房间的整改材料");
            }
        }
        if (rectification.getStatus() != 1 && rectification.getStatus() != 4) {
            throw new BusinessException(400, "当前状态不允许提交整改，status=" + rectification.getStatus());
        }

        rectification.setSubmitPhoto(request.getSubmitPhoto());
        rectification.setSubmitTime(LocalDateTime.now());
        rectification.setStatus((byte) 2);
        rectificationRepository.save(rectification);

        logService.success(userId, "rectification", "submit", String.valueOf(rectId), ip);
        return rectification;
    }

    @Transactional
    public Rectification verify(Long rectId, RectificationVerifyRequest request, Long userId, Byte role, String ip) {
        Rectification rectification = mustGet(rectId);
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以复检");
        }
        if (rectification.getStatus() != 2) {
            throw new BusinessException(400, "只有已提交（status=2）的整改任务可以复检，当前 status="
                    + rectification.getStatus());
        }
        rectification.setVerifyId(userId);
        rectification.setVerifyTime(LocalDateTime.now());
        rectification.setVerifyRemark(request.getVerifyRemark());
        rectification.setStatus(request.getPass() ? (byte) 3 : (byte) 1);
        rectificationRepository.save(rectification);

        logService.success(userId, "rectification", "verify", String.valueOf(rectId), ip);
        return rectification;
    }

    public List<Rectification> list(Byte status) {
        return status == null
                ? rectificationRepository.findAll()
                : rectificationRepository.findByStatusOrderByDeadlineAsc(status);
    }

    private Rectification mustGet(Long rectId) {
        return rectificationRepository.findById(rectId)
                .orElseThrow(() -> new BusinessException(404, "整改任务不存在"));
    }
}
