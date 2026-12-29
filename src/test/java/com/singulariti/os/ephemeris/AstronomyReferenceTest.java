package com.singulariti.os.ephemeris;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.junit.Test;

import static com.singulariti.os.ephemeris.ReferenceChecks.*;
import static java.lang.Double.parseDouble;
import static org.junit.Assert.*;

public class AstronomyReferenceTest {
    private final ReferenceChecks check = new ReferenceChecks();

    @Test
    public void compareEntireInventory() throws Exception {
        Map<String, String[]> sites = new HashMap<>();
        for (String[] site : rows("sites")) sites.put(site[0], site);
        for (String[] c : rows("controls")) {
            Double actual = LegacyReference.control(c[1], c[2], sites);
            double period = c[1].equals("LMST") ? 24 : c[1].equals("AZ") ? 360 : 0;
            check.numeric(c[0] + "." + c[1], c[3], actual, parseDouble(c[6]), period);
        }
        List<String[]> stars = rows("stars");
        check.exact("catalog.size", stars.size(), LegacyReference.size());
        for (String[] star : stars) catalog(star);
        for (String[] p : rows("positions")) position(p, sites.get(p[2]));
        for (String[] d : rows("days")) day(d, sites.get(d[2]));
        for (String[] sample : rows("sampling")) samples(sample, sites.get(sample[1]));
        verifyDiscrepancies();
    }

    private void catalog(String[] expected) {
        String id = expected[0];
        String[] star = LegacyReference.catalog(id);
        String[] fields = {"designation", "constellation", "name", "ra", "dec", "magnitude", "type", "spectrum"};
        for (int i = 0; i < fields.length; i++) {
            String key = id + "." + fields[i];
            if (i == 3 || i == 4) {
                double scale = i == 3 ? 15 : 1;
                check.numeric(key, Double.toString(scale * parseDouble(expected[i + 1])),
                        scale * parseDouble(star[i]), limit("Star.catalog_deg"), i == 3 ? 360 : 0);
            } else {
                check.exact(key, expected[i + 1], star[i]);
            }
        }
    }

    static final class Position {
        final double raHours, dec, altitude;
        final Double azimuth, distance, phase, illumination;

        Position(double raHours, double dec, double altitude, Double azimuth, Double distance,
                 Double phase, Double illumination) {
            this.raHours = raHours;
            this.dec = dec;
            this.altitude = altitude;
            this.azimuth = azimuth;
            this.distance = distance;
            this.phase = phase;
            this.illumination = illumination;
        }

        List<Double> values() {
            return Arrays.asList(raHours, dec, altitude, azimuth, distance, phase, illumination);
        }
    }

    private void position(String[] p, String[] site) {
        String id = p[0], body = p[1];
        Instant t = Instant.parse(p[3]);
        String family = body.startsWith("star-") ? "Star" : body.equals("Sun") || body.equals("Moon") ? body : "Planet";
        boolean star = family.equals("Star");
        Position a = LegacyReference.position(body, site, t, ZoneId.of(site[3]));
        ZoneId other = site[3].equals("UTC") ? ZoneId.of("Europe/Prague") : ZoneOffset.UTC;
        check.exact(id + ".zone", a.values(), LegacyReference.position(body, site, t, other).values());
        double angle = limit(family + ".angle_deg");
        double equatorial = star ? limit("Star.catalog_deg") : angle;
        check.numeric(id + ".ra", p[4], a.raHours * 15, equatorial, 360);
        check.numeric(id + ".dec", p[5], a.dec, equatorial, 0);
        check.numeric(id + ".alt", p[6], a.altitude, angle, 0);
        check.numeric(id + ".az", p[7], a.azimuth, limit(star ? "Star.azimuth_deg" : "azimuth_deg"), 360);
        if (!star) check.numeric(id + ".distance", p[8], a.distance, limit(family + ".distance_" + p[9]), 0);
        if (body.equals("Moon")) {
            check.numeric(id + ".phase", p[10], a.phase, limit("Moon.phase_deg"), 0);
            check.numeric(id + ".illumination", p[11], a.illumination, limit("Moon.illumination_pct"), 0);
        }
        check.errors.put(id + ".numericApi", "No numeric observation result");
    }

    static final class Day {
        final List<Event> events = new ArrayList<>();
        final Map<String, String> statuses = new HashMap<>();
    }

    private void day(String[] d, String[] site) {
        String id = d[0];
        LocalDate date = LocalDate.parse(d[3]);
        ZoneId zone = ZoneId.of(site[3]);
        if (d[4].equals("SKIPPED_DATE")) {
            assertNotEquals(id + " cannot be supplied by observation instant",
                    date, date.atStartOfDay(zone).toLocalDate());
            check.errors.put(id + ".skipped", "No skipped day result");
            return;
        }
        Day actual = LegacyReference.day(d[1], site, date);
        check.events(id, eventsOf(d[4]), actual.events);
        if (d[4].contains(";")) {
            check.errors.put(id + ".splitStatus", "No per-period statuses");
        } else {
            for (String state : d[4].split("\\|")[1].split(",")) {
                String threshold = state.substring(0, 1);
                check.exact(id + "." + threshold + ".status", state.substring(2), actual.statuses.get(threshold));
            }
        }
        check.errors.put(id + ".periods", "No period bounds or initial states");
    }

    private void samples(String[] row, String[] site) {
        String id = row[0];
        Instant start = Instant.parse(row[2]), end = Instant.parse(row[3]);
        Duration step = Duration.parse(row[4]);
        check.errors.put(id + ".sampler", "No Instant/Duration sampler");
        if (step.isNegative() || step.isZero()) {
            assertEquals(id + " unsafe legacy step", "IllegalArgumentException", row[5]);
            return;
        }
        // A whole minute gives the same endpoints for equality and an oversized step.
        boolean wholeMinutes = step.equals(Duration.ofMinutes(step.toMinutes()));
        if (!wholeMinutes && step.compareTo(Duration.between(start, end)) < 0) {
            assertEquals("Unbound fractional case", "partial", id);
            return;
        }
        int minutes = Math.max(1, (int) step.toMinutes());
        if (end.isBefore(start)) {
            for (String body : Arrays.asList("Sun", "Moon", "Mars", "star-030")) {
                check.exact(id + "." + body, row[5], LegacyReference.samples(body, site, start, end, minutes));
            }
            return;
        }
        List<Instant> expected = new ArrayList<>();
        for (Instant t = start; t.isBefore(end); t = t.plus(step)) expected.add(t);
        expected.add(end);
        assertEquals(id + " sample count", Integer.parseInt(row[5]), expected.size());
        for (String body : Arrays.asList("Sun", "Moon", "Mars", "star-030")) {
            check.exact(id + "." + body, expected, LegacyReference.samples(body, site, start, end, minutes));
        }
    }

    private void verifyDiscrepancies() throws Exception {
        TreeSet<String> known = new TreeSet<>();
        if (System.getenv("REFERENCE_STRICT") == null) {
            for (String[] row : rows("legacy")) {
                assertTrue("Missing owner or reason for " + row[0], row[2].matches("[3-8]") && !row[3].isEmpty());
                for (String field : row[1].split(",")) {
                    assertTrue("Duplicate discrepancy " + row[0] + "." + field, known.add(row[0] + "." + field));
                }
            }
        }
        List<String> unexpected = new ArrayList<>();
        check.errors.forEach((key, detail) -> {
            if (!known.remove(key)) {
                System.out.println(key + "\t" + detail);
                unexpected.add(key);
            }
        });
        assertTrue("Unexpected failures " + unexpected + ", unexpected passes " + known,
                unexpected.isEmpty() && known.isEmpty());
    }
}
