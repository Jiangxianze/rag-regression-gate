package io.github.jiangxianze.ragregressiongate;

public record MetricSet(
        double recallAtK,
        double precisionAtK,
        double mrr,
        double ndcg,
        double hitRate,
        double p95LatencyMs) {
}
