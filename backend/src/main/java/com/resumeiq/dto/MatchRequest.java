package com.resumeiq.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record MatchRequest(
        @NotNull UUID resumeId,
        @NotNull UUID jobDescriptionId
) {
}
