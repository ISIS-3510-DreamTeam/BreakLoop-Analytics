package com.dreamteam.breakloop_analytics.bq20;

import java.util.List;

/** Response of GET /api/analytics/bq20. Aggregates only, never uids. */
public record Bq20Result(
        List<Source> sources,     // memory, disk and network, always in that order
        int lowSampleThreshold) {

    public record Source(
            String source,
            int loads,
            double medianMs,
            double averageMs,
            Double timesFasterThanNetwork, // network median / this median; null for network or without data
            boolean lowSample) {
    }
}
