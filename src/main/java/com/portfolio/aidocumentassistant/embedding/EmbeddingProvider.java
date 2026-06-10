package com.portfolio.aidocumentassistant.embedding;

public interface EmbeddingProvider {
    float[] embed(String text);
    int dimensions();
    String name();
}
