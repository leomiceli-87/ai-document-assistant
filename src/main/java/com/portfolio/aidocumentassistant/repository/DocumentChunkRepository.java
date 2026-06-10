package com.portfolio.aidocumentassistant.repository;

import com.portfolio.aidocumentassistant.domain.DocumentChunk;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, UUID> {
    long countByDocumentId(UUID documentId);
}
