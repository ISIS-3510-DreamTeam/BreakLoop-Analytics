package com.dreamteam.breakloop_analytics.bq21;

import java.util.List;

/** Source of the BQ21 unlocks; lets the calculation be tested without Firestore. */
public interface AchievementUnlockReader {

    List<AchievementUnlock> readUnlocks() throws Exception;
}