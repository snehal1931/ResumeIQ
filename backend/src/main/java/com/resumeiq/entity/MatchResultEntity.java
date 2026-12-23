package com.resumeiq.entity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "match_results")
public class MatchResultEntity {
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false)
    private ResumeEntity resume;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_description_id", nullable = false)
    private JobDescriptionEntity jobDescription;

    @Column(nullable = false)
    private double overallMatchScore;

    @Column(nullable = false)
    private double textSimilarityScore;

    @Column(nullable = false)
    private double skillCoveragePercentage;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "match_result_matched_skills",
            joinColumns = @JoinColumn(name = "match_result_id")
    )
    @Column(name = "skill_name", nullable = false)
    private Set<String> matchedSkills = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "match_result_missing_skills",
            joinColumns = @JoinColumn(name = "match_result_id")
    )
    @Column(name = "skill_name", nullable = false)
    private Set<String> missingSkills = new LinkedHashSet<>();

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    private Integer rank;

    @Column(nullable = false)
    private Instant createdAt;

    protected MatchResultEntity() {
    }

    public MatchResultEntity(
            ResumeEntity resume,
            JobDescriptionEntity jobDescription,
            double overallMatchScore,
            double textSimilarityScore,
            double skillCoveragePercentage,
            Set<String> matchedSkills,
            Set<String> missingSkills,
            String explanation,
            Integer rank
    ) {
        this.resume = resume;
        this.jobDescription = jobDescription;
        this.overallMatchScore = overallMatchScore;
        this.textSimilarityScore = textSimilarityScore;
        this.skillCoveragePercentage = skillCoveragePercentage;
        this.matchedSkills = new LinkedHashSet<>(matchedSkills);
        this.missingSkills = new LinkedHashSet<>(missingSkills);
        this.explanation = explanation;
        this.rank = rank;
    }

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public ResumeEntity getResume() {
        return resume;
    }

    public JobDescriptionEntity getJobDescription() {
        return jobDescription;
    }

    public double getOverallMatchScore() {
        return overallMatchScore;
    }

    public double getTextSimilarityScore() {
        return textSimilarityScore;
    }

    public double getSkillCoveragePercentage() {
        return skillCoveragePercentage;
    }

    public Set<String> getMatchedSkills() {
        return matchedSkills;
    }

    public Set<String> getMissingSkills() {
        return missingSkills;
    }

    public String getExplanation() {
        return explanation;
    }

    public Integer getRank() {
        return rank;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
