package com.dreamteam.breakloop_analytics.bq21;

import java.util.List;

/** Response of GET /api/analytics/bq21. Aggregates only, never uids. */
public record Bq21Result(
        int totalUsers,           // users with at least one unlock
        List<Row> achievements) { // most unlocked first

    public record Row(
            String achievementId,
            int users,              // distinct users who unlocked it
            Double shareOfUsers) {  // users / totalUsers; null when there are no users
    }
}