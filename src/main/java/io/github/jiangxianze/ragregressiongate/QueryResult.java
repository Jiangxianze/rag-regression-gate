package io.github.jiangxianze.ragregressiongate;

import java.util.List;

public record QueryResult(String queryId, long latencyMs, List<RetrievedItem> items) {
    public QueryResult {
        if (queryId == null || queryId.isBlank()) {
            throw new IllegalArgumentException("queryId is required");
        }
        latencyMs = Math.max(0, latencyMs);
        items = items == null ? List.of() : List.copyOf(items);
    }

    static QueryResult empty(String queryId) {
        return new QueryResult(queryId, 0, List.of());
    }
}
