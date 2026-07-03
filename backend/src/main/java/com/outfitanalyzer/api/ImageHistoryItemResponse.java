package com.outfitanalyzer.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.outfitanalyzer.analysis.OutfitAnalysis;
import com.outfitanalyzer.image.ImageRecord;
import java.time.Instant;

public record ImageHistoryItemResponse(
        Long id,
        @JsonProperty("image_url") String imageUrl,
        @JsonProperty("thumbnail_url") String thumbnailUrl,
        @JsonProperty("uploaded_at") Instant uploadedAt,
        @JsonProperty("style_summary") String styleSummary,
        @JsonProperty("analysis_id") Long analysisId
) {
    public static ImageHistoryItemResponse from(ImageRecord image, OutfitAnalysis analysis) {
        String imageUrl = "/api/uploads/" + image.getStoredFilename();
        return new ImageHistoryItemResponse(
                image.getId(),
                imageUrl,
                imageUrl,
                image.getUploadedAt(),
                analysis == null ? "Not analyzed yet" : analysis.getStyleSummary(),
                analysis == null ? null : analysis.getId()
        );
    }
}
