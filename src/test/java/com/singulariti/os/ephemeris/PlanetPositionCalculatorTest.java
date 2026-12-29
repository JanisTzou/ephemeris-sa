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

import com.singulariti.os.ephemeris.domain.DailyEvents;
import com.singulariti.os.ephemeris.domain.DailyEvents.Period;
import com.singulariti.os.ephemeris.domain.Location;
import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.domain.RiseSetStatus;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.Test;

import static com.singulariti.os.ephemeris.domain.DailyEvents.Kind.*;
import static com.singulariti.os.ephemeris.domain.DailyEvents.Threshold.HORIZON;
import static org.junit.Assert.*;

public class PlanetPositionCalculatorTest {
    private final PlanetPositionCalculator calculator = new PlanetPositionCalculator();
    private final Location hassan = new Location(13.0068, 76.0996, ZoneId.of("Asia/Kolkata"));
    private final Location longyearbyen = new Location(78.2232, 15.6469, ZoneId.of("Europe/Oslo"));
    private final LocalDate date = LocalDate.of(2017, 11, 7);

    @Test
    public void normalRiseTransitSet() {
        DailyEvents day = calculator.events(hassan, date, Planet.MARS);
        Period period = day.getPeriods().get(0);
        assertEquals("Location zone", hassan.getZone(), day.getZone());
        assertEquals("Horizon crossings", RiseSetStatus.NORMAL, period.getStatuses().get(HORIZON));
        assertEquals("Only upper meridian passage", Arrays.asList(UPWARD, UPPER_TRANSIT, DOWNWARD),
                period.getEvents().stream().map(DailyEvents.Event::getKind).collect(Collectors.toList()));
    }

    @Test
    public void transitDoesNotChangePolarStates() {
        checkPolar(Planet.MERCURY, date, RiseSetStatus.ALWAYS_BELOW_HORIZON);
        checkPolar(Planet.URANUS, LocalDate.of(2020, 6, 21), RiseSetStatus.ALWAYS_ABOVE_HORIZON);
    }

    private void checkPolar(Planet planet, LocalDate date, RiseSetStatus status) {
        DailyEvents day = calculator.events(longyearbyen, date, planet);
        assertEquals("Polar zone", longyearbyen.getZone(), day.getZone());
        Period period = day.getPeriods().get(0);
        assertEquals("All-day state for " + planet, status, period.getStatuses().get(HORIZON));
        assertEquals("No horizon crossings for " + planet, 1, period.getEvents().size());
        DailyEvents.Event event = period.getEvents().get(0);
        assertEquals("Upper passage for " + planet, UPPER_TRANSIT, event.getKind());
        assertFalse("No transit threshold", event.getThreshold().isPresent());
    }

    @Test
    public void validateInputsEvenOnSkippedDates() {
        Location apia = new Location(-13.8, -171.8, ZoneId.of("Pacific/Apia"));
        LocalDate skip = LocalDate.of(2011, 12, 30);
        assertThrows("location", NullPointerException.class, () -> calculator.events(null, date, Planet.MARS));
        assertThrows("date", NullPointerException.class, () -> calculator.events(hassan, null, Planet.MARS));
        assertThrows("planet", NullPointerException.class, () -> calculator.events(apia, skip, null));
        assertThrows("Earth", IllegalArgumentException.class, () -> calculator.events(apia, skip, Planet.EARTH));
    }
}
