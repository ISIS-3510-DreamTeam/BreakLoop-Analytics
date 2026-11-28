package com.dreamteam.breakloop_analytics.bq19;

import java.util.List;

/** Source of the BQ19 population; lets the calculation be tested without Firestore. */
public interface ProfileViewReader {

    List<UserVisits> readUsersWithFriends() throws Exception;
}
