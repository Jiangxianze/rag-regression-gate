package io.github.jiangxianze.ragregressiongate;

import java.util.List;

public record RegressionReport(
        String suite,
        String baselineRun,
        String candidateRun,
        boolean passed,
        MetricSet baseline,
        MetricSet candidate,
        List<String> violations,
        List<QueryDiff> queries) {
}
