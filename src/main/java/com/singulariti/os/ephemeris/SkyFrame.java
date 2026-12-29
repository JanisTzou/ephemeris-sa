package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.utils.DateTimeUtils;
import java.time.Instant;

import static com.singulariti.os.ephemeris.utils.MathUtils.*;

final class SkyFrame {
    static final double AU_KM = 149597870.7;
    static final double LIGHT_DAYS_PER_AU = AU_KM / 299792.458 / 86400;
    final Instant instant;
    final double centuries;
    final double nutationLongitude, nutationObliquity, meanObliquity, obliquity;

    SkyFrame(Instant instant) {
        this.instant = instant;
        double ttSeconds = 32.184 + taiMinusUtc(instant.getEpochSecond());
        centuries = (DateTimeUtils.julianDate(instant) - 2451545 + ttSeconds / 86400) / 36525;
        double omega = 125.04452 - 1934.136261 * centuries;
        double sun = 280.4665 + 36000.7698 * centuries;
        double moon = 218.3165 + 481267.8813 * centuries;
        nutationLongitude = (-17.20 * sind(omega) - 1.32 * sind(2 * sun)
                - 0.23 * sind(2 * moon) + 0.21 * sind(2 * omega)) / 3600;
        nutationObliquity = (9.20 * cosd(omega) + 0.57 * cosd(2 * sun)
                + 0.10 * cosd(2 * moon) - 0.09 * cosd(2 * omega)) / 3600;
        meanObliquity = 23 + 26.0 / 60 + (21.448 + centuries * (-46.8150
                + centuries * (-0.00059 + 0.001813 * centuries))) / 3600;
        obliquity = meanObliquity + nutationObliquity;
    }

    // USNO TAI-UTC transitions since 2000. Hold the endpoint offsets outside the table.
    private static int taiMinusUtc(long seconds) {
        if (seconds >= 1483228800) return 37;
        if (seconds >= 1435708800) return 36;
        if (seconds >= 1341100800) return 35;
        if (seconds >= 1230768000) return 34;
        if (seconds >= 1136073600) return 33;
        return 32;
    }

    double apparentSiderealHours(double longitudeDegrees) {
        double mean = DateTimeUtils.localMeanSiderealHours(instant, longitudeDegrees);
        return rev(mean * 15 + nutationLongitude * cosd(obliquity)) / 15;
    }

    Equatorial equatorial(double longitude, double latitude, double distance) {
        double lambda = longitude + nutationLongitude;
        double x = cosd(lambda) * cosd(latitude);
        double y = sind(lambda) * cosd(latitude);
        double z = sind(latitude);
        double north = y * sind(obliquity) + z * cosd(obliquity);
        double east = y * cosd(obliquity) - z * sind(obliquity);
        return new Equatorial(rev(atan2d(east, x)) / 15, atan2d(north, Math.hypot(x, east)), distance);
    }
}
