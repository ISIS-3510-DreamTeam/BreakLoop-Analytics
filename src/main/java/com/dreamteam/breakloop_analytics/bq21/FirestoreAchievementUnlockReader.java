package com.dreamteam.breakloop_analytics.bq21;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Component
public class FirestoreAchievementUnlockReader implements AchievementUnlockReader {

    private static final Logger log = LoggerFactory.getLogger(FirestoreAchievementUnlockReader.class);

    private final Firestore firestore;

    public FirestoreAchievementUnlockReader(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public List<AchievementUnlock> readUnlocks() throws Exception {
        log.info("BQ21 reading collectionGroup 'achievements' from project '{}'",
                firestore.getOptions().getProjectId());

        List<QueryDocumentSnapshot> documents = firestore.collectionGroup("achievements")
                .select("unlockedAt")
                .get().get().getDocuments();

        List<AchievementUnlock> unlocks = new ArrayList<>();
        Map<String, Integer> documentsPerAchievement = new TreeMap<>();

        for (QueryDocumentSnapshot doc : documents) {
            String achievementId = doc.getId();
            documentsPerAchievement.merge(achievementId, 1, Integer::sum);

            // Path: users/{uid}/achievements/{achievementId}. The uid is never logged.
            DocumentReference user = doc.getReference().getParent().getParent();
            if (user == null) {
                log.warn("BQ21 skipped '{}': not under users/{uid}/achievements", achievementId);
                continue;
            }

            Object raw = doc.get("unlockedAt");
            Long unlockedAt = toEpochMillis(raw);
            if (unlockedAt == null) {
                log.warn("BQ21 skipped '{}': unlockedAt is {}", achievementId, describe(raw));
                continue;
            }

            unlocks.add(new AchievementUnlock(user.getId(), achievementId, unlockedAt));
        }

        log.info("BQ21 documents per achievement id: {}", documentsPerAchievement);
        log.info("BQ21 usable unlocks: {} of {} document(s)", unlocks.size(), documents.size());
        return unlocks;
    }

    /** Accepts epoch milliseconds (number), a Firestore Timestamp, or a numeric text. */
    private static Long toEpochMillis(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toDate().getTime();
        }
        if (value instanceof String text) {
            try {
                return Long.parseLong(text.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private static String describe(Object value) {
        if (value == null) {
            return "missing";
        }
        return value.getClass().getSimpleName() + " (" + value + ")";
    }
}