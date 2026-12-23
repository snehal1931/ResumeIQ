package com.resumeiq.dto;

import java.time.Instant;
import java.util.UUID;

public record JobDescriptionResponse(
        UUID id,
        String title,
        String description,
        Instant createdAt
) {
}
