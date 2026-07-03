package com.outfitanalyzer.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.outfitanalyzer.analysis.OutfitAnalysis;
import java.time.Instant;

public record OutfitAnalysisResponse(
        Long id,
        @JsonProperty("image_id") Long imageId,
        @JsonProperty("top_description") String topDescription,
        @JsonProperty("bottom_description") String bottomDescription,
        @JsonProperty("shoes_description") String shoesDescription,
        @JsonProperty("outerwear_description") String outerwearDescription,
        @JsonProperty("accessories_description") String accessoriesDescription,
        String colors,
        @JsonProperty("style_summary") String styleSummary,
        @JsonProperty("confidence_notes") String confidenceNotes,
        @JsonProperty("created_at") Instant createdAt
) {
    public static OutfitAnalysisResponse from(OutfitAnalysis analysis) {
        return new OutfitAnalysisResponse(
                analysis.getId(),
                analysis.getImage().getId(),
                analysis.getTopDescription(),
                analysis.getBottomDescription(),
                analysis.getShoesDescription(),
                analysis.getOuterwearDescription(),
                analysis.getAccessoriesDescription(),
                analysis.getColors(),
                analysis.getStyleSummary(),
                analysis.getConfidenceNotes(),
                analysis.getCreatedAt()
        );
    }
}
