package com.portfolio.aidocumentassistant.dto;

import java.time.Instant;
import java.util.UUID;

public final class DocumentDtos {
    private DocumentDtos() {
    }

    public record DocumentResponse(
            UUID id,
            String filename,
            String contentType,
            long fileSize,
            Instant uploadedAt,
            int chunkCount) {
    }
}
