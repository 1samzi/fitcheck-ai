package com.outfitanalyzer.correction;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CorrectionRequest(
        @JsonProperty("corrected_top") String correctedTop,
        @JsonProperty("corrected_bottom") String correctedBottom,
        @JsonProperty("corrected_shoes") String correctedShoes,
        @JsonProperty("corrected_outerwear") String correctedOuterwear,
        @JsonProperty("corrected_accessories") String correctedAccessories,
        @JsonProperty("corrected_colors") String correctedColors,
        @JsonProperty("corrected_style_summary") String correctedStyleSummary,
        String notes
) {
}
