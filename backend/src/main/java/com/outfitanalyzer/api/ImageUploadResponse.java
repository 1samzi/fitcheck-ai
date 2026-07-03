package com.outfitanalyzer.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.outfitanalyzer.image.ImageRecord;
import java.time.Instant;

public record ImageUploadResponse(
        Long id,
        @JsonProperty("original_filename") String originalFilename,
        @JsonProperty("stored_filename") String storedFilename,
        @JsonProperty("image_url") String imageUrl,
        @JsonProperty("content_type") String contentType,
        @JsonProperty("file_size") long fileSize,
        @JsonProperty("uploaded_at") Instant uploadedAt
) {
    public static ImageUploadResponse from(ImageRecord image) {
        return new ImageUploadResponse(
                image.getId(),
                image.getOriginalFilename(),
                image.getStoredFilename(),
                "/api/uploads/" + image.getStoredFilename(),
                image.getContentType(),
                image.getFileSize(),
                image.getUploadedAt()
        );
    }
}
