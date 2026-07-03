package com.outfitanalyzer.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.outfitanalyzer.correction.UserCorrection;
import java.time.Instant;

public record CorrectionResponse(
        Long id,
        @JsonProperty("corrected_top") String correctedTop,
        @JsonProperty("corrected_bottom") String correctedBottom,
        @JsonProperty("corrected_shoes") String correctedShoes,
        @JsonProperty("corrected_outerwear") String correctedOuterwear,
        @JsonProperty("corrected_accessories") String correctedAccessories,
        @JsonProperty("corrected_colors") String correctedColors,
        @JsonProperty("corrected_style_summary") String correctedStyleSummary,
        String notes,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt
) {
    public static CorrectionResponse from(UserCorrection correction) {
        return new CorrectionResponse(
                correction.getId(),
                correction.getCorrectedTop(),
                correction.getCorrectedBottom(),
                correction.getCorrectedShoes(),
                correction.getCorrectedOuterwear(),
                correction.getCorrectedAccessories(),
                correction.getCorrectedColors(),
                correction.getCorrectedStyleSummary(),
                correction.getNotes(),
                correction.getCreatedAt(),
                correction.getUpdatedAt()
        );
    }
}
