package com.singulariti.os.ephemeris.domain;

import java.time.ZoneId;
import java.util.Objects;

/** Latitude positive north, longitude positive east. */
public final class Location {
    private final double latitudeDegrees;
    private final double longitudeDegrees;
    private final ZoneId zone;

    public Location(double latitudeDegrees, double longitudeDegrees, ZoneId zone) {
        this.zone = Objects.requireNonNull(zone, "zone");
        if (!Double.isFinite(latitudeDegrees) || Math.abs(latitudeDegrees) > 90) {
            throw new IllegalArgumentException("Latitude must be within [-90, 90] degrees");
        }
        if (!Double.isFinite(longitudeDegrees) || Math.abs(longitudeDegrees) > 180) {
            throw new IllegalArgumentException("Longitude must be within [-180, 180] degrees");
        }
        this.latitudeDegrees = latitudeDegrees;
        this.longitudeDegrees = longitudeDegrees;
    }

    public double getLatitudeDegrees() {
        return latitudeDegrees;
    }

    public double getLongitudeDegrees() {
        return longitudeDegrees;
    }

    public ZoneId getZone() {
        return zone;
    }
}
