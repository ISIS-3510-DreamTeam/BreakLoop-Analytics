package com.dreamteam.breakloop_analytics.bq20;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Bq20AggregatorTest {

    private static ProfileLoad load(String source, double ms) {
        return new ProfileLoad(source, ms);
    }

    private static Bq20Result.Source source(Bq20Result r, String name) {
        return r.sources().stream().filter(s -> s.source().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void comparesTheMedianOfEachSourceWithTheNetwork() {
        Bq20Result r = Bq20Aggregator.aggregate(List.of(
                load("disk", 40), load("disk", 50), load("disk", 60),
                load("network", 400), load("network", 500), load("network", 3000)));

        Bq20Result.Source disk = source(r, "disk");
        assertEquals(3, disk.loads());
        assertEquals(50, disk.medianMs());
        assertEquals(10, disk.timesFasterThanNetwork());
        // One slow network answer moves the average but not the median
        assertEquals(500, source(r, "network").medianMs());
        assertEquals(1300, source(r, "network").averageMs());
        assertNull(source(r, "network").timesFasterThanNetwork());
    }

    @Test
    void medianOfAnEvenCountIsTheMeanOfTheTwoMiddleValues() {
        Bq20Result r = Bq20Aggregator.aggregate(List.of(load("disk", 10), load("disk", 30)));

        assertEquals(20, source(r, "disk").medianMs());
    }

    @Test
    void wholeMillisecondZeroLeavesTheRatioEmpty() {
        // Older events truncated memory loads to 0 ms, which has no finite ratio
        Bq20Result r = Bq20Aggregator.aggregate(List.of(load("memory", 0), load("network", 300)));

        assertEquals(0, source(r, "memory").medianMs());
        assertNull(source(r, "memory").timesFasterThanNetwork());
    }

    @Test
    void decimalMemoryTimesGiveARatio() {
        Bq20Result r = Bq20Aggregator.aggregate(List.of(load("memory", 0.05), load("network", 300)));

        assertEquals(6000, source(r, "memory").timesFasterThanNetwork(), 0.001);
    }

    @Test
    void alwaysReturnsTheThreeSourcesInOrderAndFlagsSmallSamples() {
        Bq20Result r = Bq20Aggregator.aggregate(List.of(load("unknown", 5), load("disk", -1)));

        assertEquals(List.of("memory", "disk", "network"),
                r.sources().stream().map(Bq20Result.Source::source).toList());
        r.sources().forEach(s -> {
            assertEquals(0, s.loads());
            assertTrue(s.lowSample());
            assertNull(s.timesFasterThanNetwork());
        });
    }
}
