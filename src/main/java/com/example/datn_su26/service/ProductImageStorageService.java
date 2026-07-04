package com.example.datn_su26.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductImageStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif");
    private static final String PUBLIC_URL_PREFIX = "/uploads/san-pham/";

    private final Path uploadPath;

    public ProductImageStorageService(@Value("${app.upload.product-image-dir:uploads/san-pham}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        validate(file);

        try {
            Files.createDirectories(uploadPath);
            String extension = getExtension(file.getOriginalFilename(), file.getContentType());
            String fileName = UUID.randomUUID() + extension;
            Path destination = uploadPath.resolve(fileName).normalize();

            if (!destination.startsWith(uploadPath)) {
                throw new IllegalArgumentException("Tên file không hợp lệ.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return PUBLIC_URL_PREFIX + fileName;
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể lưu ảnh sản phẩm.", exception);
        }
    }

    public void delete(String url) {
        if (!StringUtils.hasText(url) || !url.startsWith(PUBLIC_URL_PREFIX)) {
            return;
        }

        String fileName = url.substring(PUBLIC_URL_PREFIX.length());
        if (!StringUtils.hasText(fileName)) {
            return;
        }

        Path target = uploadPath.resolve(Paths.get(fileName).getFileName().toString()).normalize();
        if (!target.startsWith(uploadPath)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể xóa file ảnh sản phẩm.", exception);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ảnh để upload.");
        }

        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType) || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Chỉ hỗ trợ ảnh JPG, PNG, WEBP hoặc GIF.");
        }
    }

    private String getExtension(String originalFilename, String contentType) {
        String cleanedFilename = StringUtils.cleanPath(originalFilename == null ? "" : originalFilename);
        int dotIndex = cleanedFilename.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < cleanedFilename.length() - 1) {
            return "." + cleanedFilename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        }

        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }
}
