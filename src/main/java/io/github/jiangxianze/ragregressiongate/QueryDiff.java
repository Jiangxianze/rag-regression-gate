package io.github.jiangxianze.ragregressiongate;

import java.util.List;
import java.util.Map;

public record QueryDiff(
        String queryId,
        List<String> lost,
        List<String> gained,
        Map<String, Integer> rankShifts,
        MetricSet baseline,
        MetricSet candidate) {
}
