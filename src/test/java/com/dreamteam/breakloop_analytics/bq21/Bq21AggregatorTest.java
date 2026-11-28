package com.dreamteam.breakloop_analytics.bq21;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class Bq21AggregatorTest {

    private static AchievementUnlock unlock(String uid, String achievementId) {
        return new AchievementUnlock(uid, achievementId, 1_700_000_000_000L);
    }

    @Test
    void countsDistinctUsersAndShares() {
        List<AchievementUnlock> unlocks = List.of(
                unlock("a", "streak_7"), unlock("b", "streak_7"), unlock("c", "streak_7"),
                unlock("d", "streak_7"), unlock("e", "streak_7"),
                unlock("a", "focus_constant"), unlock("b", "focus_constant"));

        Bq21Result result = Bq21Aggregator.aggregate(unlocks, List.of("streak_7", "focus_constant"), 2);

        assertEquals(5, result.totalUsers());
        assertEquals("streak_7", result.achievements().get(0).achievementId());
        assertEquals(5, result.achievements().get(0).users());
        assertEquals(1.0, result.achievements().get(0).shareOfUsers());
        assertEquals(2, result.achievements().get(1).users());
        assertEquals(0.4, result.achievements().get(1).shareOfUsers(), 1e-9);
        assertEquals(0, result.suppressed());
    }

    @Test
    void hidesCountsBelowThreshold() {
        List<AchievementUnlock> unlocks = List.of(
                unlock("a", "streak_7"), unlock("b", "streak_7"), unlock("c", "streak_7"),
                unlock("a", "focus_constant"));

        Bq21Result result = Bq21Aggregator.aggregate(unlocks, List.of("streak_7", "focus_constant"), 3);

        Bq21Result.Row focus = result.achievements().get(1);
        assertEquals("focus_constant", focus.achievementId());
        assertNull(focus.users());
        assertNull(focus.shareOfUsers());
        assertEquals(1, result.suppressed());
    }

    @Test
    void knownAchievementWithoutUnlocksIsListedAndHidden() {
        Bq21Result result = Bq21Aggregator.aggregate(
                List.of(unlock("a", "streak_7")), List.of("streak_7", "streak_30"), 1);

        assertEquals(2, result.achievements().size());
        assertEquals("streak_7", result.achievements().get(0).achievementId());
        assertEquals("streak_30", result.achievements().get(1).achievementId());
        assertNull(result.achievements().get(1).users());
    }

    @Test
    void emptyDataHasNoShares() {
        Bq21Result result = Bq21Aggregator.aggregate(List.of(), List.of("streak_7"), 1);

        assertEquals(0, result.totalUsers());
        assertNull(result.achievements().get(0).shareOfUsers());
    }
}