package com.bank.account.workload;

import java.util.concurrent.ThreadLocalRandom;

public enum WorkloadProfile {
    /** 档1：20–50 ms */
    ACCT_INQUIRY("余额查询", 20, 50, 0),
    /** 档2：50–100 ms */
    ACCT_HISTORY("流水查询", 50, 100, 0),
    ACCT_PROFILE("资料读取", 50, 100, 0),
    ACCT_UPDATE("资料更新", 50, 100, 2_000);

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

    public static WorkloadProfile parseOptional(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String key = raw.trim().toUpperCase();
        return switch (key) {
            case "INQUIRY", "ACCT_INQUIRY" -> ACCT_INQUIRY;
            case "HISTORY", "ACCT_HISTORY" -> ACCT_HISTORY;
            case "PROFILE", "ACCT_PROFILE" -> ACCT_PROFILE;
            case "UPDATE", "ACCT_UPDATE" -> ACCT_UPDATE;
            default -> WorkloadProfile.valueOf(key);
        };
    }
}
