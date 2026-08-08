package io.github.jiangxianze.ragregressiongate;

public record GateThresholds(
        double minRecallAtK,
        double maxMrrDrop,
        double maxNdcgDrop,
        double maxP95LatencyIncrease) {

    public GateThresholds {
        minRecallAtK = minRecallAtK <= 0 ? 1.0 : minRecallAtK;
        maxMrrDrop = maxMrrDrop <= 0 ? 0.05 : maxMrrDrop;
        maxNdcgDrop = maxNdcgDrop <= 0 ? 0.05 : maxNdcgDrop;
        maxP95LatencyIncrease = maxP95LatencyIncrease <= 0 ? 0.20 : maxP95LatencyIncrease;
    }
}
