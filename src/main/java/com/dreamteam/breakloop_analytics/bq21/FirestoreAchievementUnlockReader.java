package com.dreamteam.breakloop_analytics.bq21;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FirestoreAchievementUnlockReader implements AchievementUnlockReader {

    private final Firestore firestore;

    public FirestoreAchievementUnlockReader(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public List<AchievementUnlock> readUnlocks() throws Exception {
        List<AchievementUnlock> unlocks = new ArrayList<>();

        // Only unlockedAt is read. The path gives the uid and the achievement id.
        for (QueryDocumentSnapshot unlock : firestore.collectionGroup("achievements")
                .select("unlockedAt")
                .get().get().getDocuments()) {
            // Path: users/{uid}/achievements/{achievementId}
            DocumentReference user = unlock.getReference().getParent().getParent();
            if (user == null || !(unlock.get("unlockedAt") instanceof Number unlockedAt)) {
                continue;
            }
            unlocks.add(new AchievementUnlock(user.getId(), unlock.getId(), unlockedAt.longValue()));
        }
        return unlocks;
    }
}