package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.service.FileStorageService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 图片上传：API-10。表单字段名必须是 file，返回 /upload/yyyyMMdd/xxx.jpg 相对路径。
 */
@RestController
@RequestMapping("/api")
public class UploadController {

    private final FileStorageService fileStorageService;

    public UploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestPart("file") MultipartFile file) {
        String url = fileStorageService.save(file);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("url", url);
        data.put("path", url);
        return Result.ok(data);
    }
}
