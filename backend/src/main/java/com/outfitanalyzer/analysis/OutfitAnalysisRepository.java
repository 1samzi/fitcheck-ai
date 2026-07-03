package com.outfitanalyzer.analysis;

import com.outfitanalyzer.image.ImageRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutfitAnalysisRepository extends JpaRepository<OutfitAnalysis, Long> {
    Optional<OutfitAnalysis> findFirstByImageOrderByCreatedAtDesc(ImageRecord image);

    @EntityGraph(attributePaths = "image")
    List<OutfitAnalysis> findAllByImageIn(List<ImageRecord> images);
}
