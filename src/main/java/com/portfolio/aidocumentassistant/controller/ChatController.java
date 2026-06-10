package com.portfolio.aidocumentassistant.controller;

import com.portfolio.aidocumentassistant.dto.ChatDtos.AskRequest;
import com.portfolio.aidocumentassistant.dto.ChatDtos.AskResponse;
import com.portfolio.aidocumentassistant.dto.ChatDtos.ChatHistoryResponse;
import com.portfolio.aidocumentassistant.rag.RagService;
import com.portfolio.aidocumentassistant.security.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final RagService ragService;

    public ChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public AskResponse ask(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody AskRequest request) {
        return ragService.ask(principal.id(), request);
    }

    @GetMapping("/history")
    public List<ChatHistoryResponse> history(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ragService.history(principal.id());
    }
}
