package com.portfolio.aidocumentassistant.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ChatDtos {
    private ChatDtos() {
    }

    public record AskRequest(
            @NotBlank @Size(max = 2000) String question,
            List<UUID> documentIds,
            @Min(1) @Max(10) Integer topK) {
    }

    public record SourceResponse(
            UUID documentId,
            String filename,
            int chunkIndex,
            String excerpt,
            double score) {
    }

    public record AskResponse(
            UUID chatId,
            String question,
            String answer,
            Instant createdAt,
            List<SourceResponse> sources) {
    }

    public record ChatHistoryResponse(
            UUID id,
            String question,
            String answer,
            Instant createdAt,
            List<SourceResponse> sources) {
    }
}
