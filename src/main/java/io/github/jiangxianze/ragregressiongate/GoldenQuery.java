package io.github.jiangxianze.ragregressiongate;

import java.util.List;

public record GoldenQuery(
        String id,
        String text,
        List<String> requiredDocuments,
        List<String> requiredChunks,
        int topK) {

    public GoldenQuery {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("query id is required");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("query text is required for " + id);
        }
        requiredDocuments = requiredDocuments == null ? List.of() : List.copyOf(requiredDocuments);
        requiredChunks = requiredChunks == null ? List.of() : List.copyOf(requiredChunks);
        if (requiredDocuments.isEmpty() && requiredChunks.isEmpty()) {
            throw new IllegalArgumentException("requiredDocuments or requiredChunks is required for " + id);
        }
        topK = topK <= 0 ? 5 : topK;
    }
}
