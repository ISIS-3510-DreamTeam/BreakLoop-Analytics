package com.dreamteam.breakloop_analytics.bq20;

import org.springframework.stereotype.Service;

@Service
public class Bq20Service {

    private final ProfileLoadReader reader;

    public Bq20Service(ProfileLoadReader reader) {
        this.reader = reader;
    }

    public Bq20Result compute() throws Exception {
        return Bq20Aggregator.aggregate(reader.readLoads());
    }
}
