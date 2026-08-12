package com.bank.transaction.workload;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WorkloadInjector {

    @Value("${bank.workload.enabled:true}")
    private boolean enabled;

    /** 显式 workloadProfile 优先；否则用接口默认档位。 */
    public void apply(String override, WorkloadProfile endpointDefault) {
        if (!enabled) {
            return;
        }
        WorkloadProfile profile = WorkloadProfile.parseOptional(override);
        if (profile == null) {
            profile = endpointDefault;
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
