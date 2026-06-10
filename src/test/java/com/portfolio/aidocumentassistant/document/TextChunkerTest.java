package com.portfolio.aidocumentassistant.document;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.aidocumentassistant.config.RagProperties;
import org.junit.jupiter.api.Test;

class TextChunkerTest {

    @Test
    void createsOverlappingChunksWithoutLosingContentBoundaries() {
        TextChunker chunker = new TextChunker(new RagProperties(200, 30, 3));
        String text = ("Spring Boot provides production-ready Java services. "
                + "Retrieval augmented generation grounds answers in private documents. ").repeat(8);

        var chunks = chunker.chunk(text);

        assertThat(chunks).hasSizeGreaterThan(2);
        assertThat(chunks).allMatch(chunk -> !chunk.isBlank() && chunk.length() <= 200);
        assertThat(chunks.getFirst()).startsWith("Spring Boot");
    }
}
