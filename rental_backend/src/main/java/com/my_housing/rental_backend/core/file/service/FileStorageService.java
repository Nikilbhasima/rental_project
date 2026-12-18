package com.my_housing.rental_backend.core.file.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

/**
 * Stores uploaded photos/documents on local disk under {@code app.upload-dir}
 * and returns the public URL path ({@code /uploads/<folder>/<file>}).
 * File names are random UUIDs, so the URLs are not guessable.
 */
@Service
@Slf4j
public class FileStorageService {

    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_IMAGE_BYTES = 5 * 1024 * 1024L;

    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    /** Validates and stores one image. Returns null when no file was sent. */
    public String storeImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String contentType = file.getContentType();
        if (contentType == null || !IMAGE_TYPES.contains(contentType)) {
            throw new ConflictException("Only JPG, PNG or WebP images are allowed.");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new ConflictException("An image must be smaller than 5 MB.");
        }
        String ext = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String storedName = UUID.randomUUID() + ext;
        try {
            Path dir = uploadDir.resolve(folder);
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(storedName).toFile());
        } catch (IOException e) {
            log.error("Could not store uploaded file in {}", folder, e);
            throw new ConflictException("Could not save the uploaded file. Please try again.");
        }
        return "/uploads/" + folder + "/" + storedName;
    }

    public Path uploadDir() {
        return uploadDir;
    }
}
