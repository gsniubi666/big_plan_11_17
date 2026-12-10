package com.gaoshang.big_plan_11_17.controller;

import com.gaoshang.big_plan_11_17.pojo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
public class FileUploadController {

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }

        // 在后端启动目录下创建 uploads 文件夹。
        Path directory = Path.of("uploads").toAbsolutePath();
        Files.createDirectories(directory);

        // 保留原文件名，添加 UUID 防止同名文件覆盖；getFileName 只取文件名部分。
        String originalName = file.getOriginalFilename();
        String filename = UUID.randomUUID() + "_" +
                (originalName == null || originalName.isBlank() ? "file" : Path.of(originalName).getFileName());
        Path target = directory.resolve(filename);
        file.transferTo(target);

        // 返回网络地址供 @URL 校验和前端预览；编码文件名中的中文、空格等字符。
        String url = "http://localhost:8084/uploads/" + UriUtils.encodePathSegment(filename, StandardCharsets.UTF_8);
        return Result.success(url);
    }
}
