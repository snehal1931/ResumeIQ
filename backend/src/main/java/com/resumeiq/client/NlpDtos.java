package com.resumeiq.client;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class NlpDtos {
    private NlpDtos() {
    }

    public record ExtractionResponse(
            String text,
            @JsonProperty("character_count")
            int characterCount,
            @JsonProperty("ocr_required")
            boolean ocrRequired
    ) {
    }

    public record SkillsResponse(List<String> skills) {
    }

    public record MatchResponse(
            @JsonProperty("overall_match_score")
            double overallMatchScore,
            @JsonProperty("text_similarity_score")
            double textSimilarityScore,
            @JsonProperty("skill_coverage_percentage")
            double skillCoveragePercentage,
            @JsonProperty("matched_skills")
            List<String> matchedSkills,
            @JsonProperty("missing_skills")
            List<String> missingSkills,
            @JsonProperty("component_scores")
            Map<String, Double> componentScores,
            String explanation
    ) {
    }

    public record ResumeInput(
            @JsonProperty("resume_id") String resumeId,
            @JsonProperty("resume_text") String resumeText
    ) {
    }

    public record RankRequest(
            @JsonProperty("job_description")
            String jobDescription,
            List<ResumeInput> resumes
    ) {
    }

    public record RankedResumeResponse(
            @JsonProperty("resume_id")
            String resumeId,
            int rank,
            @JsonProperty("overall_match_score")
            double overallMatchScore,
            @JsonProperty("matched_skills")
            List<String> matchedSkills,
            @JsonProperty("missing_skills")
            List<String> missingSkills,
            @JsonProperty("component_scores")
            Map<String, Double> componentScores,
            String explanation
    ) {
    }

    public record RankResponse(
            @JsonProperty("ranked_resumes")
            List<RankedResumeResponse> rankedResumes
    ) {
    }
}
