package edu.nxu.dorm.service;

import edu.nxu.dorm.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 图片落盘（API-10、F12）：
 * 1）目录按日期分：upload/20261224/xxx.jpg，返回给前端的是 /upload/20261224/xxx.jpg 相对路径，库里只存这个串；
 * 2）文件名用 UUID 重命名，避免同名覆盖与中文名乱码；
 * 3）类型校验放宽为「Content-Type 合法 或 扩展名合法」，因为部分接口工具把 png 报成 application/octet-stream。
 */
@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final DateTimeFormatter DIR_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Value("${app.upload-dir:./upload}")
    private String uploadDir;

    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "上传文件为空，字段名应为 file");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0 && dot < original.length() - 1) {
            ext = original.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        boolean typeOk = ALLOWED_TYPES.contains(contentType);
        boolean extOk = ALLOWED_EXT.contains(ext);
        if (!typeOk && !extOk) {
            throw new BusinessException(400, "只允许上传 jpg / jpeg / png / gif / webp 图片");
        }
        if (ext.isEmpty()) {
            ext = contentType.contains("png") ? "png" : contentType.contains("gif") ? "gif"
                    : contentType.contains("webp") ? "webp" : "jpg";
        }

        String dateDir = LocalDate.now().format(DIR_FORMAT);
        Path targetDir = Paths.get(uploadDir).toAbsolutePath().resolve(dateDir);
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Files.createDirectories(targetDir);
            file.transferTo(targetDir.resolve(fileName).toFile());
        } catch (IOException e) {
            throw new BusinessException(500, "图片保存失败：" + e.getMessage());
        }
        return "/upload/" + dateDir + "/" + fileName;
    }
}
