package com.dreamteam.breakloop_analytics.bq23;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BQ23 (Type 3): does daily screen time go down after users unlock their first achievement?
 * For each user, compares the average screen time of the complete days before the first unlock
 * with the complete days after it. Only aggregates are returned, never uids.
 */
@Service
public class Bq23Service {

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final int MIN_DAYS_PER_WINDOW = 3;

    private final Firestore firestore;

    public Bq23Service(Firestore firestore) {
        this.firestore = firestore;
    }

    public Bq23Result compute(int minUsers, int windowDays) throws Exception {
        // 1. First unlock of each user, from users/{uid}/achievements/{achievementId}
        Map<String, Long> firstUnlock = new HashMap<>();
        for (QueryDocumentSnapshot doc : firestore.collectionGroup("achievements")
                .select("unlockedAt")
                .get().get().getDocuments()) {
            DocumentReference user = doc.getReference().getParent().getParent();
            Long unlockedAt = toMillis(doc.get("unlockedAt"));
            if (user != null && unlockedAt != null) {
                firstUnlock.merge(user.getId(), unlockedAt, (a, b) -> Math.min(a, b));
            }
        }

        // 2. Average daily screen time before and after that day, from users/{uid}/usage/{date}
        LocalDate today = LocalDate.now(ZONE);
        List<Double> changes = new ArrayList<>();
        double beforeSum = 0;
        double afterSum = 0;

        for (Map.Entry<String, Long> entry : firstUnlock.entrySet()) {
            LocalDate unlockDay = Instant.ofEpochMilli(entry.getValue()).atZone(ZONE).toLocalDate();
            List<QueryDocumentSnapshot> days = firestore.collection("users").document(entry.getKey())
                    .collection("usage")
                    .get().get().getDocuments();

            Double before = averageMinutes(days, unlockDay.minusDays(windowDays), unlockDay.minusDays(1), today);
            Double after = averageMinutes(days, unlockDay.plusDays(1), unlockDay.plusDays(windowDays), today);
            if (before == null || after == null) {
                continue; // not enough complete days on one side
            }

            beforeSum += before;
            afterSum += after;
            changes.add(after - before);
        }

        int compared = changes.size();
        if (compared < minUsers) {
            // With too few users, no averages are shown
            return new Bq23Result(firstUnlock.size(), compared, minUsers, false, windowDays,
                    null, null, null, null, null, 0, 0);
        }

        double avgBefore = beforeSum / compared;
        double avgAfter = afterSum / compared;
        Collections.sort(changes);
        double median = compared % 2 == 1
                ? changes.get(compared / 2)
                : (changes.get(compared / 2 - 1) + changes.get(compared / 2)) / 2;
        int decreased = (int) changes.stream().filter(c -> c < 0).count();
        int increased = (int) changes.stream().filter(c -> c > 0).count();
        Double changePercent = avgBefore == 0 ? null : round((avgAfter - avgBefore) / avgBefore * 100);

        return new Bq23Result(firstUnlock.size(), compared, minUsers, true, windowDays,
                round(avgBefore), round(avgAfter), round(avgAfter - avgBefore),
                changePercent, round(median), decreased, increased);
    }

    /** Average minutes per day in [from, to]; null with fewer than MIN_DAYS_PER_WINDOW complete days. */
    private static Double averageMinutes(List<QueryDocumentSnapshot> days, LocalDate from, LocalDate to, LocalDate today) {
        long totalMs = 0;
        int count = 0;
        for (DocumentSnapshot day : days) {
            LocalDate date;
            try {
                date = LocalDate.parse(day.getId()); // documents are named yyyy-MM-dd
            } catch (Exception e) {
                continue;
            }
            // Today is still in progress, so it never counts as a complete day
            if (date.isBefore(from) || date.isAfter(to) || !date.isBefore(today)) {
                continue;
            }
            if (Boolean.TRUE.equals(day.getBoolean("partial"))) {
                continue;
            }
            Long ms = toMillis(day.get("screenTimeMs"));
            if (ms == null || ms <= 0) {
                continue; // a day with no data is not a day without screen time
            }
            totalMs += ms;
            count++;
        }
        return count < MIN_DAYS_PER_WINDOW ? null : totalMs / 60_000.0 / count;
    }

    private static Long toMillis(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toDate().getTime();
        }
        return null;
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}