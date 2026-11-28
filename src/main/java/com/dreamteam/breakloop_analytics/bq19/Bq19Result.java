package com.dreamteam.breakloop_analytics.bq19;

import java.util.List;

/** Response of GET /api/analytics/bq19. Aggregates only, never uids. */
public record Bq19Result(
        Group frequentVisitors,  // group A: >= minVisits in the window
        Group others,            // group B: the rest of the population
        int minVisits,
        int windowDays,
        int lowSampleThreshold,
        List<Point> points) {    // visits vs streak, for the scatter plot

    public record Group(int users, double averageStreak, double medianStreak, boolean lowSample) {
    }

    /** {@code users} share the same visits in the window and the same streak. */
    public record Point(long visits, long streak, int users) {
    }
}
