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

import com.singulariti.os.ephemeris.domain.Coord3D;
import com.singulariti.os.ephemeris.domain.Observatory;
import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.domain.PlanetPosition;
import com.singulariti.os.ephemeris.domain.RiseSetStatus;
import com.singulariti.os.ephemeris.utils.DateTimeUtils;
import com.singulariti.os.ephemeris.utils.FormatUtils;
import com.singulariti.os.ephemeris.utils.MathUtils;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.singulariti.os.ephemeris.utils.MathUtils.*;

/**
 *
 * @author John
 */
public class PlanetPositionCalculator {

    static Equatorial coordinates(Planet planet, SkyFrame frame) {
        Objects.requireNonNull(planet, "planet");
        if (planet == Planet.EARTH) throw new IllegalArgumentException("Earth is the observer");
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

    public List<PlanetPosition> getEphemeris(Planet planet, Observatory obs, ZonedDateTime startDate, ZonedDateTime endDate, int intervalMinutes) {
        List<PlanetPosition> ephemerides = new ArrayList<>();
        ZonedDateTime currentTime = startDate;
        while (currentTime.isBefore(endDate)) {
            obs.setCurrentTime(currentTime);
            PlanetPosition eph = getPosition(planet, obs);
            ephemerides.add(eph);

            currentTime = currentTime.plusMinutes(intervalMinutes);
        }

        obs.setCurrentTime(endDate);
        PlanetPosition eph = getPosition(planet, obs);
        ephemerides.add(eph);

        return ephemerides;
    }

    public PlanetPosition getPosition(Planet planet, Observatory obs) {
        String siteName = planet.getName();
        SkyFrame frame = new SkyFrame(obs.getCurrentTime().toInstant());
        Equatorial radec = coordinates(planet, frame);
        Horizontal h = horizontal((frame.apparentSiderealHours(-obs.getLongitude()) - radec.raHours) * 15,
                radec.decDegrees, obs.getLatitude());

        String ra = FormatUtils.hmdstring(radec.raHours);
        String dec = FormatUtils.anglestring(radec.decDegrees, false);
        String alt = FormatUtils.anglestring(h.altitudeDegrees, false);
        String az = h.azimuthDegrees.isPresent() ? FormatUtils.anglestring(h.azimuthDegrees.getAsDouble(), false) : null;
        String dist = String.valueOf(Math.round(radec.distance * 1000.0) / 1000.0);

        ZonedDateTime dayStart = DateTimeUtils.observatoryDayStart(obs);
        Observatory obsReset = obs.copy();
        obsReset.setCurrentTime(dayStart.plusHours(12));

        frame = new SkyFrame(obsReset.getCurrentTime().toInstant());
        double lst = frame.apparentSiderealHours(-obs.getLongitude());
        radec = coordinates(planet, frame);

        double dblRa = radec.raHours;
        double dblDec = radec.decDegrees;
        double UTplanet = 12.0 + dblRa - lst;
        if (UTplanet < 0.0) {
            UTplanet += 24.0;
        }

        if (UTplanet > 24.0) {
            UTplanet -= 24.0;
        }

        // refraction correction 0.583
        double cosLHA = (MathUtils.sind(-0.583) - MathUtils.sind(obs.getLatitude()) * MathUtils.sind(dblDec))
                / (MathUtils.cosd(obs.getLatitude()) * MathUtils.cosd(dblDec));

        ZonedDateTime rise = null;
        ZonedDateTime transit = DateTimeUtils.timeAtHour(dayStart, UTplanet);
        ZonedDateTime set = null;
        RiseSetStatus riseSetStatus = RiseSetStatus.NORMAL;

        if (cosLHA > 1.0) {
            riseSetStatus = RiseSetStatus.ALWAYS_BELOW_HORIZON;
        } else if (cosLHA < -1.0) {
            riseSetStatus = RiseSetStatus.ALWAYS_ABOVE_HORIZON;
        } else {
            // Print rise/set times allowing for not today.
            double lha = MathUtils.acosd(cosLHA) / 15.04107;
            rise = DateTimeUtils.timeAtHour(dayStart, UTplanet - lha);
            set = DateTimeUtils.timeAtHour(dayStart, UTplanet + lha);
        }

        PlanetPosition eph = new PlanetPosition();
        eph.setName(siteName);
        eph.setRa(ra);
        eph.setDec(dec);
        eph.setAltitude(alt);
        eph.setAzimuth(az);
        eph.setDistance(dist);
        eph.setRise(rise);
        eph.setTransit(transit);
        eph.setSet(set);
        eph.setRiseSetStatus(riseSetStatus);
        eph.setDate(obs.getCurrentTime());

        return eph;
    }

    public PlanetPosition getPosition(Planet planet, Observatory obs, ZonedDateTime time) {
        obs.setCurrentTime(time);
        return getPosition(planet, obs);
    }

}
