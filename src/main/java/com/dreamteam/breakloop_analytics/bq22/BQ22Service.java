
package com.dreamteam.breakloop_analytics.bq22;

import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;

@Service
public class BQ22Service {

    private final BQ22Aggregator aggregator;

    public BQ22Service(BQ22Aggregator aggregator) {
        this.aggregator = aggregator;
    }

    public BQ22Result getAnalysis() {
        try {
            return aggregator.aggregateData();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "BQ22 analysis was interrupted", e
            );

        } catch (ExecutionException e) {
            throw new RuntimeException(
                    "Error calculating BQ22 analytics from Firestore", e
            );
        }
    }
}
