package com.dreamteam.breakloop_analytics.bq19;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Bq19AggregatorTest {

    private static final Instant NOW = Instant.parse("2026-11-27T12:00:00Z");

    private static long daysAgo(int days) {
        return NOW.minus(Duration.ofDays(days)).toEpochMilli();
    }

    private static UserVisits user(int recentVisits, long streak) {
        return new UserVisits(Collections.nCopies(recentVisits, daysAgo(1)), streak);
    }

    @Test
    void threeVisitsIsFrequentAndTwoIsNot() {
        Bq19Result r = Bq19Aggregator.aggregate(List.of(user(3, 10), user(2, 4), user(0, 0)), NOW);

        assertEquals(1, r.frequentVisitors().users());
        assertEquals(10, r.frequentVisitors().averageStreak());
        assertEquals(2, r.others().users());
        assertEquals(2, r.others().averageStreak());
    }

    @Test
    void onlyVisitsOfTheLastSevenDaysCount() {
        long boundary = daysAgo(7);
        Bq19Result r = Bq19Aggregator.aggregate(List.of(
                new UserVisits(List.of(boundary, boundary, boundary), 8),
                new UserVisits(List.of(daysAgo(1), daysAgo(1), boundary - 1), 2)), NOW);

        assertEquals(1, r.frequentVisitors().users());
        assertEquals(8, r.frequentVisitors().averageStreak());
        assertEquals(1, r.others().users());
    }

    @Test
    void medianOfOddAndEvenGroups() {
        Bq19Result r = Bq19Aggregator.aggregate(List.of(
                user(3, 9), user(3, 1), user(3, 2),
                user(0, 10), user(0, 1), user(0, 4), user(0, 3)), NOW);

        assertEquals(2.0, r.frequentVisitors().medianStreak());
        assertEquals(4.0, r.frequentVisitors().averageStreak());
        assertEquals(3.5, r.others().medianStreak());
        assertEquals(4.5, r.others().averageStreak());
    }

    @Test
    void groupsUnderFiveUsersAreReturnedAndFlagged() {
        Bq19Result r = Bq19Aggregator.aggregate(List.of(
                user(3, 6), user(3, 6), user(3, 6), user(3, 6),
                user(0, 1), user(0, 1), user(0, 1), user(0, 1), user(0, 1)), NOW);

        assertTrue(r.frequentVisitors().lowSample());
        assertEquals(6, r.frequentVisitors().averageStreak());
        assertFalse(r.others().lowSample());
    }

    @Test
    void pointsCountUsersWithTheSameVisitsAndStreak() {
        Bq19Result r = Bq19Aggregator.aggregate(List.of(
                user(4, 9), user(0, 2), user(0, 2), user(0, 5)), NOW);

        assertEquals(List.of(
                new Bq19Result.Point(0, 2, 2),
                new Bq19Result.Point(0, 5, 1),
                new Bq19Result.Point(4, 9, 1)), r.points());
    }

    @Test
    void emptyPopulationGivesZeros() {
        Bq19Result r = Bq19Aggregator.aggregate(List.of(), NOW);

        assertEquals(new Bq19Result.Group(0, 0, 0, true), r.frequentVisitors());
        assertEquals(new Bq19Result.Group(0, 0, 0, true), r.others());
    }
}
