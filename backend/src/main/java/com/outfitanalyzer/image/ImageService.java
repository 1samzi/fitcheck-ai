package com.outfitanalyzer.image;

import com.outfitanalyzer.analysis.AiVisionResult;
import com.outfitanalyzer.analysis.AiVisionService;
import com.outfitanalyzer.analysis.OutfitAnalysis;
import com.outfitanalyzer.analysis.OutfitAnalysisRepository;
import com.outfitanalyzer.common.NotFoundException;
import com.outfitanalyzer.correction.UserCorrection;
import com.outfitanalyzer.correction.UserCorrectionRepository;
import com.outfitanalyzer.user.AppUser;
import com.outfitanalyzer.user.DefaultUserService;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageService {
    private final ImageStorageService storageService;
    private final ImageRepository imageRepository;
    private final OutfitAnalysisRepository analysisRepository;
    private final UserCorrectionRepository correctionRepository;
    private final DefaultUserService defaultUserService;
    private final AiVisionService aiVisionService;

    public ImageService(
            ImageStorageService storageService,
            ImageRepository imageRepository,
            OutfitAnalysisRepository analysisRepository,
            UserCorrectionRepository correctionRepository,
            DefaultUserService defaultUserService,
            AiVisionService aiVisionService
    ) {
        this.storageService = storageService;
        this.imageRepository = imageRepository;
        this.analysisRepository = analysisRepository;
        this.correctionRepository = correctionRepository;
        this.defaultUserService = defaultUserService;
        this.aiVisionService = aiVisionService;
    }

    @Transactional
    public ImageRecord upload(MultipartFile file) {
        AppUser user = defaultUserService.getOrCreateDefaultUser();
        StoredFile storedFile = storageService.store(file);
        return imageRepository.save(new ImageRecord(
                user,
                storedFile.originalFilename(),
                storedFile.storedFilename(),
                storedFile.filePath(),
                storedFile.contentType(),
                storedFile.fileSize()
        ));
    }

    @Transactional
    public OutfitAnalysis analyze(Long imageId) {
        ImageRecord image = getImage(imageId);
        AiVisionResult result = aiVisionService.analyze(Path.of(image.getFilePath()), image.getContentType());
        return analysisRepository.save(new OutfitAnalysis(image, result.description(), result.rawResponse()));
    }

    @Transactional(readOnly = true)
    public List<ImageSummary> history() {
        List<ImageRecord> images = imageRepository.findAllByOrderByUploadedAtDesc();
        Map<Long, OutfitAnalysis> latestByImageId = analysisRepository.findAllByImageIn(images).stream()
                .collect(Collectors.toMap(
                        analysis -> analysis.getImage().getId(),
                        analysis -> analysis,
                        (first, second) -> Comparator
                                .comparing(OutfitAnalysis::getCreatedAt)
                                .compare(first, second) >= 0 ? first : second
                ));

        return images.stream()
                .map(image -> new ImageSummary(image, latestByImageId.get(image.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ImageDetail detail(Long imageId) {
        ImageRecord image = getImage(imageId);
        OutfitAnalysis analysis = analysisRepository.findFirstByImageOrderByCreatedAtDesc(image).orElse(null);
        UserCorrection correction = Optional.ofNullable(analysis)
                .flatMap(correctionRepository::findFirstByAnalysisOrderByUpdatedAtDesc)
                .orElse(null);
        return new ImageDetail(image, analysis, correction);
    }

    private ImageRecord getImage(Long imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("Image was not found."));
    }

    public record ImageSummary(ImageRecord image, OutfitAnalysis analysis) {
    }

    public record ImageDetail(ImageRecord image, OutfitAnalysis analysis, UserCorrection correction) {
    }
}
