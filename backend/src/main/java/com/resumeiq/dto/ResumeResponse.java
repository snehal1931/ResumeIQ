package com.resumeiq.dto;

import java.time.Instant;
import java.util.UUID;

public record ResumeResponse(
        UUID id,
        String originalFilename,
        int characterCount,
        Instant createdAt
) {
}
