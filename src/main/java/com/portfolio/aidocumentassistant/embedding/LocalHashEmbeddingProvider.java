package com.portfolio.aidocumentassistant.embedding;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.embedding-provider", havingValue = "local", matchIfMissing = true)
public class LocalHashEmbeddingProvider implements EmbeddingProvider {

    public static final int DIMENSIONS = 384;

    @Override
    public float[] embed(String text) {
        float[] vector = new float[DIMENSIONS];
        String[] tokens = text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+");
        for (String token : tokens) {
            if (token.length() < 2) {
                continue;
            }
            byte[] bytes = token.getBytes(StandardCharsets.UTF_8);
            int hash = 0x811c9dc5;
            for (byte value : bytes) {
                hash ^= value & 0xff;
                hash *= 0x01000193;
            }
            int index = Math.floorMod(hash, DIMENSIONS);
            vector[index] += ((hash >>> 8) & 1) == 0 ? 1.0f : -1.0f;
        }
        normalize(vector);
        return vector;
    }

    private void normalize(float[] vector) {
        double sum = 0;
        for (float value : vector) {
            sum += value * value;
        }
        if (sum == 0) {
            return;
        }
        float norm = (float) Math.sqrt(sum);
        for (int i = 0; i < vector.length; i++) {
            vector[i] /= norm;
        }
    }

    @Override public int dimensions() { return DIMENSIONS; }
    @Override public String name() { return "local-hash-v1"; }
}
