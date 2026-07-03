package com.outfitanalyzer.image;

public record StoredFile(
        String originalFilename,
        String storedFilename,
        String filePath,
        String contentType,
        long fileSize
) {
}
