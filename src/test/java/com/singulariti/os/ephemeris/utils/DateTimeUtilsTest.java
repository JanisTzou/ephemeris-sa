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
import com.singulariti.os.ephemeris.domain.Place;
import com.singulariti.os.ephemeris.domain.Pole;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DateTimeUtilsTest {

    @Test
    public void julianDateUsesInstant() {
        Observatory obs = observatory(ZonedDateTime.of(2000, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC")));

        assertEquals(2451545.0, DateTimeUtils.jd(obs), 0.0000001);
    }

    @Test
    public void julianDateIsIndependentOfInputZoneForSameInstant() {
        ZonedDateTime utc = ZonedDateTime.of(2000, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime kolkata = utc.withZoneSameInstant(ZoneId.of("Asia/Kolkata"));

        assertEquals(DateTimeUtils.jd(observatory(utc)), DateTimeUtils.jd(observatory(kolkata)), 0.0000001);
    }

    @Test
    public void observatoryZoneAndDayStartUseObservatoryTimeZone() {
        Observatory obs = observatory(ZonedDateTime.of(2024, 6, 1, 4, 45, 0, 0, ZoneId.of("UTC")));

        assertEquals(ZoneId.of("Asia/Kolkata"), DateTimeUtils.observatoryZone(obs));
        assertEquals(ZonedDateTime.of(2024, 6, 1, 0, 0, 0, 0, ZoneId.of("Asia/Kolkata")), DateTimeUtils.observatoryDayStart(obs));
    }

    @Test
    public void timeAtHourRoundsToNearestSecond() {
        ZonedDateTime dayStart = ZonedDateTime.of(2024, 6, 1, 0, 0, 0, 0, ZoneId.of("UTC"));

        assertEquals(ZonedDateTime.of(2024, 6, 1, 1, 14, 2, 0, ZoneId.of("UTC")), DateTimeUtils.timeAtHour(dayStart, 1.2339));
    }

    @Test
    public void julianDaysAcrossCalendarBoundaries() {
        String[][] dates = {
                {"2000-02-29", "2000-03-01"}, {"2024-02-29", "2024-03-01"},
                {"2100-02-28", "2100-03-01"}, {"2024-12-31", "2025-01-01"}
        };
        for (String[] pair : dates) {
            Instant start = Instant.parse(pair[0] + "T00:00:00Z");
            Instant end = Instant.parse(pair[1] + "T00:00:00Z");
            assertEquals(pair[0] + " next UTC midnight", DateTimeUtils.julianDate(start) + 1,
                    DateTimeUtils.julianDate(end), 0);
        }
    }

    private Observatory observatory(ZonedDateTime time) {
        Place place = new Place("Hassan", 13.0068, Pole.NORTH, 76.0996, Pole.EAST,
                TimeZone.getTimeZone("Asia/Kolkata"), "", "");
        return new Observatory(place, time);
    }
}
