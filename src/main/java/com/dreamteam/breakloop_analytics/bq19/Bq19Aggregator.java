package com.dreamteam.breakloop_analytics.bq19;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Pure BQ19 computation: no Firestore, no I/O. */
public final class Bq19Aggregator {

    static final int MIN_VISITS = 3;
    static final int WINDOW_DAYS = 7;
    static final int LOW_SAMPLE_THRESHOLD = 5;

    private Bq19Aggregator() {
    }

    public static Bq19Result aggregate(List<UserVisits> users, Instant now) {
        // Rolling window of the last 7 x 24 hours, not calendar weeks
        long since = now.minus(Duration.ofDays(WINDOW_DAYS)).toEpochMilli();

        List<Long> frequent = new ArrayList<>();
        List<Long> others = new ArrayList<>();
        // visits -> streak -> number of users
        Map<Long, Map<Long, Integer>> pairs = new TreeMap<>();
        for (UserVisits user : users) {
            long recent = user.viewedAt().stream().filter(t -> t >= since).count();
            (recent >= MIN_VISITS ? frequent : others).add(user.streak());
            pairs.computeIfAbsent(recent, k -> new TreeMap<>()).merge(user.streak(), 1, Integer::sum);
        }

        List<Bq19Result.Point> points = new ArrayList<>();
        pairs.forEach((visits, byStreak) -> byStreak.forEach(
                (streak, count) -> points.add(new Bq19Result.Point(visits, streak, count))));

        return new Bq19Result(group(frequent), group(others), MIN_VISITS, WINDOW_DAYS, LOW_SAMPLE_THRESHOLD, points);
    }

    private static Bq19Result.Group group(List<Long> streaks) {
        List<Long> sorted = streaks.stream().sorted().toList();
        int n = sorted.size();
        double average = sorted.stream().mapToLong(Long::longValue).average().orElse(0);
        // For an even count, the mean of the two middle values
        double median = n == 0 ? 0 : (sorted.get((n - 1) / 2) + sorted.get(n / 2)) / 2.0;
        return new Bq19Result.Group(n, average, median, n < LOW_SAMPLE_THRESHOLD);
    }
}
