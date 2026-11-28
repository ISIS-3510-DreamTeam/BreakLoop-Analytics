package com.dreamteam.breakloop_analytics.bq19;

import java.util.List;

/**
 * One user of the BQ19 population (at least one friend). The uid is deliberately
 * absent: the calculation never needs it.
 */
public record UserVisits(
        List<Long> viewedAt,  // users/{uid}/profileViews/{id}.viewedAt, epoch millis
        long streak) {        // users/{uid}/progress/current.streak, 0 when missing
}
