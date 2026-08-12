package com.bank.report.workload;

import java.util.concurrent.ThreadLocalRandom;

public enum WorkloadProfile {
    /** 档5：100–300 ms */
    RPT_EOD("日终对账", 100, 300, 6_000),
    RPT_REGULATORY("监管报表", 100, 300, 8_000),
    RPT_OPERATION("经营报表", 100, 300, 4_000);

    private final int minDelayMs;
    private final int maxDelayMs;
    private final int cpuBurnIterations;

    WorkloadProfile(String label, int minDelayMs, int maxDelayMs, int cpuBurnIterations) {
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.cpuBurnIterations = cpuBurnIterations;
    }

    public int sampleDelayMs() {
        if (minDelayMs >= maxDelayMs) {
            return minDelayMs;
        }
        return ThreadLocalRandom.current().nextInt(minDelayMs, maxDelayMs + 1);
    }

    public int cpuBurnIterations() {
        return cpuBurnIterations;
    }
}
