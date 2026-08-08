package io.github.jiangxianze.ragregressiongate;

import java.util.LinkedHashMap;
import java.util.Map;

public record RetrievalRun(String name, Map<String, QueryResult> results) {
    public RetrievalRun {
        name = name == null || name.isBlank() ? "retrieval-run" : name;
        results = results == null ? Map.of() : Map.copyOf(new LinkedHashMap<>(results));
    }

    public QueryResult result(String queryId) {
        return results.getOrDefault(queryId, QueryResult.empty(queryId));
    }
}
