package com.singulariti.os.ephemeris;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

import static com.singulariti.os.ephemeris.ReferenceChecks.*;
import static org.junit.Assert.*;

public class ReferenceComparisonTest {
    @Test
    public void repeatedCrossingsNeedCountDirectionAndDate() throws Exception {
        List<Event> expected = crossings("Sun-tromso-2026-07-27");
        List<Event> actual = new ArrayList<>(expected);
        actual.remove(2);
        assertMismatch("count", expected, actual);
        Event last = expected.get(2);
        actual.add(new Event("H+", last.time));
        assertMismatch("2.kind", expected, actual);
        actual.set(2, new Event(last.kind, last.time.plusDays(1)));
        assertMismatch("2.date", expected, actual);
    }

    @Test
    public void rollbackOffsetAndTimeBudgetAreIndependent() throws Exception {
        List<Event> expected = crossings("Moon-london-2024-10-27");
        Event rise = expected.get(0);
        List<Event> actual = new ArrayList<>(expected);
        actual.set(0, new Event(rise.kind, rise.time.withOffsetSameInstant(ZoneOffset.ofHours(1))));
        assertMismatch("0.offset", expected, actual);
        actual.set(0, new Event(rise.kind, rise.time.plusSeconds(61)));
        assertMismatch("0.seconds", expected, actual);
        long allowed = (long) (limit("event.limit_s") - limit("event.uncertainty_s"));
        actual.set(0, new Event(rise.kind, rise.time.minusSeconds(allowed).minusNanos(1)));
        assertMismatch("0.seconds", expected, actual);
        actual.set(0, new Event(rise.kind, rise.time.plusSeconds(allowed)));
        ReferenceChecks check = new ReferenceChecks();
        check.events("test", expected, actual);
        assertTrue("Inclusive event budget " + check.errors, check.errors.isEmpty());
    }

    @Test
    public void signedAndCircularAnglesDiffer() {
        ReferenceChecks check = new ReferenceChecks();
        check.numeric("dec", "-0.3", 0.3, limit("Star.catalog_deg"), 0);
        check.numeric("ra", "359.999", 0.001, limit("Star.angle_deg"), 360);
        assertTrue("Declination sign lost", check.errors.containsKey("dec"));
        assertFalse("Circular wrap counted as error", check.errors.containsKey("ra"));
    }

    private List<Event> crossings(String id) throws Exception {
        return eventsOf(rows("days").stream().filter(row -> row[0].equals(id)).findFirst().get()[4]);
    }

    private void assertMismatch(String field, List<Event> expected, List<Event> actual) {
        ReferenceChecks check = new ReferenceChecks();
        check.events("test", expected, actual);
        assertTrue("Missed " + field + " in " + check.errors, check.errors.containsKey("test." + field));
    }
}
