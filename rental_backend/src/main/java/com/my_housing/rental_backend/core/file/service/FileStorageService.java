package com.my_housing.rental_backend.core.file.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.GenericUncheckedException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Stores uploaded photos/documents on local disk under {@code app.upload-dir}
 * and returns the public URL path ({@code /uploads/<folder>/<file>}).
 *
 * <p>Adapted from the selenium project's FileStorageUtil: the upload folder is
 * created at startup, the folder name is sanitized against path traversal,
 * the file extension must match its MIME type from a whitelist, and after
 * saving, the probed content type is verified (mismatch = file deleted).
 * One deliberate deviation: when the OS has no content-type detector for an
 * extension, the probe returns null and the already-validated upload is kept
 * instead of being rejected.
 */
@Service
@Slf4j
public class FileStorageService {

    /** Generic documents + images (saveFile). */
    private static final Set<String> ALLOWED_TYPES = Set.of(
            ".pdf:application/pdf",
            ".jpg:image/jpeg",
            ".jpeg:image/jpeg",
            ".png:image/png",
            ".webp:image/webp",
            ".gif:image/gif");

    /** Photos only (storeImage) — matches the frontend PhotoPicker types. */
    private static final Set<String> IMAGE_TYPES = Set.of(
            ".jpg:image/jpeg",
            ".jpeg:image/jpeg",
            ".png:image/png",
            ".webp:image/webp");

    private static final long MAX_IMAGE_BYTES = 5 * 1024 * 1024L;

    private final String uploadDirectory;
    private final Path uploadPath;

    /** Public origin used to turn stored relative upload paths into absolute URLs in API responses. */
    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl = "http://localhost:8081";

    public FileStorageService(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.uploadDirectory = uploadDir == null ? "" : uploadDir.trim();
        // Paths.get(...): folder name (String) -> Path object.
        // toAbsolutePath(): full system path, e.g. "uploads" -> /home/.../uploads.
        // normalize(): cleans ".." and duplicate slashes, blocking path traversal.
        this.uploadPath = uploadDirectory.isBlank()
                ? null
                : Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    // Runs once when Spring starts the app: create the upload folder if missing,
    // and fail fast at boot (instead of on the first upload) if it cannot be created.
    @PostConstruct
    void init() {
        if (uploadPath == null) {
            throw new GenericUncheckedException("Property 'app.upload-dir' is not configured");
        }
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new GenericUncheckedException("Could not initialize upload directory: " + uploadDirectory);
        }
    }

    /**
     * Validates and stores one photo (JPG/PNG/WebP, max 5 MB).
     * Returns null when no file was sent, otherwise the public URL
     * ({@code /uploads/<folder>/<file>}) stored in the database.
     */
    public String storeImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new ConflictException("An image must be smaller than 5 MB.");
        }
        String relativePath = storeValidated(file, folder, IMAGE_TYPES,
                "Only JPG, PNG or WebP images are allowed.");
        return "/uploads/" + relativePath;
    }

    /**
     * Saves any whitelisted file (images + PDF/GIF) to a module folder.
     *
     * @return relative path from the upload directory (e.g. {@code "rooms/123_ab12cd34.jpg"})
     */
    public String saveFile(MultipartFile file, String moduleFolder) {
        if (file == null || file.isEmpty()) {
            throw new ConflictException("File is empty.");
        }
        if (moduleFolder == null || moduleFolder.isBlank()) {
            throw new ConflictException("Module folder is required.");
        }
        return storeValidated(file, moduleFolder, ALLOWED_TYPES, "File type not allowed: ");
    }

    /** Shared save logic: sanitize folder, whitelist extension+MIME, unique name, probe check. */
    private String storeValidated(MultipartFile file, String moduleFolder, Set<String> allowedTypes, String notAllowedPrefix) {
        // Sanitize folder name: remove dangerous characters and path traversal attempts.
        String folder = sanitizePath(moduleFolder);
        if (folder.isBlank()) {
            throw new ConflictException("Invalid module folder path.");
        }

        Path modulePath = uploadPath.resolve(folder).normalize();
        if (!modulePath.startsWith(uploadPath)) {
            throw new ConflictException("Invalid module folder path.");
        }

        String extension = getFileExtension(file.getOriginalFilename());
        String mimeType = file.getContentType();
        if (!isAllowedMimeType(mimeType, extension, allowedTypes)) {
            throw new ConflictException(notAllowedPrefix + mimeType);
        }

        // Unique, unguessable file name: timestamp + short random id + validated extension.
        String uniqueFileName = System.currentTimeMillis() + "_"
                + UUID.randomUUID().toString().substring(0, 8) + extension;

        try {
            Files.createDirectories(modulePath);
            Path targetPath = modulePath.resolve(uniqueFileName);
            if (!targetPath.startsWith(uploadPath)) {
                throw new ConflictException("Invalid file path.");
            }
            file.transferTo(targetPath);

            // Additionally delete the file if its (probed) content type does not match.
            // A null probe means the OS has no detector for this extension — the
            // extension+MIME check above already passed, so the file is kept.
            String probeMimeType = Files.probeContentType(targetPath);
            if (probeMimeType != null && !isAllowedMimeType(probeMimeType, extension, allowedTypes)) {
                Files.delete(targetPath);
                throw new ConflictException("File content type mismatch: " + probeMimeType);
            }
        } catch (IOException e) {
            log.error("Could not store uploaded file in {}", folder, e);
            throw new ConflictException("Could not save the uploaded file. Please try again.");
        }

        // Built with "/" (not Path.toString()) so the stored URL is browser-safe on every OS.
        // Unlike the pasted version this keeps the "/uploads/" prefix, which is the
        // URL the Room/User entities store and UploadsWebConfig serves.
        return folder + "/" + uniqueFileName;
    }

    /**
     * Prefixes a stored relative path ({@code /uploads/...}) with {@code app.base-url},
     * so API responses carry absolute URLs. Already-absolute URLs pass through unchanged.
     * Storage stays relative — only the response representation is absolute.
     */
    public String toAbsoluteUrl(String storedPath) {
        if (storedPath == null || storedPath.isBlank()
                || storedPath.startsWith("http://") || storedPath.startsWith("https://")) {
            return storedPath;
        }
        String base = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
        return base + (storedPath.startsWith("/") ? storedPath : "/" + storedPath);
    }

    public List<String> toAbsoluteUrls(List<String> storedPaths) {
        if (storedPaths == null || storedPaths.isEmpty()) {
            return List.of();
        }
        return storedPaths.stream().map(this::toAbsoluteUrl).toList();
    }

    /** Deletes a previously stored file by its public URL. Used to clean up when a later file in the same request fails. */
    public void deleteStoredFile(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith("/uploads/")) {
            return;
        }
        Path target = uploadPath.resolve(publicUrl.substring("/uploads/".length())).normalize();
        if (!target.startsWith(uploadPath)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("Could not delete stored file {}", publicUrl, e);
        }
    }

    private String sanitizePath(String path) {
        if (path == null) {
            return "";
        }
        // Remove ".." runs and path separators, so "../../etc" can never escape the upload dir.
        return path.replaceAll("[.]{2,}", "")
                .replaceAll("[/\\\\]", "")
                .trim();
    }

    /** Lowercase extension including the dot (e.g. ".jpg"), or "" when the name has none. */
    public String getFileExtension(String filename) {
        if (filename == null || filename.isBlank()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex).toLowerCase(Locale.ROOT);
        }
        // No default extension: an unknown extension simply fails the whitelist check
        // above, instead of being silently stored as a (wrong) .pdf.
        return "";
    }

    private boolean isAllowedMimeType(String mimeType, String extension, Set<String> allowedTypes) {
        if (mimeType == null || extension == null) {
            return false;
        }
        return allowedTypes.contains(extension.toLowerCase(Locale.ROOT) + ":" + mimeType.toLowerCase(Locale.ROOT));
    }

    public Path uploadDir() {
        return uploadPath;
    }
}
