package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.DailyEvents;
import com.singulariti.os.ephemeris.domain.DailyEvents.Event;
import com.singulariti.os.ephemeris.domain.DailyEvents.Kind;
import com.singulariti.os.ephemeris.domain.DailyEvents.Period;
import com.singulariti.os.ephemeris.domain.DailyEvents.Threshold;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;

final class CrossingSearch {
    private static final Duration STEP = Duration.ofMinutes(30);
    private static final long PRECISION_NANOS = 100_000;

    private CrossingSearch() {
    }

    static DailyEvents day(LocalDate date, ZoneId zone, Map<Threshold, ToDoubleFunction<Instant>> functions) {
        return day(date, zone, functions, null);
    }

    static DailyEvents day(LocalDate date, ZoneId zone, Map<Threshold, ToDoubleFunction<Instant>> functions,
                           ToDoubleFunction<Instant> meridian) {
        List<Period> periods = new ArrayList<>();
        for (CivilDay.Interval interval : CivilDay.periods(date, zone)) {
            Map<Threshold, Boolean> initial = new EnumMap<>(Threshold.class);
            List<Event> events = new ArrayList<>();
            functions.forEach((threshold, f) -> initial.put(threshold, crossings(interval, f, (t, upward) ->
                    events.add(new Event(t, threshold, upward ? Kind.UPWARD : Kind.DOWNWARD)))));
            if (meridian != null) {
                crossings(interval, meridian, (t, upward) -> {
                    if (upward) events.add(Event.upperTransit(t));
                });
            }
            periods.add(new Period(interval.start, interval.end, initial, events));
        }
        return new DailyEvents(date, zone, periods);
    }

    private static boolean crossings(CivilDay.Interval interval, ToDoubleFunction<Instant> f,
                                     BiConsumer<Instant, Boolean> found) {
        TreeMap<Instant, Double> samples = samples(interval, f);
        boolean initial = false;
        Instant left = null;
        boolean above = false;
        Instant zero = null;
        for (Map.Entry<Instant, Double> sample : samples.entrySet()) {
            Instant right = sample.getKey();
            double value = sample.getValue();
            if (value == 0) {
                if (zero == null) zero = right;
                continue;
            }
            boolean next = value > 0;
            if (!right.isAfter(interval.start)) initial = next;
            if (left != null && next != above) {
                Instant root = zero != null ? zero : refine(f, left, right, above);
                if (!root.isBefore(interval.start) && root.isBefore(interval.end)) {
                    found.accept(root, next);
                }
            }
            left = right;
            above = next;
            zero = null;
        }
        return initial;
    }

    private static TreeMap<Instant, Double> samples(CivilDay.Interval interval, ToDoubleFunction<Instant> f) {
        TreeMap<Instant, Double> points = new TreeMap<>();
        // Bracket the preceding turn even when start and the prior sample are both zero.
        Instant t = interval.start.minus(STEP);
        double left = f.applyAsDouble(t.minus(STEP));
        double middle = f.applyAsDouble(t);
        points.put(t.minus(STEP), left);
        points.put(t, middle);
        while (t.isBefore(interval.end.plus(STEP))) {
            Instant next = t.plus(STEP);
            double right = f.applyAsDouble(next);
            points.put(next, right);
            if ((middle > left && middle >= right) || (middle < left && middle <= right)) {
                Instant turn = extremum(f, t.minus(STEP), next, middle > left);
                points.put(turn, f.applyAsDouble(turn));
            }
            left = middle;
            middle = right;
            t = next;
        }
        points.computeIfAbsent(interval.end, f::applyAsDouble);
        return points;
    }

    private static Instant extremum(ToDoubleFunction<Instant> f, Instant low, Instant high, boolean maximum) {
        long span;
        while ((span = Duration.between(low, high).toNanos()) > PRECISION_NANOS) {
            Instant a = low.plusNanos(span / 3);
            Instant b = high.minusNanos(span / 3);
            if ((f.applyAsDouble(a) < f.applyAsDouble(b)) == maximum) low = a;
            else high = b;
        }
        return low.plusNanos(span / 2);
    }

    private static Instant refine(ToDoubleFunction<Instant> f, Instant low, Instant high, boolean above) {
        long span;
        while ((span = Duration.between(low, high).toNanos()) > PRECISION_NANOS) {
            Instant mid = low.plusNanos(span / 2);
            double value = f.applyAsDouble(mid);
            if (value == 0) return mid;
            if ((value > 0) == above) low = mid;
            else high = mid;
        }
        return low.plusNanos(span / 2);
    }
}
