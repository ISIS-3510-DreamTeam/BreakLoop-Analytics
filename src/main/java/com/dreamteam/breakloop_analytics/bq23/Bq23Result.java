package com.dreamteam.breakloop_analytics.bq23;

/** Response of GET /api/analytics/bq23. Aggregates only, never uids. */
public record Bq23Result(
        int usersWithUnlocks,        // users with at least one synced unlock
        int usersCompared,           // users with enough complete days before and after their first unlock
        int minUsers,
        boolean enoughUsers,         // false: averages are hidden (fewer than minUsers users)
        int windowDays,
        Double avgBeforeMinutes,     // average daily screen time before the first unlock
        Double avgAfterMinutes,      // average daily screen time after the first unlock
        Double avgChangeMinutes,     // after - before; negative means less screen time
        Double avgChangePercent,
        Double medianChangeMinutes,
        int usersDecreased,
        int usersIncreased
) {}