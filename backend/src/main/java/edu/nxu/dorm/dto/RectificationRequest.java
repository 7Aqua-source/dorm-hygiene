package edu.nxu.dorm.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 下达整改请求：来源记录 + 整改要求 + 期限（不允许早于今天）。
 */
public class RectificationRequest {

    @NotNull(message = "检查记录不能为空")
    private Long recordId;

    @NotBlank(message = "整改要求不能为空")
    @Size(max = 300, message = "整改要求不能超过 300 字")
    private String requireDesc;

    @NotNull(message = "整改期限不能为空")
    @FutureOrPresent(message = "整改期限不能早于今天")
    private LocalDate deadline;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public String getRequireDesc() {
        return requireDesc;
    }

    public void setRequireDesc(String requireDesc) {
        this.requireDesc = requireDesc;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
