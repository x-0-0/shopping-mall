package com.ecommerce.controller;

import com.ecommerce.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Api(tags = "文件上传接口")
@RestController
@RequestMapping("/upload")
public class UploadController {

    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    @Value("${server.port:8080}")
    private String serverPort;

    private static final String UPLOAD_DIR = "uploads";
    private static final String IMAGE_DIR = "images";

    @PostConstruct
    public void init() throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR, IMAGE_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    @ApiOperation("上传图片")
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isImageFile(originalFilename)) {
            throw new IllegalArgumentException("请上传有效的图片文件");
        }

        try {
            String extension = getFileExtension(originalFilename);
            String newFilename = UUID.randomUUID().toString() + extension;

            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path targetPath = Paths.get(UPLOAD_DIR, IMAGE_DIR, datePath);
            if (!Files.exists(targetPath)) {
                Files.createDirectories(targetPath);
            }

            Path filePath = targetPath.resolve(newFilename);
            Files.copy(file.getInputStream(), filePath);

            String url = "http://localhost:" + serverPort + contextPath + "/" + UPLOAD_DIR + "/" + IMAGE_DIR + "/" + datePath + "/" + newFilename;

            Map<String, String> result = new HashMap<>();
            result.put("url", url);

            return Result.ok(result);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    private boolean isImageFile(String filename) {
        String lowerFilename = filename.toLowerCase();
        return lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")
                || lowerFilename.endsWith(".png") || lowerFilename.endsWith(".gif")
                || lowerFilename.endsWith(".webp");
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}