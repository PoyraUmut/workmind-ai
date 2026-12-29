package com.workmind.ai.application;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class AiUsageMetricsTest {

    @Test
    void recordsRequestLatencyAndTokenCountsWithoutRecordingPromptContent() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        AiUsageMetrics metrics = new AiUsageMetrics(registry);

        metrics.record("gpt-4.1-mini", 120, 35, 155, 250_000_000L);

        assertThat(registry.get("workmind.ai.requests")
                .tag("model", "gpt-4.1-mini")
                .counter()
                .count()).isEqualTo(1);
        assertThat(registry.get("workmind.ai.tokens")
                .tag("model", "gpt-4.1-mini")
                .tag("type", "prompt")
                .counter()
                .count()).isEqualTo(120);
        assertThat(registry.get("workmind.ai.tokens")
                .tag("model", "gpt-4.1-mini")
                .tag("type", "completion")
                .counter()
                .count()).isEqualTo(35);
        assertThat(registry.get("workmind.ai.tokens")
                .tag("model", "gpt-4.1-mini")
                .tag("type", "total")
                .counter()
                .count()).isEqualTo(155);
        assertThat(registry.get("workmind.ai.request.duration")
                .tag("model", "gpt-4.1-mini")
                .timer()
                .count()).isEqualTo(1);
        assertThat(registry.get("workmind.ai.request.duration")
                .tag("model", "gpt-4.1-mini")
                .timer()
                .totalTime(TimeUnit.MILLISECONDS)).isEqualTo(250);
    }

    @Test
    void recordsRequestsWhenProviderDoesNotReturnUsageMetadata() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        AiUsageMetrics metrics = new AiUsageMetrics(registry);

        metrics.record(null, null, null, null, 1_000_000L);

        assertThat(registry.get("workmind.ai.requests")
                .tag("model", "unknown")
                .counter()
                .count()).isEqualTo(1);
        assertThat(registry.find("workmind.ai.tokens").meters()).isEmpty();
    }
}
