package com.dreamteam.breakloop_analytics.bq21;

/** One unlock read from users/{uid}/achievements/{achievementId}. The uid is only used to count users. */
public record AchievementUnlock(String uid, String achievementId, long unlockedAt) {
}