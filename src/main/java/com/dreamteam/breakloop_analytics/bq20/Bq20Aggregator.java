package com.dreamteam.breakloop_analytics.bq20;

import java.util.ArrayList;
import java.util.List;

/** Pure BQ20 computation: no Firestore, no I/O. */
public final class Bq20Aggregator {

    static final List<String> SOURCES = List.of("memory", "disk", "network");
    static final int LOW_SAMPLE_THRESHOLD = 5;

    private Bq20Aggregator() {
    }

    public static Bq20Result aggregate(List<ProfileLoad> loads) {
        double networkMedian = median(times(loads, "network"));

        List<Bq20Result.Source> sources = new ArrayList<>();
        for (String source : SOURCES) {
            List<Double> times = times(loads, source);
            double median = median(times);
            double average = times.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            // The median is used so one slow network answer does not distort the comparison
            Double faster = source.equals("network") || times.isEmpty() || networkMedian == 0 || median == 0
                    ? null
                    : networkMedian / median;
            sources.add(new Bq20Result.Source(source, times.size(), median, average, faster,
                    times.size() < LOW_SAMPLE_THRESHOLD));
        }
        return new Bq20Result(sources, LOW_SAMPLE_THRESHOLD);
    }

    private static List<Double> times(List<ProfileLoad> loads, String source) {
        return loads.stream()
                .filter(load -> source.equals(load.source()) && load.loadMs() >= 0)
                .map(ProfileLoad::loadMs)
                .sorted()
                .toList();
    }

    // For an even count, the mean of the two middle values
    private static double median(List<Double> sorted) {
        int n = sorted.size();
        return n == 0 ? 0 : (sorted.get((n - 1) / 2) + sorted.get(n / 2)) / 2.0;
    }
}
