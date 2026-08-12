package com.bank.auth.workload;

import java.util.concurrent.ThreadLocalRandom;

public enum WorkloadProfile {
    /** 档1：20–50 ms */
    AUTH_LOGIN("登录", 20, 50, 0),
    /** 档2：50–100 ms */
    AUTH_REGISTER("注册", 50, 100, 2_000),
    /** 档4：200–600 ms（开户，未单列时归入重写入） */
    AUTH_OPEN_ACCOUNT("开户", 200, 600, 8_000);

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
