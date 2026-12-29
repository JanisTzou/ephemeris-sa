package com.singulariti.os.ephemeris;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneOffsetTransition;
import java.time.zone.ZoneRules;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class CivilDay {
    private CivilDay() {
    }

    static final class Interval {
        final Instant start;
        final Instant end;

        private Interval(Instant start, Instant end) {
            this.start = start;
            this.end = end;
        }
    }

    static List<Interval> periods(LocalDate date, ZoneId zone) {
        ZoneRules rules = zone.getRules();
        Instant midnight = date.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant nextMidnight = midnight.plusSeconds(86400);
        Instant cursor = midnight.minusSeconds(ZoneOffset.MAX.getTotalSeconds());
        Instant limit = nextMidnight.minusSeconds(ZoneOffset.MIN.getTotalSeconds());
        List<Interval> intervals = new ArrayList<>();
        // Intersect local midnights with each constant-offset span, including reentries.
        while (cursor.isBefore(limit)) {
            ZoneOffsetTransition change = rules.nextTransition(cursor);
            Instant until = change == null || change.getInstant().isAfter(limit) ? limit : change.getInstant();
            int offset = rules.getOffset(cursor).getTotalSeconds();
            Instant start = midnight.minusSeconds(offset);
            Instant end = nextMidnight.minusSeconds(offset);
            if (start.isBefore(cursor)) start = cursor;
            if (end.isAfter(until)) end = until;
            if (start.isBefore(end)) {
                int last = intervals.size() - 1;
                if (last >= 0 && intervals.get(last).end.equals(start)) {
                    start = intervals.remove(last).start;
                }
                intervals.add(new Interval(start, end));
            }
            cursor = until;
        }
        return Collections.unmodifiableList(intervals);
    }
}
