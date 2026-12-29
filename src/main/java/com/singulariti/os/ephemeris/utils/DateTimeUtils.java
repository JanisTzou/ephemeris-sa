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
package com.singulariti.os.ephemeris.utils;

import com.singulariti.os.ephemeris.domain.Observatory;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class DateTimeUtils {
    private DateTimeUtils() {
    }

    public static double julianDate(Instant instant) {
        double seconds = instant.getEpochSecond() + instant.getNano() / 1e9;
        return 2440587.5 + seconds / 86400;
    }

    public static double localMeanSiderealHours(Instant instant, double longitudeDegrees) {
        if (!Double.isFinite(longitudeDegrees) || Math.abs(longitudeDegrees) > 180) {
            throw new IllegalArgumentException("Longitude must be within [-180, 180] degrees");
        }
        long day = Math.floorDiv(instant.getEpochSecond(), 86400L);
        double t = (day + 2440587.5 - 2451545.0) / 36525;
        double degrees = 100.46061837 + t * (36000.770053608 + t * (0.000387933 - t / 38710000.0));
        double seconds = instant.getEpochSecond() - day * 86400 + instant.getNano() / 1e9;
        double greenwich = (degrees % 360 / 15 + 1.00273790935 * seconds / 3600) % 24;
        double hours = (greenwich + (longitudeDegrees == -180 ? 180 : longitudeDegrees) / 15) % 24;
        if (hours < 0) hours += 24;
        return hours == 24 ? 0 : hours;
    }

    public static double jd(Observatory obs) {
        return julianDate(obs.getCurrentTime().toInstant());
    }

    public static double local_sidereal(Observatory obs) {
        return localMeanSiderealHours(obs.getCurrentTime().toInstant(), -obs.getLongitude());
    }

    public static ZoneId observatoryZone(Observatory obs) {
        return obs.getLocation().getTimeZone().toZoneId();
    }

    public static ZonedDateTime observatoryDayStart(Observatory obs) {
        ZoneId zone = observatoryZone(obs);
        return obs.getCurrentTime().withZoneSameInstant(zone).toLocalDate().atStartOfDay(zone);
    }

    public static ZonedDateTime timeAtHour(ZonedDateTime dayStart, double hour) {
        long seconds = Math.round(hour * 3600.0);
        return dayStart.toLocalDateTime().plusSeconds(seconds).atZone(dayStart.getZone());
    }
}
