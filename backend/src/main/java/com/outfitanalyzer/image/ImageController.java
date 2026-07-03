package com.outfitanalyzer.image;

import com.outfitanalyzer.api.ImageDetailResponse;
import com.outfitanalyzer.api.ImageHistoryItemResponse;
import com.outfitanalyzer.api.ImageUploadResponse;
import com.outfitanalyzer.api.OutfitAnalysisResponse;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class ImageController {
    private final ImageService imageService;
    private final ImageStorageService storageService;

    public ImageController(ImageService imageService, ImageStorageService storageService) {
        this.imageService = imageService;
        this.storageService = storageService;
    }

    @PostMapping(path = "/images/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageUploadResponse upload(@RequestParam("file") MultipartFile file) {
        return ImageUploadResponse.from(imageService.upload(file));
    }

    @PostMapping("/images/{imageId}/analyze")
    public OutfitAnalysisResponse analyze(@PathVariable Long imageId) {
        return OutfitAnalysisResponse.from(imageService.analyze(imageId));
    }

    @GetMapping("/images")
    public List<ImageHistoryItemResponse> history() {
        return imageService.history().stream()
                .map(summary -> ImageHistoryItemResponse.from(summary.image(), summary.analysis()))
                .toList();
    }

    @GetMapping("/images/{imageId}")
    public ImageDetailResponse detail(@PathVariable Long imageId) {
        ImageService.ImageDetail detail = imageService.detail(imageId);
        return ImageDetailResponse.from(detail.image(), detail.analysis(), detail.correction());
    }

    @GetMapping("/uploads/{filename}")
    public ResponseEntity<Resource> upload(@PathVariable String filename) {
        Resource resource = storageService.load(filename);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
