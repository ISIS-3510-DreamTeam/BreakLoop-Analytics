package com.dreamteam.breakloop_analytics.bq19;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class FirestoreProfileViewReader implements ProfileViewReader {

    private final Firestore firestore;

    public FirestoreProfileViewReader(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public List<UserVisits> readUsersWithFriends() throws Exception {

        // Population: owners of at least one users/{uid}/friends/{friendUid}
        Set<String> withFriends = new HashSet<>();
        for (QueryDocumentSnapshot friend : firestore.collectionGroup("friends")
                .select(new String[0]) // only the path is needed
                .get().get().getDocuments()) {
            withFriends.add(ownerId(friend));
        }

        // Filtered by date in memory, so no collection group index is needed
        Map<String, List<Long>> visits = new HashMap<>();
        for (QueryDocumentSnapshot view : firestore.collectionGroup("profileViews")
                .select("viewedAt")
                .get().get().getDocuments()) {
            if (view.get("viewedAt") instanceof Number viewedAt) {
                visits.computeIfAbsent(ownerId(view), k -> new ArrayList<>()).add(viewedAt.longValue());
            }
        }

        // users/{uid}/progress/current
        Map<String, Long> streaks = new HashMap<>();
        for (QueryDocumentSnapshot progress : firestore.collectionGroup("progress")
                .select("streak")
                .get().get().getDocuments()) {
            if ("current".equals(progress.getId()) && progress.get("streak") instanceof Number streak) {
                streaks.put(ownerId(progress), streak.longValue());
            }
        }

        withFriends.remove("");
        return withFriends.stream()
                .map(uid -> new UserVisits(
                        visits.getOrDefault(uid, List.of()),
                        streaks.getOrDefault(uid, 0L)))
                .toList();
    }

    /** uid from users/{uid}/{collection}/{id}; only used to join, never returned. */
    private static String ownerId(QueryDocumentSnapshot doc) {
        DocumentReference user = doc.getReference().getParent().getParent();
        return user == null ? "" : user.getId();
    }
}
