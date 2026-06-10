package com.portfolio.aidocumentassistant.rag;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.aidocumentassistant.ai.ChatProvider;
import com.portfolio.aidocumentassistant.config.RagProperties;
import com.portfolio.aidocumentassistant.domain.ChatHistory;
import com.portfolio.aidocumentassistant.dto.ChatDtos.AskRequest;
import com.portfolio.aidocumentassistant.dto.ChatDtos.AskResponse;
import com.portfolio.aidocumentassistant.dto.ChatDtos.ChatHistoryResponse;
import com.portfolio.aidocumentassistant.dto.ChatDtos.SourceResponse;
import com.portfolio.aidocumentassistant.embedding.EmbeddingProvider;
import com.portfolio.aidocumentassistant.embedding.VectorStore;
import com.portfolio.aidocumentassistant.repository.ChatHistoryRepository;
import com.portfolio.aidocumentassistant.service.UserService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RagService {

    private final EmbeddingProvider embeddingProvider;
    private final VectorStore vectorStore;
    private final PromptBuilder promptBuilder;
    private final ChatProvider chatProvider;
    private final ChatHistoryRepository historyRepository;
    private final UserService userService;
    private final ObjectMapper objectMapper;
    private final RagProperties properties;

    public RagService(
            EmbeddingProvider embeddingProvider,
            VectorStore vectorStore,
            PromptBuilder promptBuilder,
            ChatProvider chatProvider,
            ChatHistoryRepository historyRepository,
            UserService userService,
            ObjectMapper objectMapper,
            RagProperties properties) {
        this.embeddingProvider = embeddingProvider;
        this.vectorStore = vectorStore;
        this.promptBuilder = promptBuilder;
        this.chatProvider = chatProvider;
        this.historyRepository = historyRepository;
        this.userService = userService;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Transactional
    public AskResponse ask(UUID userId, AskRequest request) {
        int topK = request.topK() == null ? properties.defaultTopK() : request.topK();
        List<RetrievedChunk> chunks = vectorStore.search(
                userId, request.documentIds(), embeddingProvider.embed(request.question()), topK);
        String prompt = promptBuilder.build(request.question(), chunks);
        String answer = chatProvider.answer(request.question(), prompt, chunks);
        List<SourceResponse> sources = chunks.stream().map(this::source).toList();
        ChatHistory history = historyRepository.save(new ChatHistory(
                request.question(), answer, writeSources(sources), userService.require(userId)));
        return new AskResponse(
                history.getId(), history.getQuestion(), history.getAnswer(), history.getCreatedAt(), sources);
    }

    @Transactional(readOnly = true)
    public List<ChatHistoryResponse> history(UUID userId) {
        return historyRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(item -> new ChatHistoryResponse(
                        item.getId(),
                        item.getQuestion(),
                        item.getAnswer(),
                        item.getCreatedAt(),
                        readSources(item.getSourcesJson())))
                .toList();
    }

    private SourceResponse source(RetrievedChunk chunk) {
        String excerpt = chunk.content().length() <= 280
                ? chunk.content()
                : chunk.content().substring(0, 277) + "...";
        return new SourceResponse(
                chunk.documentId(), chunk.filename(), chunk.chunkIndex(), excerpt, chunk.score());
    }

    private String writeSources(List<SourceResponse> sources) {
        try {
            return objectMapper.writeValueAsString(sources);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize answer sources", ex);
        }
    }

    private List<SourceResponse> readSources(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to deserialize answer sources", ex);
        }
    }
}
