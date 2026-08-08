package io.github.jiangxianze.ragregressiongate;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RunCapture {
    private RunCapture() {
    }

    public static RetrievalRun capture(String name, GoldenSuite suite, RetrievalAdapter adapter) {
        Map<String, QueryResult> results = new LinkedHashMap<>();
        for (GoldenQuery query : suite.queries()) {
            results.put(query.id(), adapter.retrieve(query));
        }
        return new RetrievalRun(name, results);
    }
}
