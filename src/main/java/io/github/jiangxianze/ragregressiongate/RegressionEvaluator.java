package io.github.jiangxianze.ragregressiongate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RegressionEvaluator {

    public RegressionReport evaluate(GoldenSuite suite, RetrievalRun baseline, RetrievalRun candidate) {
        List<QueryDiff> diffs = new ArrayList<>();
        List<MetricSet> baselineMetrics = new ArrayList<>();
        List<MetricSet> candidateMetrics = new ArrayList<>();

        for (GoldenQuery query : suite.queries()) {
            QueryResult baselineResult = baseline.result(query.id());
            QueryResult candidateResult = candidate.result(query.id());
            MetricSet before = metrics(query, baselineResult);
            MetricSet after = metrics(query, candidateResult);
            baselineMetrics.add(before);
            candidateMetrics.add(after);
            diffs.add(diff(query, baselineResult, candidateResult, before, after));
        }

        MetricSet before = aggregate(baselineMetrics, baseline, suite);
        MetricSet after = aggregate(candidateMetrics, candidate, suite);
        List<String> violations = violations(suite.thresholds(), before, after, suite, baseline, candidate);
        return new RegressionReport(
                suite.suite(), baseline.name(), candidate.name(), violations.isEmpty(),
                before, after, List.copyOf(violations), List.copyOf(diffs));
    }

    MetricSet metrics(GoldenQuery query, QueryResult result) {
        List<RetrievedItem> top = result.items().stream().limit(query.topK()).toList();
        Set<String> expected = new LinkedHashSet<>(
                query.requiredChunks().isEmpty() ? query.requiredDocuments() : query.requiredChunks());
        boolean chunkMode = !query.requiredChunks().isEmpty();

        Set<String> matchedExpected = new LinkedHashSet<>();
        int relevantResults = 0;
        double reciprocalRank = 0;
        double dcg = 0;
        for (int index = 0; index < top.size(); index++) {
            RetrievedItem item = top.get(index);
            String value = chunkMode ? item.id() : item.documentId();
            if (expected.contains(value)) {
                relevantResults++;
                matchedExpected.add(value);
                if (reciprocalRank == 0) {
                    reciprocalRank = 1.0 / (index + 1);
                }
                dcg += 1.0 / log2(index + 2);
            }
        }
        double idcg = 0;
        for (int index = 0; index < Math.min(expected.size(), query.topK()); index++) {
            idcg += 1.0 / log2(index + 2);
        }
        return new MetricSet(
                matchedExpected.size() / (double) expected.size(),
                relevantResults / (double) query.topK(),
                reciprocalRank,
                idcg == 0 ? 0 : dcg / idcg,
                relevantResults > 0 ? 1 : 0,
                result.latencyMs());
    }

    private static QueryDiff diff(
            GoldenQuery query,
            QueryResult baseline,
            QueryResult candidate,
            MetricSet before,
            MetricSet after) {
        List<String> beforeIds = baseline.items().stream().limit(query.topK()).map(RetrievedItem::id).toList();
        List<String> afterIds = candidate.items().stream().limit(query.topK()).map(RetrievedItem::id).toList();
        List<String> lost = beforeIds.stream().filter(id -> !afterIds.contains(id)).toList();
        List<String> gained = afterIds.stream().filter(id -> !beforeIds.contains(id)).toList();
        Map<String, Integer> rankShifts = new LinkedHashMap<>();
        for (String id : beforeIds) {
            int afterRank = afterIds.indexOf(id);
            if (afterRank >= 0 && afterRank != beforeIds.indexOf(id)) {
                rankShifts.put(id, (afterRank + 1) - (beforeIds.indexOf(id) + 1));
            }
        }
        return new QueryDiff(query.id(), lost, gained, rankShifts, before, after);
    }

    private static MetricSet aggregate(
            List<MetricSet> metrics,
            RetrievalRun run,
            GoldenSuite suite) {
        double size = metrics.size();
        List<Long> latencies = suite.queries().stream()
                .map(query -> run.result(query.id()).latencyMs())
                .sorted()
                .toList();
        int p95Index = Math.max(0, (int) Math.ceil(latencies.size() * 0.95) - 1);
        return new MetricSet(
                metrics.stream().mapToDouble(MetricSet::recallAtK).sum() / size,
                metrics.stream().mapToDouble(MetricSet::precisionAtK).sum() / size,
                metrics.stream().mapToDouble(MetricSet::mrr).sum() / size,
                metrics.stream().mapToDouble(MetricSet::ndcg).sum() / size,
                metrics.stream().mapToDouble(MetricSet::hitRate).sum() / size,
                latencies.get(p95Index));
    }

    private static List<String> violations(
            GateThresholds thresholds,
            MetricSet before,
            MetricSet after,
            GoldenSuite suite,
            RetrievalRun baseline,
            RetrievalRun candidate) {
        List<String> violations = new ArrayList<>();
        if (after.recallAtK() + 1e-9 < thresholds.minRecallAtK()) {
            violations.add("candidate recall@k %.4f is below minimum %.4f"
                    .formatted(after.recallAtK(), thresholds.minRecallAtK()));
        }
        if (before.mrr() - after.mrr() > thresholds.maxMrrDrop() + 1e-9) {
            violations.add("MRR dropped by %.4f; maximum allowed drop is %.4f"
                    .formatted(before.mrr() - after.mrr(), thresholds.maxMrrDrop()));
        }
        if (before.ndcg() - after.ndcg() > thresholds.maxNdcgDrop() + 1e-9) {
            violations.add("nDCG dropped by %.4f; maximum allowed drop is %.4f"
                    .formatted(before.ndcg() - after.ndcg(), thresholds.maxNdcgDrop()));
        }
        if (before.p95LatencyMs() > 0) {
            double increase = after.p95LatencyMs() / before.p95LatencyMs() - 1;
            if (increase > thresholds.maxP95LatencyIncrease() + 1e-9) {
                violations.add("p95 latency increased by %.1f%%; maximum allowed increase is %.1f%%"
                        .formatted(increase * 100, thresholds.maxP95LatencyIncrease() * 100));
            }
        }
        for (GoldenQuery query : suite.queries()) {
            if (!baseline.results().containsKey(query.id())) {
                violations.add("baseline is missing query result: " + query.id());
            }
            if (!candidate.results().containsKey(query.id())) {
                violations.add("candidate is missing query result: " + query.id());
            }
        }
        return violations;
    }

    private static double log2(double value) {
        return Math.log(value) / Math.log(2);
    }
}
