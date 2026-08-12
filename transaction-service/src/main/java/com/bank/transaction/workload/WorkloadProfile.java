package com.bank.transaction.workload;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 交易服务耗时档位。与 docs/接口耗时与档位设计.md 一致。
 */
public enum WorkloadProfile {
    /** 档3：100–300 ms */
    TXN_INTRA("行内转账", 100, 300, 4_000),
    TXN_PAYMENT("扫码支付", 100, 300, 6_000),
    /** 档4：200–600 ms */
    TXN_RECHARGE("外部充值", 200, 600, 10_000),
    TXN_CROSS("跨行转账", 200, 600, 12_000),
    /** 异常实验：450–1200 ms */
    TXN_DEGRADED("降级模式", 450, 1200, 20_000);

    private final String label;
    private final int minDelayMs;
    private final int maxDelayMs;
    private final int cpuBurnIterations;

    WorkloadProfile(String label, int minDelayMs, int maxDelayMs, int cpuBurnIterations) {
        this.label = label;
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
            case "INTRA_TRANSFER", "INTRA", "TXN_INTRA" -> TXN_INTRA;
            case "PAYMENT", "TXN_PAYMENT" -> TXN_PAYMENT;
            case "RECHARGE", "TXN_RECHARGE" -> TXN_RECHARGE;
            case "CROSS_TRANSFER", "CROSS", "TXN_CROSS" -> TXN_CROSS;
            case "DEGRADED", "TXN_DEGRADED" -> TXN_DEGRADED;
            default -> WorkloadProfile.valueOf(key);
        };
    }
}
