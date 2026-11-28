package com.dreamteam.breakloop_analytics.bq21;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Bq21Service {

    /** Achievement ids of the backend catalog (achievements.json). Keep in sync with it. */
    static final List<String> KNOWN_ACHIEVEMENTS = List.of(
            "first_day_in_control", "streak_7", "streak_30", "focus_constant", "week_under_80");

    private final AchievementUnlockReader reader;

    public Bq21Service(AchievementUnlockReader reader) {
        this.reader = reader;
    }

    public Bq21Result compute(int minUsers) throws Exception {
        return Bq21Aggregator.aggregate(reader.readUnlocks(), KNOWN_ACHIEVEMENTS, minUsers);
    }
}