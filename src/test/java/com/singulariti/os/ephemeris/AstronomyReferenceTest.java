package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.*;
import com.singulariti.os.ephemeris.utils.CatalogInputs;
import com.singulariti.os.ephemeris.utils.DateTimeUtils;
import com.singulariti.os.ephemeris.utils.MathUtils;
import com.singulariti.os.ephemeris.utils.PlanetCatalog;
import com.singulariti.os.ephemeris.utils.StarCatalog;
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
            Double actual = control(c[1], c[2], sites);
            double period = c[1].equals("LMST") ? 24 : c[1].equals("AZ") ? 360 : 0;
            check.numeric(c[0] + "." + c[1], c[3], actual, parseDouble(c[6]), period);
        }
        List<String[]> stars = rows("stars");
        check.exact("catalog.size", stars.size(), StarCatalog.getStars().size());
        for (String[] star : stars) catalog(star);
        for (String[] p : rows("positions")) position(p, sites.get(p[2]));
        for (String[] d : rows("days")) day(d, sites.get(d[2]));
        for (String[] sample : rows("sampling")) samples(sample, sites.get(sample[1]));
        assertTrue("Reference mismatches " + check.errors, check.errors.isEmpty());
    }

    private static Double control(String quantity, String input, Map<String, String[]> sites) {
        String[] parts = input.split(",");
        switch (quantity) {
            case "SEX": return CatalogInputs.parseAngle(input);
            case "JD": return DateTimeUtils.julianDate(Instant.parse(input));
            case "LMST":
                String[] site = sites.get(parts[0]);
                return DateTimeUtils.localMeanSiderealHours(Instant.parse(parts[1]), parseDouble(site[2]));
            case "ALT":
            case "AZ":
            case "AZ_ABSENT":
                MathUtils.Horizontal h = MathUtils.horizontal(parseDouble(parts[0]), parseDouble(parts[1]),
                        parseDouble(parts[2]));
                if (quantity.equals("ALT")) return h.altitudeDegrees;
                return h.azimuthDegrees.isPresent() ? h.azimuthDegrees.getAsDouble() : null;
            default:
                SkyFrame frame = new SkyFrame(Instant.parse(input));
                switch (quantity) {
                    case "EOT": return SunPositionCalculator.equationOfTimeMinutes(frame);
                    case "dpsi": return frame.nutationLongitude;
                    case "deps": return frame.nutationObliquity;
                    case "obliquity": return frame.meanObliquity;
                    default: throw new AssertionError("Unknown control " + quantity);
                }
        }
    }

    private void catalog(String[] expected) {
        String id = expected[0];
        Star star = CatalogInputs.star(id);
        check.exact(id + ".designation", expected[1], star.getId());
        check.exact(id + ".constellation", expected[2], star.getConstellation());
        check.exact(id + ".name", expected[3], star.getTraditionalName());
        check.numeric(id + ".ra", expected[4], star.getRightAscensionHours(), limit("Star.catalog_deg") / 15, 24);
        check.numeric(id + ".dec", expected[5], star.getDeclinationDegrees(), limit("Star.catalog_deg"), 0);
        check.exact(id + ".magnitude", parseDouble(expected[6]), star.getMagnitude());
        check.exact(id + ".type", expected[7], star.getType());
        check.exact(id + ".spectrum", expected[8], star.getSpec());
    }

    private Position observe(String body, Location location, Instant t) {
        switch (body) {
            case "Sun": return new SunPositionCalculator().position(location, t);
            case "Moon": return new MoonPositionCalculator().position(location, t);
            default:
                if (body.startsWith("star-")) {
                    Star star = CatalogInputs.star(body);
                    StarPosition p = new StarPositionCalculator().position(location, t, star);
                    assertSame(body + " catalog identity", star, p.getStar());
                    return p;
                }
                Planet planet = PlanetCatalog.byName(body);
                PlanetPosition p = new PlanetPositionCalculator().position(location, t, planet);
                assertSame(body + " target", planet, p.getPlanet());
                return p;
        }
    }

    private List<?> values(Position p) {
        List<Object> values = new ArrayList<>(Arrays.asList(p.getInstant(), p.getRightAscensionHours(),
                p.getDeclinationDegrees(), p.getAltitudeDegrees(), p.getAzimuthDegrees()));
        if (p instanceof MoonPosition) {
            MoonPosition m = (MoonPosition) p;
            values.add(m.getDistanceKm());
            values.add(m.getPhaseAngleDegrees());
            values.add(m.getIlluminationPercent());
        } else if (p instanceof SunPosition) {
            values.add(((SunPosition) p).getDistanceAu());
        } else if (p instanceof PlanetPosition) {
            values.add(((PlanetPosition) p).getDistanceAu());
            values.add(((PlanetPosition) p).getPlanet());
        } else {
            values.add(((StarPosition) p).getStar());
        }
        return values;
    }

    private Location location(String[] site, ZoneId zone) {
        return new Location(parseDouble(site[1]), parseDouble(site[2]), zone);
    }

    private void position(String[] p, String[] site) {
        String id = p[0], body = p[1];
        Instant t = Instant.parse(p[3]);
        String family = body.startsWith("star-") ? "Star" : body.equals("Sun") || body.equals("Moon") ? body : "Planet";
        boolean star = family.equals("Star");
        Position a = observe(body, location(site, ZoneId.of(site[3])), t);
        check.exact(id + ".instant", t, a.getInstant());
        ZoneId other = site[3].equals("UTC") ? ZoneId.of("Europe/Prague") : ZoneOffset.UTC;
        check.exact(id + ".zone", values(a), values(observe(body, location(site, other), t)));
        double angle = limit(family + ".angle_deg");
        double equatorial = star ? limit("Star.catalog_deg") : angle;
        check.numeric(id + ".ra", p[4], a.getRightAscensionHours() * 15, equatorial, 360);
        check.numeric(id + ".dec", p[5], a.getDeclinationDegrees(), equatorial, 0);
        check.numeric(id + ".alt", p[6], a.getAltitudeDegrees(), angle, 0);
        check.numeric(id + ".az", p[7], a.getAzimuthDegrees().isPresent() ? a.getAzimuthDegrees().getAsDouble() : null,
                 limit(star ? "Star.azimuth_deg" : "azimuth_deg"), 360);
        if (!star) {
            double distance = a instanceof MoonPosition ? ((MoonPosition) a).getDistanceKm()
                    : a instanceof SunPosition ? ((SunPosition) a).getDistanceAu() : ((PlanetPosition) a).getDistanceAu();
            check.numeric(id + ".distance", p[8], distance, limit(family + ".distance_" + p[9]), 0);
        }
        if (body.equals("Moon")) {
            check.numeric(id + ".phase", p[10], ((MoonPosition) a).getPhaseAngleDegrees(), limit("Moon.phase_deg"), 0);
            check.numeric(id + ".illumination", p[11], ((MoonPosition) a).getIlluminationPercent(), limit("Moon.illumination_pct"), 0);
        }
    }

    private void day(String[] d, String[] site) {
        String id = d[0];
        LocalDate date = LocalDate.parse(d[3]);
        ZoneId zone = ZoneId.of(site[3]);
        if (d[1].equals("Sun")) {
            Location location = location(site, zone);
            DailyEvents day = new SunPositionCalculator().events(location, date);
            verifyDay(id, date, zone, d[4], day);
            for (DailyEvents.Period period : day.getPeriods()) {
                verifySolarStates(id, location, period);
            }
            return;
        }
        if (d[1].equals("Moon")) {
            verifyDay(id, date, zone, d[4], new MoonPositionCalculator().events(location(site, zone), date));
            return;
        }
        Planet planet = PlanetCatalog.byName(d[1]);
        verifyDay(id, date, zone, d[4], new PlanetPositionCalculator().events(location(site, zone), date, planet));
    }

    private void verifySolarStates(String id, Location location, DailyEvents.Period p) {
        SunPositionCalculator sun = new SunPositionCalculator();
        Map<DailyEvents.Threshold, Boolean> above = new HashMap<>(p.getInitiallyAbove());
        Instant from = p.getStart();
        for (int i = 0; i <= p.getEvents().size(); i++) {
            DailyEvents.Event event = i < p.getEvents().size() ? p.getEvents().get(i) : null;
            Instant to = event == null ? p.getEnd() : event.getInstant();
            if (from.isBefore(to)) {
                Instant midpoint = from.plus(Duration.between(from, to).dividedBy(2));
                double altitude = sun.position(location, midpoint).getAltitudeDegrees();
                above.forEach((threshold, state) -> check.exact(id + "." + midpoint + "." + threshold,
                        altitude > limit("Sun." + threshold.name().charAt(0)), state));
            }
            if (event != null) above.put(event.getThreshold().get(), event.getKind() == DailyEvents.Kind.UPWARD);
            from = to;
        }
    }

    private void verifyDay(String id, LocalDate date, ZoneId zone, String expected, DailyEvents day) {
        check.exact(id + ".date", date, day.getDate());
        check.exact(id + ".zone", zone, day.getZone());
        boolean skipped = expected.equals("SKIPPED_DATE");
        check.exact(id + ".skipped", skipped, day.getStatus() == DailyEvents.Status.SKIPPED_DATE);
        String[] periods = skipped ? new String[0] : expected.split(";");
        assertEquals(id + " period count", periods.length, day.getPeriods().size());
        for (int i = 0; i < periods.length; i++) {
            DailyEvents.Period period = day.getPeriods().get(i);
            String key = id + ".period" + i;
            String[] parts = periods[i].split("\\|");
            String[] bounds = parts[0].split("/");
            check.exact(key + ".start", Instant.parse(bounds[0]), period.getStart());
            check.exact(key + ".end", Instant.parse(bounds[1]), period.getEnd());
            String[] states = parts[1].split(",");
            check.exact(key + ".states", states.length, period.getInitiallyAbove().size());
            check.exact(key + ".statuses", states.length, period.getStatuses().size());
            Map<DailyEvents.Threshold, Boolean> above = new HashMap<>(period.getInitiallyAbove());
            for (String state : states) {
                DailyEvents.Threshold threshold = threshold(state.charAt(0));
                check.exact(key + "." + threshold + ".initial", state.charAt(1) == '+', above.get(threshold));
                check.exact(key + "." + threshold + ".status", status(state.substring(2)),
                        period.getStatuses().get(threshold));
            }
            List<Event> events = new ArrayList<>();
            for (DailyEvents.Event event : period.getEvents()) {
                Instant time = event.getInstant();
                assertTrue(key + " outside period " + time,
                        !time.isBefore(period.getStart()) && time.isBefore(period.getEnd()));
                if (event.getKind() == DailyEvents.Kind.UPPER_TRANSIT) {
                    assertFalse(key + " transit has no threshold", event.getThreshold().isPresent());
                    events.add(new Event("T", time.atZone(zone).toOffsetDateTime()));
                    continue;
                }
                DailyEvents.Threshold threshold = event.getThreshold().get();
                boolean rising = event.getKind() == DailyEvents.Kind.UPWARD;
                check.exact(key + "." + threshold + ".before." + time, !rising, above.put(threshold, rising));
                String kind = threshold.name().substring(0, 1) + (rising ? "+" : "-");
                events.add(new Event(kind, time.atZone(zone).toOffsetDateTime()));
            }
            check.events(key, eventsOf(periods[i]), events);
        }
    }

    private static RiseSetStatus status(String label) {
        switch (label) {
            case "ALWAYS_ABOVE_HORIZON": return RiseSetStatus.ALWAYS_ABOVE;
            case "ALWAYS_BELOW_HORIZON": return RiseSetStatus.ALWAYS_BELOW;
            default: return RiseSetStatus.valueOf(label);
        }
    }

    private DailyEvents.Threshold threshold(char key) {
        switch (key) {
            case 'H': return DailyEvents.Threshold.HORIZON;
            case 'C': return DailyEvents.Threshold.CIVIL;
            case 'N': return DailyEvents.Threshold.NAUTICAL;
            case 'A': return DailyEvents.Threshold.ASTRONOMICAL;
            default: throw new AssertionError("Unknown threshold " + key);
        }
    }

    private void samples(String[] row, String[] site) {
        String id = row[0];
        Instant start = Instant.parse(row[2]), end = Instant.parse(row[3]);
        Duration step = Duration.parse(row[4]);
        Location location = location(site, ZoneId.of(site[3]));
        for (String body : Arrays.asList("Sun", "Moon", "Mars", "star-030")) {
            String key = id + "." + body;
            if (row[5].equals("IllegalArgumentException")) {
                assertThrows(key + " invalid bounds or step", IllegalArgumentException.class,
                        () -> sample(body, location, start, end, step));
                continue;
            }
            List<? extends Position> samples = sample(body, location, start, end, step);
            assertEquals(key + " sample count", Integer.parseInt(row[5]), samples.size());
            assertThrows(key + " result mutation", UnsupportedOperationException.class, samples::clear);
            for (int i = 0; i < samples.size(); i++) {
                Instant t = i == samples.size() - 1 ? end : start.plus(step.multipliedBy(i));
                Position p = samples.get(i);
                assertEquals(key + " elapsed step " + i, t, p.getInstant());
                assertEquals(key + " observation " + i, values(observe(body, location, t)), values(p));
            }
        }
    }

    private List<? extends Position> sample(String body, Location location, Instant start, Instant end, Duration step) {
        switch (body) {
            case "Sun": return new SunPositionCalculator().sample(location, start, end, step);
            case "Moon": return new MoonPositionCalculator().sample(location, start, end, step);
            case "Mars": return new PlanetPositionCalculator().sample(location, start, end, step, Planet.MARS);
            default: return new StarPositionCalculator().sample(location, start, end, step, CatalogInputs.star(body));
        }
    }
}
