package com.ordersystem.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UploadPathResolver {

    private final String uploadPath;

    public UploadPathResolver(@Value("${file.upload.path:uploads}") String uploadPath) {
        this.uploadPath = uploadPath;
    }

    public Path resolveUploadRoot() {
        Path configuredPath = Paths.get(uploadPath);
        if (configuredPath.isAbsolute()) {
            return configuredPath.normalize();
        }

        Path workingDir = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();

        // In source mode, backend is often started from `backend/`.
        // Always resolve relative upload paths against the project root so the location stays stable.
        if (workingDir.getFileName() != null && "backend".equalsIgnoreCase(workingDir.getFileName().toString())) {
            Path parent = workingDir.getParent();
            if (parent != null) {
                return parent.resolve(configuredPath).normalize();
            }
        }

        return workingDir.resolve(configuredPath).normalize();
    }

    public Path resolveUnderUploadRoot(String relativePath) {
        String sanitizedPath = relativePath == null
                ? ""
                : relativePath.replace('\\', '/').replaceFirst("^/+", "");
        return resolveUploadRoot().resolve(sanitizedPath).normalize();
    }
}
