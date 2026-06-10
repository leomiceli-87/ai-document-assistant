package com.portfolio.aidocumentassistant.ai;

import com.portfolio.aidocumentassistant.rag.RetrievedChunk;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.chat-provider", havingValue = "local", matchIfMissing = true)
public class LocalExtractiveChatProvider implements ChatProvider {

    @Override
    public String answer(String question, String prompt, List<RetrievedChunk> context) {
        if (context.isEmpty()) {
            return "Non ho trovato contenuti pertinenti nei documenti indicizzati.";
        }
        Set<String> terms = Arrays.stream(question.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(term -> term.length() > 2)
                .collect(Collectors.toSet());

        String evidence = context.stream()
                .flatMap(chunk -> Arrays.stream(chunk.content().split("(?<=[.!?])\\s+"))
                        .map(sentence -> new ScoredSentence(sentence, sentenceScore(sentence, terms))))
                .sorted(Comparator.comparingInt(ScoredSentence::score).reversed())
                .limit(3)
                .map(ScoredSentence::text)
                .collect(Collectors.joining(" "));
        if (evidence.isBlank()) {
            evidence = context.getFirst().content();
        }
        return evidence + "\n\nRisposta generata dal provider locale estrattivo; consultare le fonti allegate.";
    }

    private int sentenceScore(String sentence, Set<String> terms) {
        String normalized = sentence.toLowerCase(Locale.ROOT);
        return (int) terms.stream().filter(normalized::contains).count();
    }

    @Override public String name() { return "local-extractive-v1"; }

    private record ScoredSentence(String text, int score) {
    }
}
