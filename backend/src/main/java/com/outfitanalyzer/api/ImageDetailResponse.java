package com.outfitanalyzer.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.outfitanalyzer.analysis.OutfitAnalysis;
import com.outfitanalyzer.correction.UserCorrection;
import com.outfitanalyzer.image.ImageRecord;
import java.time.Instant;

public record ImageDetailResponse(
        Long id,
        @JsonProperty("original_filename") String originalFilename,
        @JsonProperty("image_url") String imageUrl,
        @JsonProperty("uploaded_at") Instant uploadedAt,
        OutfitAnalysisResponse analysis,
        CorrectionResponse correction
) {
    public static ImageDetailResponse from(ImageRecord image, OutfitAnalysis analysis, UserCorrection correction) {
        return new ImageDetailResponse(
                image.getId(),
                image.getOriginalFilename(),
                "/api/uploads/" + image.getStoredFilename(),
                image.getUploadedAt(),
                analysis == null ? null : OutfitAnalysisResponse.from(analysis),
                correction == null ? null : CorrectionResponse.from(correction)
        );
    }
}
