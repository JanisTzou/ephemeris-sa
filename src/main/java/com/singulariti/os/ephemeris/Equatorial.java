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

    MathUtils.Horizontal horizontal(SkyFrame frame, Location location) {
        double hours = frame.apparentSiderealHours(location.getLongitudeDegrees()) - raHours;
        return MathUtils.horizontal(hours * 15, decDegrees, location.getLatitudeDegrees());
    }
}
