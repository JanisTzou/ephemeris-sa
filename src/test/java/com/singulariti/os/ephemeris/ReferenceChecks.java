package com.singulariti.os.ephemeris;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

final class ReferenceChecks {
    final Map<String, String> errors = new TreeMap<>();
    private static final Properties settings = new Properties();

    static {
        try (InputStream input = resource("sources.properties")) {
            settings.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    static double limit(String key) {
        return Double.parseDouble(settings.getProperty(key));
    }

    static InputStream resource(String name) {
        InputStream input = ReferenceChecks.class.getResourceAsStream("/astronomy/" + name);
        assertNotNull("Missing " + name, input);
        return input;
    }

    static List<String[]> rows(String name) throws IOException {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(resource(name + ".tsv"), UTF_8))) {
            return input.lines().skip(1).map(line -> line.split("\t")).collect(Collectors.toList());
        }
    }

    static final class Event {
        final String kind;
        final OffsetDateTime time;

        Event(String kind, OffsetDateTime time) {
            this.kind = kind;
            this.time = time;
        }

        public String toString() {
            return kind + "@" + time;
        }
    }

    static List<Event> eventsOf(String periods) {
        List<Event> result = new ArrayList<>();
        for (String p : periods.split(";")) {
            String events = p.split("\\|")[2];
            if (events.equals("-")) continue;
            for (String event : events.split(",")) {
                String[] parts = event.split("@");
                result.add(new Event(parts[0], OffsetDateTime.parse(parts[1])));
            }
        }
        return result;
    }

    void exact(String key, Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            errors.put(key, "expected " + expected + ", got " + actual);
        }
    }

    void numeric(String key, String expected, Double actual, double tolerance, double period) {
        if (expected.equals("-") || actual == null) {
            exact(key, expected, actual == null ? "-" : actual.toString());
            return;
        }
        double delta = actual - Double.parseDouble(expected);
        if (period > 0) delta = Math.IEEEremainder(delta, period);
        if (!Double.isFinite(delta) || Math.abs(delta) > tolerance) {
            errors.put(key, "expected " + expected + ", got " + actual + ", delta " + delta);
        }
    }

    void events(String key, List<Event> expected, List<Event> actual) {
        if (expected.size() != actual.size()) errors.put(key + ".count", "expected " + expected + ", got " + actual);
        Duration budget = Duration.ofSeconds((long) (limit("event.limit_s") - limit("event.uncertainty_s")));
        for (int i = 0; i < Math.min(expected.size(), actual.size()); i++) {
            Event e = expected.get(i), a = actual.get(i);
            String prefix = key + "." + i;
            exact(prefix + ".kind", e.kind, a.kind);
            exact(prefix + ".date", e.time.toLocalDate(), a.time.toLocalDate());
            exact(prefix + ".offset", e.time.getOffset(), a.time.getOffset());
            Duration difference = Duration.between(e.time.toInstant(), a.time.toInstant());
            if (difference.abs().compareTo(budget) > 0) {
                errors.put(prefix + ".seconds", "expected " + e + ", got " + a + ", delta " + difference);
            }
            if (i > 0 && !actual.get(i - 1).time.isBefore(a.time)) errors.put(prefix + ".order", actual.toString());
        }
    }
}
