package com.singulariti.os.ephemeris.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class DailyEvents {
    public enum Status { PRESENT, SKIPPED_DATE }
    public enum Threshold { HORIZON, CIVIL, NAUTICAL, ASTRONOMICAL }
    public enum Kind { UPWARD, DOWNWARD, UPPER_TRANSIT }

    private final LocalDate date;
    private final ZoneId zone;
    private final List<Period> periods;

    public DailyEvents(LocalDate date, ZoneId zone, List<Period> periods) {
        this.date = Objects.requireNonNull(date);
        this.zone = Objects.requireNonNull(zone);
        List<Period> copy = new ArrayList<>(periods);
        Instant end = null;
        for (Period p : copy) {
            if ((end != null && !p.start.isAfter(end))
                    || !date.equals(p.start.atZone(zone).toLocalDate())
                    || !date.equals(p.end.minusNanos(1).atZone(zone).toLocalDate())) {
                throw new IllegalArgumentException("Invalid period for " + date);
            }
            end = p.end;
        }
        this.periods = Collections.unmodifiableList(copy);
    }

    public LocalDate getDate() {
        return date;
    }

    public ZoneId getZone() {
        return zone;
    }

    public Status getStatus() {
        return periods.isEmpty() ? Status.SKIPPED_DATE : Status.PRESENT;
    }

    public List<Period> getPeriods() {
        return periods;
    }

    public static final class Period {
        private final Instant start;
        private final Instant end;
        private final Map<Threshold, Boolean> initiallyAbove;
        private final Map<Threshold, RiseSetStatus> statuses;
        private final List<Event> events;

        public Period(Instant start, Instant end, Map<Threshold, Boolean> initiallyAbove, List<Event> events) {
            this.start = Objects.requireNonNull(start);
            this.end = Objects.requireNonNull(end);
            Objects.requireNonNull(events);
            if (!start.isBefore(end) || initiallyAbove.isEmpty()) {
                throw new IllegalArgumentException("Missing interval or initial states");
            }
            this.initiallyAbove = Collections.unmodifiableMap(new EnumMap<>(initiallyAbove));
            List<Event> ordered = new ArrayList<>(events);
            ordered.sort(Comparator.comparing(Event::getInstant));
            this.events = Collections.unmodifiableList(ordered);

            Map<Threshold, RiseSetStatus> result = new EnumMap<>(Threshold.class);
            this.initiallyAbove.forEach((threshold, above) -> result.put(threshold, above
                    ? RiseSetStatus.ALWAYS_ABOVE_HORIZON : RiseSetStatus.ALWAYS_BELOW_HORIZON));
            Map<Threshold, Boolean> state = new EnumMap<>(this.initiallyAbove);
            for (Event event : ordered) {
                if (event.instant.isBefore(start) || !event.instant.isBefore(end)) {
                    throw new IllegalArgumentException("Event outside period");
                }
                if (event.kind == Kind.UPPER_TRANSIT) continue;
                boolean rising = event.kind == Kind.UPWARD;
                Boolean before = state.put(event.threshold, rising);
                if (before == null || before == rising) {
                    throw new IllegalArgumentException("Inconsistent crossing at " + event.instant);
                }
                RiseSetStatus previous = result.get(event.threshold);
                if (previous == RiseSetStatus.ALWAYS_ABOVE_HORIZON || previous == RiseSetStatus.ALWAYS_BELOW_HORIZON) {
                    result.put(event.threshold, rising ? RiseSetStatus.NO_SET : RiseSetStatus.NO_RISE);
                } else {
                    result.put(event.threshold, RiseSetStatus.NORMAL);
                }
            }
            this.statuses = Collections.unmodifiableMap(result);
        }

        public Instant getStart() {
            return start;
        }

        public Instant getEnd() {
            return end;
        }

        /** State immediately before the inclusive start. */
        public Map<Threshold, Boolean> getInitiallyAbove() {
            return initiallyAbove;
        }

        public Map<Threshold, RiseSetStatus> getStatuses() {
            return statuses;
        }

        public List<Event> getEvents() {
            return events;
        }
    }

    public static final class Event {
        private final Instant instant;
        private final Threshold threshold;
        private final Kind kind;

        public Event(Instant instant, Threshold threshold, Kind kind) {
            this.instant = Objects.requireNonNull(instant);
            this.threshold = Objects.requireNonNull(threshold);
            this.kind = Objects.requireNonNull(kind);
            if (kind == Kind.UPPER_TRANSIT) throw new IllegalArgumentException("Transit has no threshold");
        }

        private Event(Instant instant) {
            this.instant = Objects.requireNonNull(instant);
            this.threshold = null;
            this.kind = Kind.UPPER_TRANSIT;
        }

        public static Event upperTransit(Instant instant) {
            return new Event(instant);
        }

        public Instant getInstant() {
            return instant;
        }

        public Optional<Threshold> getThreshold() {
            return Optional.ofNullable(threshold);
        }

        public Kind getKind() {
            return kind;
        }
    }
}
