package com.portfolio.aidocumentassistant.document;

import com.portfolio.aidocumentassistant.config.RagProperties;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TextChunker {

    private final RagProperties properties;

    public TextChunker(RagProperties properties) {
        this.properties = properties;
    }

    public List<String> chunk(String text) {
        String normalized = text.replaceAll("\\s+", " ").trim();
        if (normalized.isEmpty()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int targetEnd = Math.min(start + properties.chunkSize(), normalized.length());
            int end = findBoundary(normalized, start, targetEnd);
            chunks.add(normalized.substring(start, end).trim());
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(start + 1, end - properties.chunkOverlap());
        }
        return chunks;
    }

    private int findBoundary(String text, int start, int targetEnd) {
        if (targetEnd == text.length()) {
            return targetEnd;
        }
        int minimum = start + properties.chunkSize() / 2;
        for (int i = targetEnd; i >= minimum; i--) {
            char previous = text.charAt(i - 1);
            if (previous == '.' || previous == '!' || previous == '?' || previous == '\n') {
                return i;
            }
        }
        int space = text.lastIndexOf(' ', targetEnd);
        return space >= minimum ? space : targetEnd;
    }
}
