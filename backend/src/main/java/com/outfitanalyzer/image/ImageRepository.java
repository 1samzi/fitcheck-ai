package com.outfitanalyzer.image;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<ImageRecord, Long> {
    @EntityGraph(attributePaths = "user")
    List<ImageRecord> findAllByOrderByUploadedAtDesc();
}
