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

import com.singulariti.os.ephemeris.domain.Observatory;
import com.singulariti.os.ephemeris.domain.Place;
import com.singulariti.os.ephemeris.domain.Pole;
import com.singulariti.os.ephemeris.domain.RiseSetStatus;
import com.singulariti.os.ephemeris.domain.RiseSetTimes;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SunPositionCalculatorTest {

    private final SunPositionCalculator calculator = new SunPositionCalculator();

    @Test
    public void sunEventsAreReturnedInObservatoryZone() {
        ZoneId inputZone = ZoneId.of("UTC");
        ZonedDateTime time = ZonedDateTime.of(2017, 11, 7, 0, 0, 0, 0, inputZone);
        Observatory obs = observatory(time);

        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.NORMAL, horizon.getStatus());
        assertNotNull(horizon.getRise());
        assertNotNull(horizon.getSet());
        assertEquals(ZoneId.of("Asia/Kolkata"), horizon.getRise().getZone());
        assertEquals(ZoneId.of("Asia/Kolkata"), horizon.getSet().getZone());
        assertTrue(horizon.getRise().isBefore(horizon.getSet()));
        assertEquals(RiseSetStatus.NORMAL, civil.getStatus());
        assertEquals(RiseSetStatus.NORMAL, nautical.getStatus());
        assertEquals(RiseSetStatus.NORMAL, astronomical.getStatus());
        assertNotNull(civil.getRise());
        assertNotNull(civil.getSet());
        assertNotNull(nautical.getRise());
        assertNotNull(nautical.getSet());
        assertNotNull(astronomical.getRise());
        assertNotNull(astronomical.getSet());
    }

    @Test
    public void sunPositionReportsPolarDayWithoutRiseOrSet() {
        ZonedDateTime time = ZonedDateTime.of(2020, 6, 21, 12, 0, 0, 0, ZoneId.of("UTC"));
        Observatory obs = longyearbyenObservatory(time);

        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);

        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, horizon.getStatus());
        assertNull(horizon.getRise());
        assertNull(horizon.getSet());
    }

    @Test
    public void newYorkEquinoxMatchesReferenceTimesWithinTwoMinutes() {
        Observatory obs = observatory(
                "New York", 40.7128, Pole.NORTH, 74.0060, Pole.WEST, "America/New_York",
                ZonedDateTime.of(2024, 3, 20, 12, 0, 0, 0, ZoneId.of("UTC")));
        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.NORMAL, horizon.getStatus());
        assertEquals(RiseSetStatus.NORMAL, civil.getStatus());
        assertEquals(RiseSetStatus.NORMAL, nautical.getStatus());
        assertEquals(RiseSetStatus.NORMAL, astronomical.getStatus());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 6, 56, 40, 0, ZoneId.of("America/New_York")), horizon.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 19, 9, 52, 0, ZoneId.of("America/New_York")), horizon.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 6, 30, 46, 0, ZoneId.of("America/New_York")), civil.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 19, 35, 47, 0, ZoneId.of("America/New_York")), civil.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 5, 58, 46, 0, ZoneId.of("America/New_York")), nautical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 20, 7, 47, 0, ZoneId.of("America/New_York")), nautical.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 5, 26, 10, 0, ZoneId.of("America/New_York")), astronomical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 20, 40, 23, 0, ZoneId.of("America/New_York")), astronomical.getSet());
    }

    @Test
    public void singaporeEquinoxMatchesReferenceTimesWithinTwoMinutes() {
        Observatory obs = observatory(
                "Singapore", 1.3521, Pole.NORTH, 103.8198, Pole.EAST, "Asia/Singapore",
                ZonedDateTime.of(2024, 3, 20, 12, 0, 0, 0, ZoneId.of("UTC")));
        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.NORMAL, horizon.getStatus());
        assertEquals(RiseSetStatus.NORMAL, civil.getStatus());
        assertEquals(RiseSetStatus.NORMAL, nautical.getStatus());
        assertEquals(RiseSetStatus.NORMAL, astronomical.getStatus());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 7, 7, 42, 0, ZoneId.of("Asia/Singapore")), horizon.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 19, 16, 31, 0, ZoneId.of("Asia/Singapore")), horizon.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 6, 48, 6, 0, ZoneId.of("Asia/Singapore")), civil.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 19, 36, 7, 0, ZoneId.of("Asia/Singapore")), civil.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 6, 24, 6, 0, ZoneId.of("Asia/Singapore")), nautical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 20, 0, 8, 0, ZoneId.of("Asia/Singapore")), nautical.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 6, 0, 5, 0, ZoneId.of("Asia/Singapore")), astronomical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 3, 20, 20, 24, 8, 0, ZoneId.of("Asia/Singapore")), astronomical.getSet());
    }

    @Test
    public void seattleSummerSolsticeMatchesReferenceTimesWithinTwoMinutes() {
        Observatory obs = observatory(
                "Seattle", 47.6062, Pole.NORTH, 122.3321, Pole.WEST, "America/Los_Angeles",
                ZonedDateTime.of(2024, 6, 21, 12, 0, 0, 0, ZoneId.of("UTC")));
        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.NORMAL, horizon.getStatus());
        assertEquals(RiseSetStatus.NORMAL, civil.getStatus());
        assertEquals(RiseSetStatus.NORMAL, nautical.getStatus());
        assertEquals(RiseSetStatus.NORMAL, astronomical.getStatus());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 5, 9, 49, 0, ZoneId.of("America/Los_Angeles")), horizon.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 21, 12, 50, 0, ZoneId.of("America/Los_Angeles")), horizon.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 4, 31, 2, 0, ZoneId.of("America/Los_Angeles")), civil.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 21, 51, 36, 0, ZoneId.of("America/Los_Angeles")), civil.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 3, 34, 36, 0, ZoneId.of("America/Los_Angeles")), nautical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 22, 48, 2, 0, ZoneId.of("America/Los_Angeles")), nautical.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 2, 3, 25, 0, ZoneId.of("America/Los_Angeles")), astronomical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 22, 0, 19, 14, 0, ZoneId.of("America/Los_Angeles")), astronomical.getSet());
    }

    @Test
    public void stockholmSolsticeKeepsCivilTwilightButNoNauticalOrAstronomicalNight() {
        Observatory obs = observatory(
                "Stockholm", 59.3293, Pole.NORTH, 18.0686, Pole.EAST, "Europe/Stockholm",
                ZonedDateTime.of(2024, 6, 21, 12, 0, 0, 0, ZoneId.of("UTC")));
        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.NORMAL, horizon.getStatus());
        assertEquals(RiseSetStatus.NORMAL, civil.getStatus());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 1, 59, 15, 0, ZoneId.of("Europe/Stockholm")), civil.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 6, 21, 23, 40, 1, 0, ZoneId.of("Europe/Stockholm")), civil.getSet());
        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, nautical.getStatus());
        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, astronomical.getStatus());
        assertNull(nautical.getRise());
        assertNull(nautical.getSet());
        assertNull(astronomical.getRise());
        assertNull(astronomical.getSet());
    }

    @Test
    public void longyearbyenSummerHasNoNightAtAnyTwilightThreshold() {
        Observatory obs = observatory(
                "Longyearbyen", 78.2232, Pole.NORTH, 15.6469, Pole.EAST, "Europe/Oslo",
                ZonedDateTime.of(2024, 6, 21, 12, 0, 0, 0, ZoneId.of("UTC")));
        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, horizon.getStatus());
        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, civil.getStatus());
        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, nautical.getStatus());
        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, astronomical.getStatus());
        assertNull(horizon.getRise());
        assertNull(horizon.getSet());
        assertNull(civil.getRise());
        assertNull(civil.getSet());
        assertNull(nautical.getRise());
        assertNull(nautical.getSet());
        assertNull(astronomical.getRise());
        assertNull(astronomical.getSet());
    }

    @Test
    public void longyearbyenWinterHasNoSunriseOrCivilTwilightButDeeperTwilightStillOccurs() {
        Observatory obs = observatory(
                "Longyearbyen", 78.2232, Pole.NORTH, 15.6469, Pole.EAST, "Europe/Oslo",
                ZonedDateTime.of(2024, 12, 21, 12, 0, 0, 0, ZoneId.of("UTC")));
        RiseSetTimes horizon = calculator.sunrise(obs, -0.833);
        RiseSetTimes civil = calculator.sunrise(obs, -6);
        RiseSetTimes nautical = calculator.sunrise(obs, -12);
        RiseSetTimes astronomical = calculator.sunrise(obs, -18);

        assertEquals(RiseSetStatus.ALWAYS_BELOW_HORIZON, horizon.getStatus());
        assertEquals(RiseSetStatus.ALWAYS_BELOW_HORIZON, civil.getStatus());
        assertNull(horizon.getRise());
        assertNull(horizon.getSet());
        assertNull(civil.getRise());
        assertNull(civil.getSet());

        assertEquals(RiseSetStatus.NORMAL, nautical.getStatus());
        assertEquals(RiseSetStatus.NORMAL, astronomical.getStatus());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 12, 21, 10, 58, 24, 0, ZoneId.of("Europe/Oslo")), nautical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 12, 21, 12, 52, 59, 0, ZoneId.of("Europe/Oslo")), nautical.getSet());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 12, 21, 7, 37, 19, 0, ZoneId.of("Europe/Oslo")), astronomical.getRise());
        assertWithinTwoMinutes(ZonedDateTime.of(2024, 12, 21, 16, 14, 5, 0, ZoneId.of("Europe/Oslo")), astronomical.getSet());
    }

    private Observatory observatory(ZonedDateTime time) {
        return observatory("Hassan", 13.0068, Pole.NORTH, 76.0996, Pole.EAST, "Asia/Kolkata", time);
    }

    private Observatory longyearbyenObservatory(ZonedDateTime time) {
        return observatory("Longyearbyen", 78.2232, Pole.NORTH, 15.6469, Pole.EAST, "Europe/Oslo", time);
    }

    private Observatory observatory(String name, double latitude, Pole latitudePole, double longitude, Pole longitudePole,
            String zoneId, ZonedDateTime time) {
        Place place = new Place(name, latitude, latitudePole, longitude, longitudePole,
                TimeZone.getTimeZone(zoneId), "", "");
        return new Observatory(place, time);
    }

    private void assertWithinTwoMinutes(ZonedDateTime expected, ZonedDateTime actual) {
        assertNotNull(actual);
        long deltaSeconds = Math.abs(Duration.between(expected, actual).getSeconds());
        assertTrue("Expected " + actual + " to be within 120 seconds of " + expected + " but was " + deltaSeconds,
                deltaSeconds <= 120);
    }
}
