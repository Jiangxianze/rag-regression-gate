package io.github.jiangxianze.ragregressiongate;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegressionEvaluatorTest {
    private GoldenSuite suite;
    private RetrievalRun baseline;
    private RetrievalRun candidate;
    private RegressionEvaluator evaluator;

    @BeforeEach
    void setUp() throws Exception {
        suite = RagGateFiles.readSuite(RagGateFilesTest.fixture("suite.yml"));
        baseline = RagGateFiles.readRun(RagGateFilesTest.fixture("baseline.json"));
        candidate = RagGateFiles.readRun(RagGateFilesTest.fixture("candidate.json"));
        evaluator = new RegressionEvaluator();
    }

    @Test
    void calculatesChunkMetrics() {
        MetricSet metrics = evaluator.metrics(suite.queries().getFirst(), baseline.result("refund-window"));

        assertThat(metrics.recallAtK()).isEqualTo(1.0);
        assertThat(metrics.precisionAtK()).isCloseTo(2.0 / 3.0, within());
        assertThat(metrics.mrr()).isEqualTo(1.0);
        assertThat(metrics.ndcg()).isEqualTo(1.0);
        assertThat(metrics.hitRate()).isEqualTo(1.0);
    }

    @Test
    void calculatesDocumentLevelMetricsWhenChunksAreNotSpecified() {
        MetricSet metrics = evaluator.metrics(suite.queries().get(1), baseline.result("invoice-download"));

        assertThat(metrics.recallAtK()).isEqualTo(1.0);
        assertThat(metrics.precisionAtK()).isEqualTo(0.5);
    }

    @Test
    void passesIdenticalRuns() {
        RegressionReport report = evaluator.evaluate(suite, baseline, baseline);

        assertThat(report.passed()).isTrue();
        assertThat(report.violations()).isEmpty();
        assertThat(report.candidate()).isEqualTo(report.baseline());
    }

    @Test
    void failsRetrievalAndLatencyRegressions() {
        RegressionReport report = evaluator.evaluate(suite, baseline, candidate);

        assertThat(report.passed()).isFalse();
        assertThat(report.violations())
                .anyMatch(value -> value.contains("recall@k"))
                .anyMatch(value -> value.contains("MRR"))
                .anyMatch(value -> value.contains("nDCG"))
                .anyMatch(value -> value.contains("latency"));
    }

    @Test
    void reportsLostGainedAndRankShiftedChunks() {
        QueryDiff diff = evaluator.evaluate(suite, baseline, candidate).queries().getFirst();

        assertThat(diff.lost()).containsExactly("policy-2026#exceptions");
        assertThat(diff.gained()).containsExactly("shipping#returns");
        assertThat(diff.rankShifts()).containsEntry("policy-2026#window", 1);
    }

    @Test
    void reportsMissingCandidateQuery() {
        RetrievalRun incomplete = new RetrievalRun("incomplete", Map.of(
                "refund-window", candidate.result("refund-window")));

        RegressionReport report = evaluator.evaluate(suite, baseline, incomplete);

        assertThat(report.violations()).contains("candidate is missing query result: invoice-download");
    }

    @Test
    void doesNotCountDuplicateExpectedChunkTwice() {
        GoldenQuery query = suite.queries().getFirst();
        QueryResult duplicates = new QueryResult(query.id(), 1, List.of(
                new RetrievedItem("policy-2026#window", "policy-2026", 1),
                new RetrievedItem("policy-2026#window", "policy-2026", 0.9)));

        MetricSet metrics = evaluator.metrics(query, duplicates);

        assertThat(metrics.recallAtK()).isEqualTo(0.5);
        assertThat(metrics.precisionAtK()).isCloseTo(2.0 / 3.0, within());
    }

    private static org.assertj.core.data.Offset<Double> within() {
        return org.assertj.core.data.Offset.offset(0.000001);
    }
}
