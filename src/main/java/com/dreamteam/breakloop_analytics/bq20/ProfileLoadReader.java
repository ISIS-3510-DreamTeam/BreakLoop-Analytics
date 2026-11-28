package com.dreamteam.breakloop_analytics.bq20;

import java.util.List;

/** Source of the BQ20 loads; lets the calculation be tested without Firestore. */
public interface ProfileLoadReader {

    List<ProfileLoad> readLoads() throws Exception;
}
