package com.dreamteam.breakloop_analytics.bq19;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class Bq19Service {

    private final ProfileViewReader reader;

    public Bq19Service(ProfileViewReader reader) {
        this.reader = reader;
    }

    public Bq19Result compute() throws Exception {
        return Bq19Aggregator.aggregate(reader.readUsersWithFriends(), Instant.now());
    }
}
