package com.bank.merchant.workload;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WorkloadInjector {

    @Value("${bank.workload.enabled:true}")
    private boolean enabled;

    public void apply(WorkloadProfile profile) {
        if (!enabled) {
            return;
        }
        int delayMs = profile.sampleDelayMs();
        if (delayMs > 0) {
            sleep(delayMs);
        }
        cpuBurn(profile.cpuBurnIterations());
    }

    private static void sleep(int delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("工作负载延迟被中断", ex);
        }
    }

    private static void cpuBurn(int iterations) {
        if (iterations <= 0) {
            return;
        }
        long acc = 0L;
        for (int i = 0; i < iterations; i++) {
            acc += (long) i * i;
        }
        if (acc == Long.MIN_VALUE) {
            throw new IllegalStateException("unreachable");
        }
    }
}
