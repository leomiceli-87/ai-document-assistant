package com.portfolio.aidocumentassistant.embedding;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LocalHashEmbeddingProviderTest {

    private final LocalHashEmbeddingProvider provider = new LocalHashEmbeddingProvider();

    @Test
    void generatesDeterministicNormalizedVectors() {
        float[] first = provider.embed("Java Spring PostgreSQL");
        float[] second = provider.embed("Java Spring PostgreSQL");

        assertThat(first).hasSize(384).containsExactly(second);
        double magnitude = Math.sqrt(java.util.stream.IntStream.range(0, first.length)
                .mapToDouble(index -> first[index] * first[index])
                .sum());
        assertThat(magnitude).isCloseTo(1.0, within(0.0001));
    }

    private static org.assertj.core.data.Offset<Double> within(double value) {
        return org.assertj.core.data.Offset.offset(value);
    }
}
