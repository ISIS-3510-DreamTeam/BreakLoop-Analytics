
package com.dreamteam.breakloop_analytics.bq22;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import org.springframework.stereotype.Component;
import com.dreamteam.breakloop_analytics.bq22.BQ22Result;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutionException;

@Component
public class BQ22Aggregator {

    private final Firestore firestore;

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");

    public BQ22Aggregator(Firestore firestore) {
        this.firestore = firestore;
    }

    public BQ22Result aggregateData()
            throws ExecutionException, InterruptedException {

        ApiFuture<QuerySnapshot> future =
                firestore.collectionGroup("focusSessions").get();

        List<QueryDocumentSnapshot> documents =
                future.get().getDocuments();

        Map<String, List<Instant>> sessionsByUser = new HashMap<>();
        Map<String, Integer> sessionsByDay = new TreeMap<>();
        Map<String, Integer> sessionsByWeek = new TreeMap<>();

        int validSessionCount = 0;

        for (QueryDocumentSnapshot doc : documents) {

            String userId = doc.getString("userId");
            Object timestampObj = doc.get("startTime");

            if (userId == null || userId.isBlank() || timestampObj == null) {
                continue;
            }

            Instant sessionTime = getInstantFromTimestamp(timestampObj);

            if (sessionTime == null) {
                continue;
            }

            validSessionCount++;

            sessionsByUser.putIfAbsent(userId, new ArrayList<>());
            sessionsByUser.get(userId).add(sessionTime);

            LocalDate date = sessionTime.atZone(ZONE).toLocalDate();

            String day = date.toString();
            sessionsByDay.put(day, sessionsByDay.getOrDefault(day, 0) + 1);

            WeekFields weekFields = WeekFields.ISO;
            int week = date.get(weekFields.weekOfWeekBasedYear());
            int year = date.get(weekFields.weekBasedYear());

            String weekKey = String.format("%d-W%02d", year, week);

            sessionsByWeek.put(
                    weekKey,
                    sessionsByWeek.getOrDefault(weekKey, 0) + 1
            );
        }

        Map<String, BQ22Result.UserEngagement> userEngagement =
                new TreeMap<>();

        for (Map.Entry<String, List<Instant>> entry : sessionsByUser.entrySet()) {

            String userId = entry.getKey();
            List<Instant> userSessions = entry.getValue();

            Collections.sort(userSessions);

            Set<LocalDate> activeDays = new TreeSet<>();

            for (Instant session : userSessions) {
                activeDays.add(session.atZone(ZONE).toLocalDate());
            }

            double totalIntervalHours = 0.0;
            int intervalCount = 0;

            for (int i = 1; i < userSessions.size(); i++) {

                long intervalSeconds =
                        userSessions.get(i).getEpochSecond()
                        - userSessions.get(i - 1).getEpochSecond();

                totalIntervalHours += intervalSeconds / 3600.0;
                intervalCount++;
            }

            double averageIntervalHours =
                    intervalCount > 0
                    ? totalIntervalHours / intervalCount
                    : 0.0;

            String firstSession = userSessions.get(0)
                    .atZone(ZONE).toString();

            String lastSession = userSessions.get(userSessions.size() - 1)
                    .atZone(ZONE).toString();

            userEngagement.put(
                    userId,
                    new BQ22Result.UserEngagement(
                            userSessions.size(),
                            activeDays.size(),
                            averageIntervalHours,
                            firstSession,
                            lastSession
                    )
            );
        }

        return new BQ22Result(
                userEngagement.size(),
                validSessionCount,
                sessionsByDay,
                sessionsByWeek,
                userEngagement
        );
    }

    private Instant getInstantFromTimestamp(Object timestampObj) {

        if (timestampObj instanceof com.google.cloud.Timestamp) {
            return ((com.google.cloud.Timestamp) timestampObj)
                    .toDate().toInstant();
        }

        if (timestampObj instanceof Date) {
            return ((Date) timestampObj).toInstant();
        }

        return null;
    }
}
