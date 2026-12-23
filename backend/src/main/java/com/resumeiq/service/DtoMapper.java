package com.resumeiq.service;

import java.util.List;

import com.resumeiq.dto.JobDescriptionResponse;
import com.resumeiq.dto.MatchResultResponse;
import com.resumeiq.dto.ResumeResponse;
import com.resumeiq.entity.JobDescriptionEntity;
import com.resumeiq.entity.MatchResultEntity;
import com.resumeiq.entity.ResumeEntity;

final class DtoMapper {
    private DtoMapper() {
    }

    static ResumeResponse toResumeResponse(ResumeEntity resume) {
        return new ResumeResponse(
                resume.getId(),
                resume.getOriginalFilename(),
                resume.getExtractedText().length(),
                resume.getCreatedAt()
        );
    }

    static JobDescriptionResponse toJobDescriptionResponse(
            JobDescriptionEntity jobDescription
    ) {
        return new JobDescriptionResponse(
                jobDescription.getId(),
                jobDescription.getTitle(),
                jobDescription.getDescription(),
                jobDescription.getCreatedAt()
        );
    }

    static MatchResultResponse toMatchResultResponse(
            MatchResultEntity matchResult
    ) {
        return new MatchResultResponse(
                matchResult.getId(),
                matchResult.getResume().getId(),
                matchResult.getJobDescription().getId(),
                matchResult.getOverallMatchScore(),
                matchResult.getTextSimilarityScore(),
                matchResult.getSkillCoveragePercentage(),
                List.copyOf(matchResult.getMatchedSkills()),
                List.copyOf(matchResult.getMissingSkills()),
                matchResult.getExplanation(),
                matchResult.getRank(),
                matchResult.getCreatedAt()
        );
    }
}
