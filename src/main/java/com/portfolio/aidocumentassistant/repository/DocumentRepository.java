package com.portfolio.aidocumentassistant.repository;

import com.portfolio.aidocumentassistant.domain.Document;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    List<Document> findAllByOwnerIdOrderByUploadedAtDesc(UUID ownerId);
    Optional<Document> findByIdAndOwnerId(UUID id, UUID ownerId);
}
