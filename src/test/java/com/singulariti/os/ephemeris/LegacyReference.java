package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.AstronomyReferenceTest.Day;
import com.singulariti.os.ephemeris.AstronomyReferenceTest.Position;
import com.singulariti.os.ephemeris.ReferenceChecks.Event;
import com.singulariti.os.ephemeris.domain.*;
import com.singulariti.os.ephemeris.utils.*;
import java.time.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import static java.lang.Double.parseDouble;

final class LegacyReference {
    private static Observatory observer(String[] site, Instant t, ZoneId zone) {
        double lat = parseDouble(site[1]), lon = parseDouble(site[2]);
        Place place = new Place(site[0], Math.abs(lat), lat < 0 ? Pole.SOUTH : Pole.NORTH,
                Math.abs(lon), lon < 0 ? Pole.WEST : Pole.EAST, TimeZone.getTimeZone(zone), "", "");
        return new Observatory(place, t.atZone(zone));
    }

    static Double control(String quantity, String input, Map<String, String[]> sites) {
        String[] parts = input.split(",");
        switch (quantity) {
            case "SEX": return FormatUtils.parseCol(input);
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

    static int size() {
        return StarCatalog.getStars().size();
    }

    private static Star star(String id) {
        return StarCatalog.getStars().get(Integer.parseInt(id.substring(5)) - 1);
    }

    static String[] catalog(String id) {
        Star s = star(id);
        return new String[]{s.getId(), s.getConstellation(), s.getTraditionalName(),
                Double.toString(FormatUtils.parseCol(s.getRa())), Double.toString(FormatUtils.parseCol(s.getDe())),
                Double.toString(parseDouble(s.getMg()) / 100), s.getType(), s.getSpec()};
    }

    static Position position(String body, String[] site, Instant t, ZoneId zone) {
        Location location = new Location(parseDouble(site[1]), parseDouble(site[2]), zone);
        double ra, dec, sidereal;
        Double distance = null, phase = null, illumination = null;
        if (body.startsWith("star-")) {
            Star s = star(body);
            ra = FormatUtils.parseCol(s.getRa());
            dec = FormatUtils.parseCol(s.getDe());
            sidereal = DateTimeUtils.localMeanSiderealHours(t, location.getLongitudeDegrees());
        } else {
            SkyFrame frame = new SkyFrame(t);
            Equatorial coordinates;
            if (body.equals("Moon")) {
                coordinates = MoonPositionCalculator.moonpos(frame);
                phase = MoonPositionCalculator.phaseDegrees(coordinates, SunPositionCalculator.coordinates(frame));
                illumination = MoonPositionCalculator.illuminationPercent(phase);
            } else if (body.equals("Sun")) {
                coordinates = SunPositionCalculator.coordinates(frame);
            } else {
                coordinates = PlanetPositionCalculator.coordinates(PlanetCatalog.byName(body), frame);
            }
            ra = coordinates.raHours;
            dec = coordinates.decDegrees;
            distance = coordinates.distance;
            sidereal = frame.apparentSiderealHours(location.getLongitudeDegrees());
        }
        MathUtils.Horizontal h = MathUtils.horizontal((sidereal - ra) * 15, dec, location.getLatitudeDegrees());
        Double azimuth = h.azimuthDegrees.isPresent() ? h.azimuthDegrees.getAsDouble() : null;
        return new Position(ra, dec, h.altitudeDegrees, azimuth, distance, phase, illumination);
    }

    static Day day(String body, String[] site, LocalDate date) {
        ZoneId zone = ZoneId.of(site[3]);
        Observatory obs = observer(site, date.atStartOfDay(zone).toInstant(), zone);
        Day day = new Day();
        switch (body) {
            case "Sun":
                SunPosition s = new SunPositionCalculator().getPosition(obs);
                pair(day, "H", s.getRiseSetStatus(), s.getRiseTime(), s.getSetTime());
                pair(day, "C", s.getCivilTwilightStatus(), s.getCivilDawnTime(), s.getCivilDuskTime());
                pair(day, "N", s.getNauticalTwilightStatus(), s.getNauticalDawnTime(), s.getNauticalDuskTime());
                pair(day, "A", s.getAstronomicalTwilightStatus(), s.getAstronomicalDawnTime(), s.getAstronomicalDuskTime());
                break;
            case "Moon":
                MoonPosition m = new MoonPositionCalculator().getPosition(obs);
                pair(day, "H", m.getRiseSetStatus(), m.getRiseTime(), m.getSetTime());
                break;
            default:
                PlanetPosition p = new PlanetPositionCalculator().getPosition(PlanetCatalog.byName(body), obs);
                pair(day, "H", p.getRiseSetStatus(), p.getRise(), p.getSet());
                if (p.getTransit() != null) day.events.add(new Event("T", p.getTransit().toOffsetDateTime()));
        }
        day.events.sort(Comparator.comparing(e -> e.time.toInstant()));
        return day;
    }

    private static void pair(Day day, String kind, RiseSetStatus status, ZonedDateTime rise, ZonedDateTime set) {
        day.statuses.put(kind, status.name());
        if (rise != null) day.events.add(new Event(kind + "+", rise.toOffsetDateTime()));
        if (set != null) day.events.add(new Event(kind + "-", set.toOffsetDateTime()));
    }

    static List<Instant> samples(String body, String[] site, Instant start, Instant end, int minutes) {
        ZoneId zone = ZoneId.of(site[3]);
        ZonedDateTime a = start.atZone(zone), b = end.atZone(zone);
        Observatory obs = observer(site, start, zone);
        List<Instant> times = new ArrayList<>();
        switch (body) {
            case "Sun":
                new SunPositionCalculator().getEphemeris(obs, a, b, minutes)
                        .forEach(p -> times.add(p.getDate().toInstant()));
                break;
            case "Moon":
                new MoonPositionCalculator().getEphemeris(obs, a, b, minutes)
                        .forEach(p -> times.add(p.getDate().toInstant()));
                break;
            case "Mars":
                new PlanetPositionCalculator().getEphemeris(PlanetCatalog.byName(body), obs, a, b, minutes)
                        .forEach(p -> times.add(p.getDate().toInstant()));
                break;
            default:
                new StarPositionCalculator().getEphemeris(star(body), obs, a, b, minutes)
                        .forEach(p -> times.add(p.getDate().toInstant()));
        }
        return times;
    }
}
