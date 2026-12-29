package com.singulariti.os.ephemeris;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.Test;

import static org.junit.Assert.*;

public class FixtureValidationTest {
    private static List<String> rows(String file) throws Exception {
        try (InputStream stream = FixtureValidationTest.class.getResourceAsStream("/astronomy/" + file)) {
            assertNotNull("Missing frozen " + file, stream);
            return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.toList());
        }
    }

    @Test
    public void completeInventoryIncludesProvenanceAndBudgets() throws Exception {
        Set<String> files = new HashSet<>(Arrays.asList("sites.tsv", "days.tsv", "positions.tsv",
                "controls.tsv", "sampling.tsv", "stars.tsv", "sources.properties"));
        for (String line : rows("inventory.sha256")) {
            String[] parts = line.split("  ");
            assertTrue("Unexpected or duplicate file " + line, files.remove(parts[1]));
            List<String> lines = rows(parts[1]);
            assertTrue("Missing cases " + line, lines.size() > 1);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String row : lines) digest.update((row + "\n").getBytes(StandardCharsets.UTF_8));
            assertEquals("Missing or altered evidence in " + parts[1], parts[0],
                    String.format("%064x", new java.math.BigInteger(1, digest.digest())));
        }
        assertTrue("Missing evidence " + files, files.isEmpty());
    }

    @Test
    public void keysAndNumbersAreValid() throws Exception {
        Set<String> ids = new HashSet<>();
        for (String file : Arrays.asList("sites", "days", "positions", "controls", "sampling", "stars")) {
            List<String> lines = rows(file + ".tsv");
            String[] header = lines.remove(0).split("\t");
            for (String line : lines) {
                String[] fields = line.split("\t", -1);
                assertTrue("Duplicate or missing ID " + line, !fields[0].isEmpty() && ids.add(fields[0]));
                assertEquals("Missing field " + line, header.length, fields.length);
                for (int i = 0; i < fields.length; i++) {
                    assertFalse("Empty " + header[i] + " in " + line, fields[i].trim().isEmpty());
                    if (header[i].matches(".*_(deg|h|km|pct|mag)|value|distance|limit|uncertainty")) {
                        if (!fields[i].equals("-")) {
                            assertTrue("Nonfinite " + line, Double.isFinite(Double.parseDouble(fields[i])));
                        }
                    }
                }
                if (file.equals("positions")) {
                    String unit = fields[1].equals("Moon") ? "km" : fields[1].startsWith("star-") ? "-" : "AU";
                    assertEquals("Wrong distance unit " + line, unit, fields[9]);
                    Instant.parse(fields[3]);
                }
            }
        }
    }

    @Test
    public void sampleCountsUseElapsedTimeAndIncludeEndOnce() throws Exception {
        List<String> samples = rows("sampling.tsv");
        samples.remove(0);
        for (String row : samples) {
            String[] fields = row.split("\t");
            Duration span = Duration.between(Instant.parse(fields[2]), Instant.parse(fields[3]));
            Duration step = Duration.parse(fields[4]);
            if (span.isNegative() || step.isNegative() || step.isZero()) {
                assertEquals("Invalid interval " + row, "IllegalArgumentException", fields[5]);
            } else {
                long count = 1 + (span.toNanos() + step.toNanos() - 1) / step.toNanos();
                assertEquals("Wrong endpoint count " + row, count, Long.parseLong(fields[5]));
            }
        }
    }

    @Test
    public void periodsAreCompleteAndEventsAgreeWithStates() throws Exception {
        Map<String, ZoneId> sites = new HashMap<>();
        List<String> siteRows = rows("sites.tsv");
        siteRows.remove(0);
        for (String row : siteRows) {
            String[] site = row.split("\t");
            sites.put(site[0], ZoneId.of(site[3]));
        }
        List<String> days = rows("days.tsv");
        days.remove(0);
        for (String row : days) {
            String[] day = row.split("\t");
            ZoneId zone = sites.get(day[2]);
            assertNotNull("Unknown site " + row, zone);
            LocalDate date = LocalDate.parse(day[3]);
            List<String> periods = new ArrayList<>();
            Instant midnight = date.atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
            boolean inside = false;
            String start = null;
            // All transition instants and local midnights in the pinned cases fall on quarter hours.
            for (Instant t = midnight.minusSeconds(86400); !t.isAfter(midnight.plusSeconds(172800));
                 t = t.plusSeconds(900)) {
                boolean matches = t.atZone(zone).toLocalDate().equals(date);
                if (matches && !inside) start = t.toString();
                if (inside && !matches) periods.add(start + "/" + t);
                inside = matches;
            }
            if (periods.isEmpty()) {
                assertEquals("Missing skip " + row, "SKIPPED_DATE", day[4]);
                continue;
            }
            String[] stored = day[4].split(";", -1);
            assertEquals("Split or missing period " + row, periods.size(), stored.length);
            for (int i = 0; i < stored.length; i++) {
                String[] period = stored[i].split("\\|");
                assertEquals("Wrong bounds " + row, periods.get(i), period[0]);
                validateEvents(zone, date, day[1], period, row);
            }
        }
    }

    private static void validateEvents(ZoneId zone, LocalDate date, String body, String[] period, String row) {
        String[] limits = period[0].split("/");
        Instant start = Instant.parse(limits[0]), end = Instant.parse(limits[1]);
        String thresholds = body.equals("Sun") ? "HCNA" : "H";
        String[] states = period[1].split(",");
        assertEquals("Missing threshold " + row, thresholds.length(), states.length);
        List<String> events = period[2].equals("-") ? new ArrayList<>() : Arrays.asList(period[2].split(","));
        Instant previous = start.minusNanos(1);
        for (String event : events) {
            String[] parts = event.split("@");
            boolean planet = !body.equals("Moon") && !body.equals("Sun");
            assertTrue("Bad event type " + row, (planet && parts[0].equals("T"))
                    || parts[0].matches("[" + thresholds + "][+-]"));
            OffsetDateTime time = OffsetDateTime.parse(parts[1]);
            assertEquals("Wrong date " + row, date, time.toLocalDate());
            Instant t = time.toInstant();
            assertEquals("Wrong offset " + row, zone.getRules().getOffset(t), time.getOffset());
            assertTrue("Outside period or unordered " + row, t.isAfter(previous) && t.isBefore(end));
            previous = t;
        }
        for (int i = 0; i < states.length; i++) {
            String threshold = thresholds.substring(i, i + 1);
            boolean above = states[i].charAt(1) == '+';
            boolean rise = false, set = false;
            for (String event : events) {
                if (!event.startsWith(threshold)) continue;
                assertEquals("Inconsistent crossing " + row, above ? '-' : '+', event.charAt(1));
                above = !above;
                rise |= above;
                set |= !above;
            }
            String expected = rise ? (set ? "NORMAL" : "NO_SET") : set ? "NO_RISE"
                    : above ? "ALWAYS_ABOVE_HORIZON" : "ALWAYS_BELOW_HORIZON";
            assertTrue("Bad initial state or status " + row, states[i].matches(threshold + "[+-]" + expected));
        }
    }
}
