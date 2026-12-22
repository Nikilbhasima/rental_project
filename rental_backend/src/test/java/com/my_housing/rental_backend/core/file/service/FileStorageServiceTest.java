package com.my_housing.rental_backend.core.file.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.GenericUncheckedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    @TempDir Path tempDir;

    private FileStorageService service;

    @BeforeEach
    void setUp() {
        service = new FileStorageService(tempDir.toString());
        service.init();
    }

    private MockMultipartFile file(String name, String contentType, byte[] bytes) {
        return new MockMultipartFile("files", name, contentType, bytes);
    }

    @Test
    void init_createsUploadDirectory() throws Exception {
        Path nested = tempDir.resolve("not-created-yet/uploads");
        new FileStorageService(nested.toString()).init();
        assertThat(Files.isDirectory(nested)).isTrue();
    }

    @Test
    void init_blankUploadDirectory_failsFast() {
        assertThatThrownBy(() -> new FileStorageService("  ").init())
                .isInstanceOf(GenericUncheckedException.class);
    }

    @Test
    void storeImage_jpg_storesFileAndReturnsUploadsUrl() throws Exception {
        String url = service.storeImage(file("Room Photo.JPG", "image/jpeg", "fake-jpg".getBytes()), "rooms");

        assertThat(url).startsWith("/uploads/rooms/").endsWith(".jpg");
        assertThat(Files.exists(tempDir.resolve(url.substring("/uploads/".length())))).isTrue();
    }

    @Test
    void storeImage_givesUniqueNames() {
        String first = service.storeImage(file("a.png", "image/png", new byte[]{1}), "rooms");
        String second = service.storeImage(file("a.png", "image/png", new byte[]{1}), "rooms");
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void storeImage_emptyFile_returnsNull() {
        assertThat(service.storeImage(null, "rooms")).isNull();
        assertThat(service.storeImage(file("a.jpg", "image/jpeg", new byte[0]), "rooms")).isNull();
    }

    @Test
    void storeImage_pdf_rejectedImagesOnly() {
        assertThatThrownBy(() -> service.storeImage(file("doc.pdf", "application/pdf", "%PDF".getBytes()), "rooms"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Only JPG, PNG or WebP");
    }

    @Test
    void storeImage_extensionMimeMismatch_rejected() {
        // Named .jpg but sent as image/png: the extension+MIME pair is not whitelisted.
        assertThatThrownBy(() -> service.storeImage(file("a.jpg", "image/png", new byte[]{1}), "rooms"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void storeImage_largerThan5Mb_rejected() {
        byte[] big = new byte[5 * 1024 * 1024 + 1];
        assertThatThrownBy(() -> service.storeImage(file("a.jpg", "image/jpeg", big), "rooms"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("smaller than 5 MB");
    }

    @Test
    void saveFile_pdf_allowedReturnsRelativePath() throws Exception {
        String relative = service.saveFile(file("lease.pdf", "application/pdf", "%PDF-1.7".getBytes()), "documents");

        assertThat(relative).startsWith("documents/").endsWith(".pdf");
        assertThat(Files.exists(tempDir.resolve(relative))).isTrue();
    }

    @Test
    void saveFile_emptyFile_rejected() {
        assertThatThrownBy(() -> service.saveFile(file("a.jpg", "image/jpeg", new byte[0]), "rooms"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("File is empty");
    }

    @Test
    void saveFile_traversalFolder_staysInsideUploadDir() throws Exception {
        String relative = service.saveFile(file("a.jpg", "image/jpeg", new byte[]{1}), "../../evil");

        Path stored = tempDir.resolve(relative).normalize();
        assertThat(stored).startsWith(tempDir.normalize());
        assertThat(Files.exists(stored)).isTrue();
    }

    @Test
    void toAbsoluteUrls_prefixesRelativePathsAndLeavesAbsoluteOnes() {
        assertThat(service.toAbsoluteUrls(List.of("/uploads/rooms/a.jpg")))
                .containsExactly("http://localhost:8081/uploads/rooms/a.jpg");
        assertThat(service.toAbsoluteUrls(List.of("https://cdn.example.com/a.jpg")))
                .containsExactly("https://cdn.example.com/a.jpg");
        assertThat(service.toAbsoluteUrls(null)).isEmpty();
        assertThat(service.toAbsoluteUrls(List.of())).isEmpty();
    }

    @Test
    void deleteStoredFile_removesFileAndIgnoresForeignPaths() {
        String url = service.storeImage(file("a.jpg", "image/jpeg", new byte[]{1}), "rooms");
        Path stored = tempDir.resolve(url.substring("/uploads/".length()));

        service.deleteStoredFile(url);
        assertThat(Files.exists(stored)).isFalse();

        // No-ops, must not throw or delete anything outside the upload dir.
        service.deleteStoredFile(null);
        service.deleteStoredFile("/etc/passwd");
        service.deleteStoredFile("/uploads/../../etc/passwd");
    }
}
