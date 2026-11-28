package com.dreamteam.breakloop_analytics.bq20;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FirestoreProfileLoadReader implements ProfileLoadReader {

    private final Firestore firestore;

    public FirestoreProfileLoadReader(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public List<ProfileLoad> readLoads() throws Exception {
        List<ProfileLoad> loads = new ArrayList<>();
        for (QueryDocumentSnapshot event : firestore.collectionGroup("profileLoadEvents")
                .select("source", "loadMs")
                .get().get().getDocuments()) {
            // loadMs is a whole number in older events and can have decimals in newer ones
            if (event.get("source") instanceof String source
                    && event.get("loadMs") instanceof Number loadMs) {
                loads.add(new ProfileLoad(source, loadMs.doubleValue()));
            }
        }
        return loads;
    }
}
