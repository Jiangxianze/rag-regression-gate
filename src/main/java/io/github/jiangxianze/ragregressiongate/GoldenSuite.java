package io.github.jiangxianze.ragregressiongate;

import java.util.HashSet;
import java.util.List;

public record GoldenSuite(String suite, List<GoldenQuery> queries, GateThresholds thresholds) {
    public GoldenSuite {
        suite = suite == null || suite.isBlank() ? "retrieval-suite" : suite;
        queries = queries == null ? List.of() : List.copyOf(queries);
        thresholds = thresholds == null ? new GateThresholds(0, 0, 0, 0) : thresholds;
        if (queries.isEmpty()) {
            throw new IllegalArgumentException("at least one golden query is required");
        }
        var ids = new HashSet<String>();
        for (GoldenQuery query : queries) {
            if (!ids.add(query.id())) {
                throw new IllegalArgumentException("duplicate query id: " + query.id());
            }
        }
    }
}
