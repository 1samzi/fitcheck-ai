package com.outfitanalyzer.image;

import com.outfitanalyzer.common.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageStorageService {
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final Map<String, String> EXTENSIONS_BY_CONTENT_TYPE = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");

    private final Path uploadDir;

    public ImageStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Choose an image file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Image must be 10MB or smaller.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !EXTENSIONS_BY_CONTENT_TYPE.containsKey(contentType.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException("Only JPG, JPEG, PNG, and WEBP images are supported.");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
        String extension = extensionFor(originalFilename, contentType);
        String storedFilename = UUID.randomUUID() + extension;
        Path target = uploadDir.resolve(storedFilename).normalize();

        if (!target.startsWith(uploadDir)) {
            throw new BadRequestException("Invalid upload path.");
        }

        try {
            Files.createDirectories(uploadDir);
            file.transferTo(target);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save uploaded image.", exception);
        }

        return new StoredFile(originalFilename, storedFilename, target.toString(), contentType, file.getSize());
    }

    public Resource load(String filename) {
        try {
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir) || !Files.exists(target)) {
                throw new BadRequestException("Image file was not found.");
            }
            return new UrlResource(target.toUri());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load uploaded image.", exception);
        }
    }

    private String extensionFor(String originalFilename, String contentType) {
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension != null && ALLOWED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            return "." + extension.toLowerCase(Locale.ROOT);
        }
        return EXTENSIONS_BY_CONTENT_TYPE.get(contentType.toLowerCase(Locale.ROOT));
    }
}
