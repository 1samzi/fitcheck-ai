package com.outfitanalyzer.analysis;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
// returns fake local analysis
@Service
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "mock", matchIfMissing = true)
public class MockVisionClient implements OutfitVisionClient {
    @Override
    public AiVisionResult analyze(Path imagePath, String contentType) {
        OutfitDescription description = new OutfitDescription(
                "mock blue cotton t-shirt",
                "mock black straight-leg pants",
                "mock white sneakers",
                "not visible",
                "mock silver watch",
                "blue, black, white",
                "Casual everyday outfit with simple contrast.",
                "Mock response for local development. No AI call was made."
        );

        return new AiVisionResult(description, """
            {"provider":"mock","note":"No AI call was made."}
            """);
    }
}