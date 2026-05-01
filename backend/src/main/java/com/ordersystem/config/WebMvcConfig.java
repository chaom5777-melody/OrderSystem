package com.ordersystem.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.base-url:/uploads}")
    private String baseUrl;

    private final UploadPathResolver uploadPathResolver;

    public WebMvcConfig(UploadPathResolver uploadPathResolver) {
        this.uploadPathResolver = uploadPathResolver;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadDir = uploadPathResolver.resolveUploadRoot();
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize upload directory: " + uploadDir, e);
        }

        registry.addResourceHandler(baseUrl + "/**")
                .addResourceLocations("file:" + uploadDir.toAbsolutePath() + "/");
    }
}
