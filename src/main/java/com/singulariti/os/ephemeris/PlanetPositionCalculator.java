/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.Location;
import com.singulariti.os.ephemeris.domain.Coord3D;
import com.singulariti.os.ephemeris.domain.DailyEvents;
import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.domain.PlanetPosition;
import com.singulariti.os.ephemeris.utils.MathUtils;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.singulariti.os.ephemeris.utils.MathUtils.*;

/**
 *
 * @author John
 */
public class PlanetPositionCalculator {

    private static void requireTarget(Planet planet) {
        Objects.requireNonNull(planet, "planet");
        if (planet == Planet.EARTH) throw new IllegalArgumentException("Earth is the observer");
    }

    static Equatorial coordinates(Planet planet, SkyFrame frame) {
        requireTarget(planet);
        double t = frame.centuries;
        Coord3D earth = helios(Planet.EARTH, t);
        double delay = 0;
        for (int i = 0; i < 6; i++) {
            Coord3D body = helios(planet, t - delay / 36525);
            double distance = length(body.getX() - earth.getX(), body.getY() - earth.getY(),
                    body.getZ() - earth.getZ());
            double next = distance * SkyFrame.LIGHT_DAYS_PER_AU;
            if (Math.abs(next - delay) < 1e-10) return radecr(body, earth, frame);
            delay = next;
        }
        throw new ArithmeticException("Light travel time did not converge for " + planet);
    }

    static double eccentricAnomaly(double mean, double eccentricity) {
        double anomaly = mean;
        for (int i = 0; i < 12; i++) {
            double step = (anomaly - eccentricity * Math.sin(anomaly) - mean)
                    / (1 - eccentricity * Math.cos(anomaly));
            anomaly -= step;
            if (Math.abs(step) < 1e-13) return anomaly;
        }
        throw new ArithmeticException("Kepler equation did not converge");
    }

    static Coord3D helios(Planet planet, double centuries) {
        OrbitalElements orbit = OrbitalElements.of(planet);
        double node = orbit.nodeDegrees(centuries);
        double inclination = orbit.inclinationDegrees(centuries);
        double perihelion = orbit.perihelionDegrees(centuries);
        double mean = rev(orbit.longitudeDegrees(centuries) - perihelion);
        double a = orbit.axisAu(centuries);
        double e = orbit.eccentricity(centuries);
        double anomaly = eccentricAnomaly(Math.toRadians(mean), e);
        double x = a * (Math.cos(anomaly) - e);
        double y = a * Math.sqrt(1 - e * e) * Math.sin(anomaly);
        double radius = Math.hypot(x, y);
        double longitude = atan2d(y, x) + perihelion - node;
        double u = radius * cosd(longitude);
        double v = radius * sind(longitude);
        return new Coord3D(u * cosd(node) - v * sind(node) * cosd(inclination),
                u * sind(node) + v * cosd(node) * cosd(inclination), v * sind(inclination));
    }

    private static double length(double x, double y, double z) {
        return Math.sqrt(x * x + y * y + z * z);
    }

    static Equatorial radecr(Coord3D body, Coord3D earth, SkyFrame frame) {
        double x = body.getX() - earth.getX();
        double y = body.getY() - earth.getY();
        double z = body.getZ() - earth.getZ();
        double distance = length(x, y, z);
        // First-order annual aberration from the Earth's motion during light travel.
        double stepDays = 0.01;
        Coord3D before = helios(Planet.EARTH, frame.centuries - stepDays / 36525);
        Coord3D after = helios(Planet.EARTH, frame.centuries + stepDays / 36525);
        double scale = distance * SkyFrame.LIGHT_DAYS_PER_AU / (2 * stepDays);
        x += scale * (after.getX() - before.getX());
        y += scale * (after.getY() - before.getY());
        z += scale * (after.getZ() - before.getZ());
        return frame.equatorial(atan2d(y, x), atan2d(z, Math.hypot(x, y)), distance);
    }

    public DailyEvents events(Location location, LocalDate date, Planet planet) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(date, "date");
        requireTarget(planet);
        return CrossingSearch.day(date, location.getZone(),
                Collections.singletonMap(DailyEvents.Threshold.HORIZON, instant -> {
                    SkyFrame frame = new SkyFrame(instant);
                    return coordinates(planet, frame).horizontal(frame, location).altitudeDegrees + 0.583;
                }), instant -> {
                    SkyFrame frame = new SkyFrame(instant);
                    // Sine crosses upward at upper transit and downward at lower transit.
                    return sind(rev(coordinates(planet, frame).hourAngleDegrees(frame, location)));
                });
    }

    public PlanetPosition position(Location location, Instant instant, Planet planet) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(planet, "planet");
        SkyFrame frame = new SkyFrame(instant);
        Equatorial eq = coordinates(planet, frame);
        MathUtils.Horizontal h = eq.horizontal(frame, location);
        return new PlanetPosition(instant, eq.raHours, eq.decDegrees, h.altitudeDegrees,
                h.azimuthDegrees, planet, eq.distance);
    }

    public List<PlanetPosition> sample(Location location, Instant start, Instant end, Duration step, Planet planet) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(planet, "planet");
        return Sampler.sample(start, end, step, t -> position(location, t, planet));
    }
}
