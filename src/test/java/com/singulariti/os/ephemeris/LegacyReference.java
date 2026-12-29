package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.AstronomyReferenceTest.Day;
import com.singulariti.os.ephemeris.ReferenceChecks.Event;
import com.singulariti.os.ephemeris.domain.*;
import com.singulariti.os.ephemeris.utils.*;
import java.time.*;
import java.util.Comparator;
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

    static Star star(String id) {
        return StarCatalog.getStars().get(Integer.parseInt(id.substring(5)) - 1);
    }

    static String[] catalog(String id) {
        Star s = star(id);
        return new String[]{s.getId(), s.getConstellation(), s.getTraditionalName(),
                Double.toString(s.getRightAscensionHours()), Double.toString(s.getDeclinationDegrees()),
                Double.toString(s.getMagnitude()), s.getType(), s.getSpec()};
    }

    static Day day(String body, String[] site, LocalDate date) {
        ZoneId zone = ZoneId.of(site[3]);
        Observatory obs = observer(site, date.atStartOfDay(zone).toInstant(), zone);
        Day day = new Day();
        switch (body) {
            case "Sun":
                SunPositionCalculator sun = new SunPositionCalculator();
                pair(day, "H", sun.sunrise(obs, -0.833));
                pair(day, "C", sun.sunrise(obs, -6));
                pair(day, "N", sun.sunrise(obs, -12));
                pair(day, "A", sun.sunrise(obs, -18));
                break;
            case "Moon":
                pair(day, "H", new MoonPositionCalculator().moonrise(obs));
                break;
            default:
                PlanetPositionCalculator.PlanetEvents p =
                        new PlanetPositionCalculator().events(PlanetCatalog.byName(body), obs);
                pair(day, "H", p);
                if (p.transit != null) day.events.add(new Event("T", p.transit.toOffsetDateTime()));
        }
        day.events.sort(Comparator.comparing(e -> e.time.toInstant()));
        return day;
    }

    private static void pair(Day day, String kind, RiseSetTimes times) {
        day.statuses.put(kind, times.getStatus().name());
        if (times.getRise() != null) day.events.add(new Event(kind + "+", times.getRise().toOffsetDateTime()));
        if (times.getSet() != null) day.events.add(new Event(kind + "-", times.getSet().toOffsetDateTime()));
    }
}
