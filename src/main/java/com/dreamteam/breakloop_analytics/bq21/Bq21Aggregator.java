package com.dreamteam.breakloop_analytics.bq21;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Pure BQ21 computation: no Firestore, no I/O. */
public final class Bq21Aggregator {

    private Bq21Aggregator() {
    }

    /**
     * @param knownIds achievements of the catalog; listed even with no unlocks
     */
    public static Bq21Result aggregate(List<AchievementUnlock> unlocks, List<String> knownIds) {
        Map<String, Set<String>> usersByAchievement = new HashMap<>();
        for (String id : knownIds) {
            usersByAchievement.put(id, new HashSet<>());
        }

        Set<String> allUsers = new HashSet<>();
        for (AchievementUnlock unlock : unlocks) {
            usersByAchievement
                    .computeIfAbsent(unlock.achievementId(), id -> new HashSet<>())
                    .add(unlock.uid());
            allUsers.add(unlock.uid());
        }

        int totalUsers = allUsers.size();
        List<Bq21Result.Row> rows = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : usersByAchievement.entrySet()) {
            int users = entry.getValue().size();
            Double share = totalUsers == 0 ? null : (double) users / totalUsers;
            rows.add(new Bq21Result.Row(entry.getKey(), users, share));
        }

        // Most unlocked first; then by id for a stable order
        rows.sort(Comparator
                .comparingInt(Bq21Result.Row::users).reversed()
                .thenComparing(Bq21Result.Row::achievementId));

        return new Bq21Result(totalUsers, rows);
    }
}