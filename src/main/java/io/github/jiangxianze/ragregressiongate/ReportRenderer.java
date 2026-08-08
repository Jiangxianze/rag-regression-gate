package io.github.jiangxianze.ragregressiongate;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReportRenderer {
    private ReportRenderer() {
    }

    public static String render(RegressionReport report, ReportFormat format) throws JsonProcessingException {
        return switch (format) {
            case TEXT -> text(report);
            case JSON -> RagGateFiles.JSON.writerWithDefaultPrettyPrinter().writeValueAsString(report);
            case SARIF -> RagGateFiles.JSON.writerWithDefaultPrettyPrinter().writeValueAsString(sarif(report));
        };
    }

    private static String text(RegressionReport report) {
        StringBuilder output = new StringBuilder();
        output.append(report.passed() ? "PASS" : "FAIL")
                .append(" RAG Regression Gate — ").append(report.suite()).append('\n');
        output.append("baseline=").append(report.baselineRun())
                .append(" candidate=").append(report.candidateRun()).append('\n');
        output.append("metric                 baseline   candidate   delta\n");
        metric(output, "recall@k", report.baseline().recallAtK(), report.candidate().recallAtK());
        metric(output, "precision@k", report.baseline().precisionAtK(), report.candidate().precisionAtK());
        metric(output, "MRR", report.baseline().mrr(), report.candidate().mrr());
        metric(output, "nDCG", report.baseline().ndcg(), report.candidate().ndcg());
        metric(output, "hit rate", report.baseline().hitRate(), report.candidate().hitRate());
        output.append("p95 latency (ms)       %8.1f   %9.1f   %+6.1f%n"
                .formatted(report.baseline().p95LatencyMs(), report.candidate().p95LatencyMs(),
                        report.candidate().p95LatencyMs() - report.baseline().p95LatencyMs()));
        if (!report.violations().isEmpty()) {
            output.append("\nViolations:\n");
            report.violations().forEach(value -> output.append("- ").append(value).append('\n'));
        }
        List<QueryDiff> changed = report.queries().stream()
                .filter(query -> !query.lost().isEmpty() || !query.gained().isEmpty())
                .toList();
        if (!changed.isEmpty()) {
            output.append("\nRetrieval changes:\n");
            for (QueryDiff query : changed) {
                output.append("- ").append(query.queryId())
                        .append(" lost=").append(query.lost())
                        .append(" gained=").append(query.gained()).append('\n');
            }
        }
        return output.toString();
    }

    private static void metric(StringBuilder output, String name, double before, double after) {
        output.append("%-22s %8.4f   %9.4f   %+6.4f%n".formatted(name, before, after, after - before));
    }

    private static Map<String, Object> sarif(RegressionReport report) {
        List<Map<String, Object>> results = new ArrayList<>();
        for (String violation : report.violations()) {
            results.add(Map.of(
                    "ruleId", "RAG001",
                    "level", "error",
                    "message", Map.of("text", violation)));
        }
        for (QueryDiff query : report.queries()) {
            if (!query.lost().isEmpty()) {
                results.add(Map.of(
                        "ruleId", "RAG002",
                        "level", "warning",
                        "message", Map.of("text", query.queryId() + " lost retrieved chunks " + query.lost())));
            }
        }
        Map<String, Object> driver = new LinkedHashMap<>();
        driver.put("name", "RAG Regression Gate");
        driver.put("informationUri", "https://github.com/Jiangxianze/rag-regression-gate");
        driver.put("rules", List.of(
                Map.of("id", "RAG001", "shortDescription", Map.of("text", "Retrieval gate violation")),
                Map.of("id", "RAG002", "shortDescription", Map.of("text", "Top-K retrieval changed"))));
        return Map.of(
                "version", "2.1.0",
                "$schema", "https://json.schemastore.org/sarif-2.1.0.json",
                "runs", List.of(Map.of(
                        "tool", Map.of("driver", driver),
                        "results", results)));
    }
}
