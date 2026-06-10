package com.portfolio.aidocumentassistant;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.aidocumentassistant.domain.Document;
import com.portfolio.aidocumentassistant.domain.DocumentChunk;
import com.portfolio.aidocumentassistant.domain.User;
import com.portfolio.aidocumentassistant.embedding.EmbeddingProvider;
import com.portfolio.aidocumentassistant.embedding.VectorStore;
import com.portfolio.aidocumentassistant.repository.DocumentChunkRepository;
import com.portfolio.aidocumentassistant.repository.DocumentRepository;
import com.portfolio.aidocumentassistant.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
class VectorSearchIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("pgvector/pgvector:pg16")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired UserRepository userRepository;
    @Autowired DocumentRepository documentRepository;
    @Autowired DocumentChunkRepository chunkRepository;
    @Autowired EmbeddingProvider embeddingProvider;
    @Autowired VectorStore vectorStore;

    @Test
    @Transactional
    void semanticSearchReturnsOnlyDocumentsOwnedByUser() {
        User owner = userRepository.save(new User("owner@example.com", "hash", "Owner"));
        User other = userRepository.save(new User("other@example.com", "hash", "Other"));
        persistChunk(owner, "java.pdf", "Spring Boot and Java create robust backend services.");
        persistChunk(other, "private.pdf", "Spring Boot secret owned by another user.");

        var results = vectorStore.search(owner.getId(), List.of(), embeddingProvider.embed("Java backend"), 5);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().filename()).isEqualTo("java.pdf");
    }

    private void persistChunk(User owner, String filename, String content) {
        Document document = documentRepository.save(
                new Document(filename, "application/pdf", 100, content, owner));
        DocumentChunk chunk = chunkRepository.saveAndFlush(new DocumentChunk(document, 0, content));
        vectorStore.saveEmbedding(chunk.getId(), embeddingProvider.embed(content));
    }
}
