package com.bank.risk.workload;

import java.util.concurrent.ThreadLocalRandom;

public enum WorkloadProfile {
    /** 档2：50–100 ms */
    RISK_ADMIN_READ("风控读", 50, 100, 0),
    /** 档3：100–300 ms */
    RISK_ADMIN_WRITE("风控写", 100, 300, 3_000),
    /** 档4：200–600 ms */
    RISK_INTERCEPT("交易试算", 200, 600, 8_000);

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
