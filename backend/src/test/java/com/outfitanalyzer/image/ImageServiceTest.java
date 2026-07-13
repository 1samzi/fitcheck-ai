package com.outfitanalyzer.image;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.outfitanalyzer.analysis.AiVisionResult;
import com.outfitanalyzer.analysis.OutfitAnalysis;
import com.outfitanalyzer.analysis.OutfitAnalysisRepository;
import com.outfitanalyzer.analysis.OutfitDescription;
import com.outfitanalyzer.analysis.OutfitVisionClient;
import com.outfitanalyzer.correction.UserCorrectionRepository;
import com.outfitanalyzer.user.DefaultUserService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImageServiceTest {

    @Mock
    ImageStorageService storageService;

    @Mock
    ImageRepository imageRepository;

    @Mock
    OutfitAnalysisRepository analysisRepository;

    @Mock
    UserCorrectionRepository correctionRepository;

    @Mock
    DefaultUserService defaultUserService;

    @Mock
    OutfitVisionClient visionClient;

    @Test
    void analyzeDelegatesToConfiguredVisionClientAndPersistsResult() {
        ImageRecord image = new ImageRecord(
                null,
                "outfit.png",
                "stored.png",
                "C:\\temp\\stored.png",
                "image/png",
                123
        );
        OutfitDescription description = new OutfitDescription(
                "blue top",
                "black pants",
                "white shoes",
                "not visible",
                "watch",
                "blue, black, white",
                "casual",
                "high confidence"
        );

        when(imageRepository.findById(42L)).thenReturn(Optional.of(image));
        when(visionClient.analyze(any(), any())).thenReturn(new AiVisionResult(description, "{\"provider\":\"test\"}"));
        when(analysisRepository.save(any(OutfitAnalysis.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ImageService imageService = new ImageService(
                storageService,
                imageRepository,
                analysisRepository,
                correctionRepository,
                defaultUserService,
                visionClient
        );

        OutfitAnalysis analysis = imageService.analyze(42L);

        assertThat(analysis.getStyleSummary()).isEqualTo("casual");
        assertThat(analysis.getRawAiResponse()).contains("provider");
        verify(visionClient).analyze(any(), any());

        ArgumentCaptor<OutfitAnalysis> captor = ArgumentCaptor.forClass(OutfitAnalysis.class);
        verify(analysisRepository).save(captor.capture());
        assertThat(captor.getValue().getTopDescription()).isEqualTo("blue top");
    }
}
