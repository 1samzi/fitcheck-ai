package com.outfitanalyzer.correction;

import com.outfitanalyzer.analysis.OutfitAnalysis;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "user_corrections")
public class UserCorrection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id", nullable = false)
    private OutfitAnalysis analysis;

    @Column(name = "corrected_top")
    private String correctedTop;

    @Column(name = "corrected_bottom")
    private String correctedBottom;

    @Column(name = "corrected_shoes")
    private String correctedShoes;

    @Column(name = "corrected_outerwear")
    private String correctedOuterwear;

    @Column(name = "corrected_accessories")
    private String correctedAccessories;

    @Column(name = "corrected_colors")
    private String correctedColors;

    @Column(name = "corrected_style_summary", columnDefinition = "text")
    private String correctedStyleSummary;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected UserCorrection() {
    }

    public UserCorrection(OutfitAnalysis analysis) {
        this.analysis = analysis;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public void update(CorrectionRequest request) {
        correctedTop = request.correctedTop();
        correctedBottom = request.correctedBottom();
        correctedShoes = request.correctedShoes();
        correctedOuterwear = request.correctedOuterwear();
        correctedAccessories = request.correctedAccessories();
        correctedColors = request.correctedColors();
        correctedStyleSummary = request.correctedStyleSummary();
        notes = request.notes();
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCorrectedTop() {
        return correctedTop;
    }

    public String getCorrectedBottom() {
        return correctedBottom;
    }

    public String getCorrectedShoes() {
        return correctedShoes;
    }

    public String getCorrectedOuterwear() {
        return correctedOuterwear;
    }

    public String getCorrectedAccessories() {
        return correctedAccessories;
    }

    public String getCorrectedColors() {
        return correctedColors;
    }

    public String getCorrectedStyleSummary() {
        return correctedStyleSummary;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
