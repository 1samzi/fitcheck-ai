package com.outfitanalyzer.analysis;

import com.outfitanalyzer.image.ImageRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "outfit_analyses")
public class OutfitAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "image_id", nullable = false)
    private ImageRecord image;

    @Column(name = "raw_ai_response", nullable = false, columnDefinition = "text")
    private String rawAiResponse;

    @Column(name = "top_description")
    private String topDescription;

    @Column(name = "bottom_description")
    private String bottomDescription;

    @Column(name = "shoes_description")
    private String shoesDescription;

    @Column(name = "outerwear_description")
    private String outerwearDescription;

    @Column(name = "accessories_description")
    private String accessoriesDescription;

    private String colors;

    @Column(name = "style_summary", columnDefinition = "text")
    private String styleSummary;

    @Column(name = "confidence_notes", columnDefinition = "text")
    private String confidenceNotes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected OutfitAnalysis() {
    }

    public OutfitAnalysis(ImageRecord image, OutfitDescription description, String rawAiResponse) {
        this.image = image;
        this.rawAiResponse = rawAiResponse;
        this.topDescription = description.topDescription();
        this.bottomDescription = description.bottomDescription();
        this.shoesDescription = description.shoesDescription();
        this.outerwearDescription = description.outerwearDescription();
        this.accessoriesDescription = description.accessoriesDescription();
        this.colors = description.colors();
        this.styleSummary = description.styleSummary();
        this.confidenceNotes = description.confidenceNotes();
    }

    public Long getId() {
        return id;
    }

    public ImageRecord getImage() {
        return image;
    }

    public String getRawAiResponse() {
        return rawAiResponse;
    }

    public String getTopDescription() {
        return topDescription;
    }

    public String getBottomDescription() {
        return bottomDescription;
    }

    public String getShoesDescription() {
        return shoesDescription;
    }

    public String getOuterwearDescription() {
        return outerwearDescription;
    }

    public String getAccessoriesDescription() {
        return accessoriesDescription;
    }

    public String getColors() {
        return colors;
    }

    public String getStyleSummary() {
        return styleSummary;
    }

    public String getConfidenceNotes() {
        return confidenceNotes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
