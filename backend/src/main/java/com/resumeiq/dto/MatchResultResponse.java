package com.resumeiq.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MatchResultResponse(
        UUID id,
        UUID resumeId,
        UUID jobDescriptionId,
        double overallMatchScore,
        double textSimilarityScore,
        double skillCoveragePercentage,
        List<String> matchedSkills,
        List<String> missingSkills,
        String explanation,
        Integer rank,
        Instant createdAt
) {
}
