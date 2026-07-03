package com.outfitanalyzer.correction;

import com.outfitanalyzer.analysis.OutfitAnalysis;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCorrectionRepository extends JpaRepository<UserCorrection, Long> {
    Optional<UserCorrection> findFirstByAnalysisOrderByUpdatedAtDesc(OutfitAnalysis analysis);
}
