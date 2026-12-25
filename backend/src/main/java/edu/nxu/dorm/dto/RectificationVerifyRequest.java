package edu.nxu.dorm.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 复检请求：通过与否 + 复检意见。驳回后整改任务回到「待整改」状态，学生可再次提交。
 */
public class RectificationVerifyRequest {

    @NotNull(message = "复检结论不能为空")
    private Boolean pass;

    @Size(max = 200, message = "复检意见不能超过 200 字")
    private String verifyRemark;

    public Boolean getPass() {
        return pass;
    }

    public void setPass(Boolean pass) {
        this.pass = pass;
    }

    public String getVerifyRemark() {
        return verifyRemark;
    }

    public void setVerifyRemark(String verifyRemark) {
        this.verifyRemark = verifyRemark;
    }
}
