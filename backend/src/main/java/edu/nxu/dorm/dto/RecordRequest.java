package edu.nxu.dorm.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 检查记录请求（新增与编辑共用）：任务、房间、备注、整体照片 + 扣分明细列表。
 * 得分与等级一律不接收前端传值，由服务端按明细汇总计算（F13）。
 */
public class RecordRequest {

    @NotNull(message = "任务不能为空")
    private Long taskId;

    @NotNull(message = "房间不能为空")
    private Long roomId;

    @Size(max = 300, message = "备注不能超过 300 字")
    private String remark;

    @Size(max = 200, message = "照片路径过长")
    private String roomPhoto;

    @Valid
    @NotEmpty(message = "至少需要一条扣分明细")
    private List<DetailRequest> details;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRoomPhoto() {
        return roomPhoto;
    }

    public void setRoomPhoto(String roomPhoto) {
        this.roomPhoto = roomPhoto;
    }

    public List<DetailRequest> getDetails() {
        return details;
    }

    public void setDetails(List<DetailRequest> details) {
        this.details = details;
    }
}
