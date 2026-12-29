package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.DailyEvents.Period;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.function.DoubleUnaryOperator;
import org.junit.Test;

import static com.singulariti.os.ephemeris.domain.DailyEvents.Kind.*;
import static com.singulariti.os.ephemeris.domain.DailyEvents.Threshold.HORIZON;
import static org.junit.Assert.*;

public class CrossingSearchTest {
    private Period search(DoubleUnaryOperator value) {
        return CrossingSearch.day(LocalDate.ofEpochDay(0), ZoneOffset.UTC,
                Collections.singletonMap(HORIZON, t ->
                        value.applyAsDouble(Duration.between(Instant.EPOCH, t).toNanos() / 1e9)))
                .getPeriods().get(0);
    }

    @Test
    public void detectsClosePairsEvenAtEdges() {
        for (int center : new int[]{3, 777, 1800, 86397}) {
            Period p = search(x -> (x - center) * (x - center) - 1);
            assertEquals("Both sides of minimum at " + center, 2, p.getEvents().size());
            assertEquals("Descending before minimum", DOWNWARD, p.getEvents().get(0).getKind());
            assertEquals("Ascending after minimum", UPWARD, p.getEvents().get(1).getKind());
            for (int i = 0; i < 2; i++) {
                Instant root = Instant.ofEpochSecond(center - 1 + 2 * i);
                assertTrue("Root near " + root, Duration.between(root, p.getEvents().get(i).getInstant())
                        .abs().compareTo(Duration.ofMillis(10)) < 0);
            }
        }
    }

    @Test
    public void exactZerosRequireSideChange() {
        for (int center : new int[]{0, 777, 1800, 86400}) {
            Period touch = search(x -> -(x - center) * (x - center));
            assertTrue("Tangency at " + center, touch.getEvents().isEmpty());
            assertFalse("Always below for tangent at " + center, touch.getInitiallyAbove().get(HORIZON));
        }
    }

    @Test
    public void startCrossingAfterAnotherRootAtPreviousSample() {
        for (int sign : new int[]{1, -1}) {
            Period p = search(x -> sign * x * (x + 1800));
            assertEquals(sign < 0, p.getInitiallyAbove().get(HORIZON));
            assertEquals(1, p.getEvents().size());
            assertEquals(Instant.EPOCH, p.getEvents().get(0).getInstant());
            assertEquals(sign > 0 ? UPWARD : DOWNWARD, p.getEvents().get(0).getKind());
        }
    }

    @Test
    public void startAndSampleBoundariesOccurOnceAndEndIsExcluded() {
        Period p = search(x -> x * (x - 1800) * (x - 86400));
        assertEquals("Only start and interior crossing", 2, p.getEvents().size());
        assertFalse("Below just before start", p.getInitiallyAbove().get(HORIZON));
        assertEquals("Inclusive start", Instant.EPOCH, p.getEvents().get(0).getInstant());
        assertEquals("Start direction", UPWARD, p.getEvents().get(0).getKind());
        assertEquals("Interior crossing", Instant.ofEpochSecond(1800), p.getEvents().get(1).getInstant());
    }
}
