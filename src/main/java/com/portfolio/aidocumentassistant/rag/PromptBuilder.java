package com.portfolio.aidocumentassistant.rag;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {
    public String build(String question, List<RetrievedChunk> chunks) {
        StringBuilder prompt = new StringBuilder("""
                You are a document assistant. Answer only from the supplied context.
                If the context is insufficient, say so explicitly. Cite sources as [filename#chunk].

                CONTEXT
                """);
        for (RetrievedChunk chunk : chunks) {
            prompt.append("\n[").append(chunk.filename()).append('#').append(chunk.chunkIndex()).append("]\n")
                    .append(chunk.content()).append('\n');
        }
        return prompt.append("\nQUESTION\n").append(question).append("\nANSWER\n").toString();
    }
}
