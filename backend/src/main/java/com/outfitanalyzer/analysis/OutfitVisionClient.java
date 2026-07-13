package com.outfitanalyzer.analysis;

import java.nio.file.Path;

public interface OutfitVisionClient {
    AiVisionResult analyze(Path imagePath, String contentType);
}
