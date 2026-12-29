package com.workmind.ai.application;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class AiUsageMetrics {

    private final MeterRegistry meterRegistry;

    public AiUsageMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void record(String model, Integer promptTokens, Integer completionTokens,
                       Integer totalTokens, long durationNanos) {
        String modelTag = model == null || model.isBlank() ? "unknown" : model;
        Counter.builder("workmind.ai.requests")
                .tag("model", modelTag)
                .register(meterRegistry)
                .increment();
        Timer.builder("workmind.ai.request.duration")
                .tag("model", modelTag)
                .register(meterRegistry)
                .record(Math.max(0, durationNanos), TimeUnit.NANOSECONDS);
        recordTokens(modelTag, "prompt", promptTokens);
        recordTokens(modelTag, "completion", completionTokens);
        recordTokens(modelTag, "total", totalTokens);
    }

    private void recordTokens(String model, String type, Integer tokens) {
        if (tokens == null || tokens <= 0) {
            return;
        }
        Counter.builder("workmind.ai.tokens")
                .tags("model", model, "type", type)
                .register(meterRegistry)
                .increment(tokens);
    }
}
