package com.singulariti.os.ephemeris;

final class Equatorial {
    final double raHours;
    final double decDegrees;
    final double distance;

    Equatorial(double raHours, double decDegrees, double distance) {
        this.raHours = raHours;
        this.decDegrees = decDegrees;
        this.distance = distance;
    }
}
