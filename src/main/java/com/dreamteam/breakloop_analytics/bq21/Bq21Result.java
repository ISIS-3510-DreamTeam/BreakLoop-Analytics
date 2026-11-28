package com.dreamteam.breakloop_analytics.bq21;

import java.util.List;

/** Response of GET /api/analytics/bq21. Aggregates only, never uids. */
public record Bq21Result(
        int totalUsers,           // users with at least one unlock
        int minUsers,             // threshold below which counts are hidden
        int suppressed,           // achievements hidden by the threshold
        List<Row> achievements) { // most unlocked first, hidden ones last

    public record Row(
            String achievementId,
            Integer users,          // null when hidden
            Double shareOfUsers) {  // users / totalUsers; null when hidden
    }
}