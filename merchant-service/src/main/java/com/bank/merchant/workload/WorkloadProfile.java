package com.bank.merchant.workload;

import java.util.concurrent.ThreadLocalRandom;

public enum WorkloadProfile {
    /** 档1：20–50 ms */
    MCH_LIST("商户列表", 20, 50, 0),
    /** 档2：50–100 ms */
    MCH_RATE("费率维护", 50, 100, 0),
    /** 档4：200–600 ms */
    MCH_ONBOARD("商户入驻", 200, 600, 6_000),
    MCH_SETTLEMENT("清算试算", 200, 600, 8_000),
    /** 档5：100–300 ms */
    MCH_SETTLE_AGG("清算汇总", 100, 300, 6_000),
    /** 档3：100–300 ms（支付回执） */
    MCH_RECORD_PAY("支付回执", 100, 300, 2_000);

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
