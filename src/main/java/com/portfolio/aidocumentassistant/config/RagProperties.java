package com.portfolio.aidocumentassistant.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.rag")
public record RagProperties(
        @Min(200) int chunkSize,
        @Min(0) int chunkOverlap,
        @Min(1) @Max(20) int defaultTopK) {

    public RagProperties {
        if (chunkOverlap >= chunkSize) {
            throw new IllegalArgumentException("Chunk overlap must be smaller than chunk size");
        }
    }
}
