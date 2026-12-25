package edu.nxu.dorm.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 扣分明细请求：一条明细 = 一个检查项 + 分值 + 理由 + 可选照片。
 * 分值区间在服务端还要再按检查项的 max_deduct 卡一次，DTO 只做基本的正负与上限保护。
 */
public class DetailRequest {

    @NotNull(message = "检查项不能为空")
    private Integer itemId;

    @NotNull(message = "扣分值不能为空")
    @DecimalMin(value = "0.0", message = "扣分值不能为负")
    @DecimalMax(value = "20.0", message = "单项扣分不能超过 20")
    private BigDecimal deductScore;

    @NotBlank(message = "扣分理由不能为空")
    @Size(max = 200, message = "扣分理由不能超过 200 字")
    private String reason;

    @Size(max = 200, message = "照片路径过长")
    private String photoUrl;

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public BigDecimal getDeductScore() {
        return deductScore;
    }

    public void setDeductScore(BigDecimal deductScore) {
        this.deductScore = deductScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}
