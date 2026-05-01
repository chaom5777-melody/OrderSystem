package com.ordersystem.service;

import com.ordersystem.config.UploadPathResolver;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

    private static final Logger logger = LoggerFactory.getLogger(FileService.class);

    @Value("${file.upload.base-url:/uploads}")
    private String baseUrl;

    private final UploadPathResolver uploadPathResolver;

    public FileService(UploadPathResolver uploadPathResolver) {
        this.uploadPathResolver = uploadPathResolver;
    }

    public String uploadFile(MultipartFile file, String subDirectory) {
        if (file == null || file.isEmpty()) {
            logger.warn("Uploaded file is empty");
            return null;
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String newFilename = UUID.randomUUID() + extension;
            Path uploadDir = uploadPathResolver.resolveUnderUploadRoot(subDirectory);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
                logger.info("Created upload directory: {}", uploadDir);
            }

            Path targetPath = uploadDir.resolve(newFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = baseUrl + "/" + subDirectory + "/" + newFilename;
            logger.info("File uploaded successfully, url: {}, path: {}", fileUrl, targetPath);
            return fileUrl;
        } catch (IOException e) {
            logger.error("File upload failed", e);
            return null;
        }
    }

    public String uploadImage(MultipartFile file) {
        return uploadFile(file, "images");
    }

    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }

        try {
            String relativePath = fileUrl.replace(baseUrl, "");
            Path filePath = uploadPathResolver.resolveUnderUploadRoot(relativePath);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                logger.info("File deleted successfully: {}", filePath);
                return true;
            }

            logger.warn("File does not exist: {}", filePath);
            return false;
        } catch (Exception e) {
            logger.error("File deletion failed: {}", fileUrl, e);
            return false;
        }
    }
}
