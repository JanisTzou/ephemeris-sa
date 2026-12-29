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
import com.singulariti.os.ephemeris.domain.RiseSetTimes;
import com.singulariti.os.ephemeris.domain.RiseSetStatus;
import com.singulariti.os.ephemeris.domain.SunPosition;
import com.singulariti.os.ephemeris.utils.DateTimeUtils;
import com.singulariti.os.ephemeris.utils.FormatUtils;
import com.singulariti.os.ephemeris.utils.MathUtils;
import static com.singulariti.os.ephemeris.utils.MathUtils.cosd;
import static com.singulariti.os.ephemeris.utils.MathUtils.rev;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author John
 */
public class SunPositionCalculator {

    public SunPositionCalculator() {
    }

    static Equatorial coordinates(SkyFrame frame) {
        Coord3D earth = PlanetPositionCalculator.helios(Planet.EARTH, frame.centuries);
        return PlanetPositionCalculator.radecr(new Coord3D(0, 0, 0), earth, frame);
    }

    static double equationOfTimeMinutes(SkyFrame frame) {
        double T = frame.centuries / 10;
        double T2 = T * T;
        double T3 = T2 * T;
        double T4 = T3 * T;
        double T5 = T4 * T;
        double L0 = rev(280.4664567 + 360007.6982779 * T + 0.03032028 * T2
                + T3 / 49931.0 - T4 / 15299.0 - T5 / 1988000.0);
        double difference = L0 - 0.0057183 - coordinates(frame).raHours * 15
                + frame.nutationLongitude * cosd(frame.obliquity);
        return 4 * Math.IEEEremainder(difference, 360);
    }

    private RiseSetTimes sunrise(Observatory obs, double twilight) {
        Observatory obscopy = obs.copy();
        RiseSetTimes riseset = new RiseSetTimes();
        ZonedDateTime dayStart = DateTimeUtils.observatoryDayStart(obs);
        obscopy.setCurrentTime(dayStart.plusHours(12));
        SkyFrame frame = new SkyFrame(obscopy.getCurrentTime().toInstant());
        double lst = frame.apparentSiderealHours(-obs.getLongitude());
        Equatorial radec = coordinates(frame);
        double UTsun = 12.0 + radec.raHours - lst;
        if (UTsun < 0.0) {
            UTsun += 24.0;
        }

        if (UTsun > 24.0) {
            UTsun -= 24.0;
        }

        double cosLHA = (MathUtils.sind(twilight) - MathUtils.sind(obs.getLatitude()) * MathUtils.sind(radec.decDegrees))
                / (MathUtils.cosd(obs.getLatitude()) * MathUtils.cosd(radec.decDegrees));
        // Check for midnight sun and midday night.
        if (cosLHA > 1.0) {
            riseset.setStatus(RiseSetStatus.ALWAYS_BELOW_HORIZON);
        } else if (cosLHA < -1.0) {
            riseset.setStatus(RiseSetStatus.ALWAYS_ABOVE_HORIZON);
        } else {
            // rise/set times allowing for not today.
            double lha = MathUtils.acosd(cosLHA) / 15.0;
            riseset.setRise(DateTimeUtils.timeAtHour(dayStart, UTsun - lha));
            riseset.setSet(DateTimeUtils.timeAtHour(dayStart, UTsun + lha));
            riseset.setStatus(RiseSetStatus.NORMAL);
        }

        return riseset;
    }

    public List<SunPosition> getEphemeris(Observatory obs, ZonedDateTime startDate, ZonedDateTime endDate,
            int intervalMinutes) {
        List<SunPosition> ephemerides = new ArrayList<>();
        ZonedDateTime currentTime = startDate;
        while (currentTime.isBefore(endDate)) {
            obs.setCurrentTime(currentTime);
            SunPosition eph = getPosition(obs);
            ephemerides.add(eph);

            currentTime = currentTime.plusMinutes(intervalMinutes);
        }

        obs.setCurrentTime(endDate);
        SunPosition eph = getPosition(obs);
        ephemerides.add(eph);

        return ephemerides;
    }

    public SunPosition getPosition(Observatory obs) {
        String siteName = FormatUtils.sitename(obs);

        SkyFrame frame = new SkyFrame(obs.getCurrentTime().toInstant());
        Equatorial radec = coordinates(frame);
        MathUtils.Horizontal h = MathUtils.horizontal((frame.apparentSiderealHours(-obs.getLongitude()) - radec.raHours) * 15,
                radec.decDegrees, obs.getLatitude());

        String ra = FormatUtils.hmdstring(radec.raHours);
        String dec = FormatUtils.anglestring(radec.decDegrees, false);
        String altitude = FormatUtils.anglestring(h.altitudeDegrees, false);
        String azimuth = h.azimuthDegrees.isPresent() ? FormatUtils.anglestring(h.azimuthDegrees.getAsDouble(), true) : null;
        String earthDist = String.valueOf(Math.round(radec.distance * 1000.0) / 1000.0);

        RiseSetTimes riseSetTimes = sunrise(obs, -0.833);
        RiseSetTimes civilRiseSetTimes = sunrise(obs, -6.0);
        RiseSetTimes nauticalRiseSetTimes = sunrise(obs, -12.0);
        RiseSetTimes astronomicalRiseSetTimes = sunrise(obs, -18.0);

        SunPosition eph = new SunPosition();
        eph.setSiteName(siteName);
        eph.setDate(obs.getCurrentTime());
        eph.setRa(ra);
        eph.setDec(dec);
        eph.setAltitude(altitude);
        eph.setAzimuth(azimuth);
        eph.setEarthDistance(earthDist);
        eph.setRiseTime(riseSetTimes.getRise());
        eph.setSetTime(riseSetTimes.getSet());
        eph.setRiseSetStatus(riseSetTimes.getStatus());
        eph.setCivilDawnTime(civilRiseSetTimes.getRise());
        eph.setCivilDuskTime(civilRiseSetTimes.getSet());
        eph.setCivilTwilightStatus(civilRiseSetTimes.getStatus());
        eph.setNauticalDawnTime(nauticalRiseSetTimes.getRise());
        eph.setNauticalDuskTime(nauticalRiseSetTimes.getSet());
        eph.setNauticalTwilightStatus(nauticalRiseSetTimes.getStatus());
        eph.setAstronomicalDawnTime(astronomicalRiseSetTimes.getRise());
        eph.setAstronomicalDuskTime(astronomicalRiseSetTimes.getSet());
        eph.setAstronomicalTwilightStatus(astronomicalRiseSetTimes.getStatus());

        return eph;
    }

    public SunPosition getPosition(Observatory obs, ZonedDateTime time) {
        obs.setCurrentTime(time);
        return getPosition(obs);
    }

}
