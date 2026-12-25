package edu.nxu.dorm.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import edu.nxu.dorm.entity.DeductionDetail;
import edu.nxu.dorm.entity.InspectionRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 检查记录展示对象：把记录的关联字段拍平（任务名、楼栋名、房间号），
 * 避免把整棵实体图丢给 App，也让列表与详情共用一份结构；details 只为详情接口填充。
 */
public class RecordVO {

    private Long recordId;
    private Long taskId;
    private String taskName;
    private Long roomId;
    private String roomNo;
    private Integer buildingId;
    private String buildingName;
    private Long inspectorId;
    private LocalDateTime checkTime;
    private BigDecimal baseScore;
    private BigDecimal deductTotal;
    private BigDecimal finalScore;
    private String grade;
    private String remark;
    private String roomPhoto;
    private Byte status;
    private List<DeductionDetail> details;

    public static RecordVO of(InspectionRecord record) {
        RecordVO vo = new RecordVO();
        vo.recordId = record.getRecordId();
        if (record.getTask() != null) {
            vo.taskId = record.getTask().getTaskId();
            vo.taskName = record.getTask().getTaskName();
        }
        if (record.getRoom() != null) {
            vo.roomId = record.getRoom().getRoomId();
            vo.roomNo = record.getRoom().getRoomNo();
            if (record.getRoom().getBuilding() != null) {
                vo.buildingId = record.getRoom().getBuilding().getBuildingId();
                vo.buildingName = record.getRoom().getBuilding().getBuildingName();
            }
        }
        vo.inspectorId = record.getInspectorId();
        vo.checkTime = record.getCheckTime();
        vo.baseScore = record.getBaseScore();
        vo.deductTotal = record.getDeductTotal();
        vo.finalScore = record.getFinalScore();
        vo.grade = record.getGrade();
        vo.remark = record.getRemark();
        vo.roomPhoto = record.getRoomPhoto();
        vo.status = record.getStatus();
        return vo;
    }

    public Long getRecordId() {
        return recordId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public Integer getBuildingId() {
        return buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public Long getInspectorId() {
        return inspectorId;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getCheckTime() {
        return checkTime;
    }

    public BigDecimal getBaseScore() {
        return baseScore;
    }

    public BigDecimal getDeductTotal() {
        return deductTotal;
    }

    public BigDecimal getFinalScore() {
        return finalScore;
    }

    public String getGrade() {
        return grade;
    }

    public String getRemark() {
        return remark;
    }

    public String getRoomPhoto() {
        return roomPhoto;
    }

    public Byte getStatus() {
        return status;
    }

    public List<DeductionDetail> getDetails() {
        return details;
    }

    public void setDetails(List<DeductionDetail> details) {
        this.details = details;
    }
}
