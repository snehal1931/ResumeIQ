package com.resumeiq.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "extracted_skills")
public class ExtractedSkillEntity {
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String skillName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id")
    private ResumeEntity resume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_description_id")
    private JobDescriptionEntity jobDescription;

    protected ExtractedSkillEntity() {
    }

    public ExtractedSkillEntity(String skillName) {
        this.skillName = skillName;
    }

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    void assignResume(ResumeEntity resume) {
        this.resume = resume;
    }

    void assignJobDescription(JobDescriptionEntity jobDescription) {
        this.jobDescription = jobDescription;
    }

    public UUID getId() {
        return id;
    }

    public String getSkillName() {
        return skillName;
    }
}
