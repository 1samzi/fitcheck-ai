package com.outfitanalyzer.correction;

import com.outfitanalyzer.analysis.OutfitAnalysis;
import com.outfitanalyzer.analysis.OutfitAnalysisRepository;
import com.outfitanalyzer.api.CorrectionResponse;
import com.outfitanalyzer.common.NotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analyses")
public class CorrectionController {
    private final OutfitAnalysisRepository analysisRepository;
    private final UserCorrectionRepository correctionRepository;

    public CorrectionController(
            OutfitAnalysisRepository analysisRepository,
            UserCorrectionRepository correctionRepository
    ) {
        this.analysisRepository = analysisRepository;
        this.correctionRepository = correctionRepository;
    }

    @PostMapping("/{analysisId}/correction")
    @Transactional
    public CorrectionResponse save(@PathVariable Long analysisId, @RequestBody CorrectionRequest request) {
        OutfitAnalysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new NotFoundException("Analysis was not found."));

        UserCorrection correction = correctionRepository.findFirstByAnalysisOrderByUpdatedAtDesc(analysis)
                .orElseGet(() -> new UserCorrection(analysis));
        correction.update(request);
        return CorrectionResponse.from(correctionRepository.save(correction));
    }
}
