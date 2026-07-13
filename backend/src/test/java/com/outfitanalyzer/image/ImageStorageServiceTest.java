package com.outfitanalyzer.image;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.outfitanalyzer.common.BadRequestException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class ImageStorageServiceTest {

    @TempDir
    Path uploadDir;

    @Test
    void storeAcceptsSupportedImageAndWritesItToUploadDirectory() throws Exception {
        ImageStorageService storageService = new ImageStorageService(uploadDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "outfit.png",
                "image/png",
                new byte[] {1, 2, 3}
        );

        StoredFile storedFile = storageService.store(file);

        assertThat(storedFile.originalFilename()).isEqualTo("outfit.png");
        assertThat(storedFile.storedFilename()).endsWith(".png");
        assertThat(storedFile.contentType()).isEqualTo("image/png");
        assertThat(storedFile.fileSize()).isEqualTo(3);
        assertThat(Files.exists(Path.of(storedFile.filePath()))).isTrue();
        assertThat(Path.of(storedFile.filePath()).normalize()).startsWith(uploadDir.toAbsolutePath().normalize());
    }

    @Test
    void storeRejectsUnsupportedContentType() {
        ImageStorageService storageService = new ImageStorageService(uploadDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                new byte[] {1, 2, 3}
        );

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Only JPG, JPEG, PNG, and WEBP");
    }

    @Test
    void storeRejectsFilesLargerThanTenMegabytes() {
        ImageStorageService storageService = new ImageStorageService(uploadDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.jpg",
                "image/jpeg",
                new byte[(10 * 1024 * 1024) + 1]
        );

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("10MB");
    }
}
