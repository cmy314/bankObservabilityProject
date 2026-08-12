package com.bank.loan.workload;

import java.util.concurrent.ThreadLocalRandom;

public enum WorkloadProfile {
    /** 档3：100–300 ms */
    LOAN_CREDIT("授信查询", 100, 300, 2_000),
    /** 档4：200–600 ms */
    LOAN_BORROW("借款审批", 200, 600, 10_000),
    /** 档2：50–100 ms */
    LOAN_REPAY_PLAN("还款计划", 50, 100, 2_000);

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
