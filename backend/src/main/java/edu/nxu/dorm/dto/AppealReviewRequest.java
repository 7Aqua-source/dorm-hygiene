package edu.nxu.dorm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 申诉复核请求：结论（1 通过 / 2 部分通过 / 3 驳回）+ 撤销分值 + 答复。
 * 通过或部分通过时，服务端把 cancelScore 从记录扣分里减掉并重算得分与等级。
 */
public class AppealReviewRequest {

    @NotNull(message = "复核结论不能为空")
    @Min(value = 1, message = "结论只能是 1 通过、2 部分通过、3 驳回")
    @Max(value = 3, message = "结论只能是 1 通过、2 部分通过、3 驳回")
    private Integer handleResult;

    @DecimalMin(value = "0.0", message = "撤销分值不能为负")
    private BigDecimal cancelScore;

    @Size(max = 300, message = "答复不能超过 300 字")
    private String reply;

    public Integer getHandleResult() {
        return handleResult;
    }

    public void setHandleResult(Integer handleResult) {
        this.handleResult = handleResult;
    }

    public BigDecimal getCancelScore() {
        return cancelScore;
    }

    public void setCancelScore(BigDecimal cancelScore) {
        this.cancelScore = cancelScore;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
