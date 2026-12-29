package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.*;
import com.singulariti.os.ephemeris.utils.*;
import java.time.*;
import java.util.Map;

import static java.lang.Double.parseDouble;

final class LegacyReference {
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
}
