package edu.nxu.dorm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 整改提交请求：整改后的照片相对路径（先调 API-10 上传拿到路径）。
 */
public class RectificationSubmitRequest {

    @NotBlank(message = "整改照片不能为空")
    @Size(max = 200, message = "照片路径过长")
    private String submitPhoto;

    public String getSubmitPhoto() {
        return submitPhoto;
    }

    public void setSubmitPhoto(String submitPhoto) {
        this.submitPhoto = submitPhoto;
    }
}
