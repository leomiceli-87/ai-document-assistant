package com.portfolio.aidocumentassistant.repository;

import com.portfolio.aidocumentassistant.domain.ChatHistory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, UUID> {
    List<ChatHistory> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
}
