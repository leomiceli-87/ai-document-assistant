package com.portfolio.aidocumentassistant.embedding;

import java.util.StringJoiner;

public final class VectorFormatter {
    private VectorFormatter() {
    }

    public static String format(float[] vector) {
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (float value : vector) {
            joiner.add(Float.toString(value));
        }
        return joiner.toString();
    }
}
