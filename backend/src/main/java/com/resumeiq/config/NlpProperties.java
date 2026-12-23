package com.resumeiq.config;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "resumeiq.nlp")
public record NlpProperties(
        URI baseUrl,
        Duration connectTimeout,
        Duration readTimeout
) {
}
