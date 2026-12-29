package com.singulariti.os.ephemeris.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.OptionalDouble;

public abstract class Position {
    private final Instant instant;
    private final double rightAscensionHours;
    private final double declinationDegrees;
    private final double altitudeDegrees;
    private final OptionalDouble azimuthDegrees;

    Position(Instant instant, double rightAscensionHours, double declinationDegrees,
             double altitudeDegrees, OptionalDouble azimuthDegrees) {
        this.instant = Objects.requireNonNull(instant, "instant");
        this.azimuthDegrees = Objects.requireNonNull(azimuthDegrees, "azimuthDegrees");
        if (!(rightAscensionHours >= 0 && rightAscensionHours < 24)
                || !(Math.abs(declinationDegrees) <= 90) || !(Math.abs(altitudeDegrees) <= 90)
                || azimuthDegrees.isPresent() && !(azimuthDegrees.getAsDouble() >= 0 && azimuthDegrees.getAsDouble() < 360)) {
            throw new IllegalArgumentException("Invalid angular coordinates");
        }
        this.rightAscensionHours = rightAscensionHours;
        this.declinationDegrees = declinationDegrees;
        this.altitudeDegrees = altitudeDegrees;
    }

    static double distance(double value) {
        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Invalid distance");
        return value;
    }

    public Instant getInstant() {
        return instant;
    }

    public double getRightAscensionHours() {
        return rightAscensionHours;
    }

    public double getDeclinationDegrees() {
        return declinationDegrees;
    }

    public double getAltitudeDegrees() {
        return altitudeDegrees;
    }

    public OptionalDouble getAzimuthDegrees() {
        return azimuthDegrees;
    }
}
