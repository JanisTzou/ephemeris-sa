package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.Location;
import com.singulariti.os.ephemeris.utils.MathUtils;

final class Equatorial {
    final double raHours;
    final double decDegrees;
    final double distance;

    Equatorial(double raHours, double decDegrees, double distance) {
        this.raHours = raHours;
        this.decDegrees = decDegrees;
        this.distance = distance;
    }

    double hourAngleDegrees(SkyFrame frame, Location location) {
        return 15 * (frame.apparentSiderealHours(location.getLongitudeDegrees()) - raHours);
    }

    MathUtils.Horizontal horizontal(SkyFrame frame, Location location) {
        return MathUtils.horizontal(hourAngleDegrees(frame, location), decDegrees, location.getLatitudeDegrees());
    }
}
