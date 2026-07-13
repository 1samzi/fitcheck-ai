package com.outfitanalyzer.analysis;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class MockVisionClientTest {

    @Test
    void analyzeReturnsPredictableDevelopmentDescription() {
        MockVisionClient client = new MockVisionClient();

        AiVisionResult result = client.analyze(Path.of("example.png"), "image/png");

        assertThat(result.description().topDescription()).contains("mock");
        assertThat(result.description().styleSummary()).isEqualTo("Casual everyday outfit with simple contrast.");
        assertThat(result.description().confidenceNotes()).contains("No AI call was made");
        assertThat(result.rawResponse()).contains("\"provider\":\"mock\"");
    }
}
