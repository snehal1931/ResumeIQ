package com.resumeiq.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record RankRequest(
        @NotNull UUID jobDescriptionId,
        @NotEmpty List<@NotNull UUID> resumeIds
) {
}
