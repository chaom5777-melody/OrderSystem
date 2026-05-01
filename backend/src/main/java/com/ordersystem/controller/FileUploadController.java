package com.ordersystem.controller;

import com.ordersystem.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@Tag(name = "文件上传", description = "文件上传API")
public class FileUploadController {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);

    private final FileService fileService;

    public FileUploadController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/image")
    @Operation(summary = "上传图片", description = "上传商品图片到本地存储")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "图片上传成功"),
            @ApiResponse(responseCode = "400", description = "图片上传失败")
    })
    public ResponseEntity<?> uploadImage(
            @Parameter(description = "图片文件") @RequestParam("file") MultipartFile file) {
        logger.info("开始上传图片，文件名: {}, 大小: {}",
                file.getOriginalFilename(), file.getSize());

        if (file.isEmpty()) {
            logger.warn("上传文件为空");
            return ResponseEntity.badRequest().body(Map.of("error", "请选择要上传的图片"));
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            logger.warn("文件类型不是图片: {}", contentType);
            return ResponseEntity.badRequest().body(Map.of("error", "只能上传图片文件"));
        }

        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            logger.warn("图片大小超过限制: {} bytes", file.getSize());
            return ResponseEntity.badRequest().body(Map.of("error", "图片大小不能超过5MB"));
        }

        String imageUrl = fileService.uploadImage(file);

        if (imageUrl != null) {
            logger.info("图片上传成功，URL: {}", imageUrl);
            return ResponseEntity.ok(Map.of("url", imageUrl));
        } else {
            logger.error("图片上传失败");
            return ResponseEntity.badRequest().body(Map.of("error", "图片上传失败"));
        }
    }

    @DeleteMapping("/image")
    @Operation(summary = "删除图片", description = "根据URL删除本地图片")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "图片删除成功"),
            @ApiResponse(responseCode = "400", description = "图片删除失败")
    })
    public ResponseEntity<?> deleteImage(@RequestBody Map<String, String> request) {
        String imageUrl = request.get("url");
        logger.info("开始删除图片，URL: {}", imageUrl);

        if (imageUrl == null || imageUrl.isEmpty()) {
            logger.warn("图片URL为空");
            return ResponseEntity.badRequest().body(Map.of("error", "请提供要删除的图片URL"));
        }

        boolean deleted = fileService.deleteFile(imageUrl);

        if (deleted) {
            logger.info("图片删除成功，URL: {}", imageUrl);
            return ResponseEntity.ok(Map.of("message", "图片删除成功"));
        } else {
            logger.error("图片删除失败，URL: {}", imageUrl);
            return ResponseEntity.badRequest().body(Map.of("error", "图片删除失败"));
        }
    }
}