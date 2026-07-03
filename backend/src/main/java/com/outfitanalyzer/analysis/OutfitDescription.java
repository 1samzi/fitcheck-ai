package com.outfitanalyzer.analysis;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OutfitDescription(
        @JsonProperty("top_description") String topDescription,
        @JsonProperty("bottom_description") String bottomDescription,
        @JsonProperty("shoes_description") String shoesDescription,
        @JsonProperty("outerwear_description") String outerwearDescription,
        @JsonProperty("accessories_description") String accessoriesDescription,
        String colors,
        @JsonProperty("style_summary") String styleSummary,
        @JsonProperty("confidence_notes") String confidenceNotes
) {
    public static OutfitDescription empty(String note) {
        return new OutfitDescription(
                "not visible",
                "not visible",
                "not visible",
                "not visible",
                "not visible",
                "not visible",
                "Analysis unavailable",
                note
        );
    }
}
