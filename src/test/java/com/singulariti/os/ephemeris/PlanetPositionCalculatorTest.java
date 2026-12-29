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
import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.PlanetPositionCalculator.PlanetEvents;
import com.singulariti.os.ephemeris.domain.Pole;
import com.singulariti.os.ephemeris.domain.RiseSetStatus;
import com.singulariti.os.ephemeris.utils.PlanetCatalog;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PlanetPositionCalculatorTest {

    private final PlanetPositionCalculator calculator = new PlanetPositionCalculator();
    private final Planet mars = PlanetCatalog.byName("Mars");
    private final Planet mercury = PlanetCatalog.byName("Mercury");
    private final Planet uranus = PlanetCatalog.byName("Uranus");

    @Test
    public void normalRiseTransitSet() {
        ZonedDateTime time = ZonedDateTime.of(2017, 11, 7, 0, 0, 0, 0, ZoneId.of("UTC"));
        Observatory obs = hassanObservatory(time);

        PlanetEvents position = calculator.events(mars, obs);

        assertEquals(RiseSetStatus.NORMAL, position.getStatus());
        assertNotNull(position.getRise());
        assertNotNull(position.transit);
        assertNotNull(position.getSet());
        assertEquals(ZoneId.of("Asia/Kolkata"), position.getRise().getZone());
        assertEquals(ZoneId.of("Asia/Kolkata"), position.transit.getZone());
        assertEquals(ZoneId.of("Asia/Kolkata"), position.getSet().getZone());
        assertTrue(position.getRise().isBefore(position.transit));
        assertTrue(position.transit.isBefore(position.getSet()));
    }

    @Test
    public void planetPositionReportsAlwaysBelowHorizonWithoutRiseOrSet() {
        ZonedDateTime time = ZonedDateTime.of(2017, 11, 7, 0, 0, 0, 0, ZoneId.of("UTC"));
        Observatory obs = longyearbyenObservatory(time);

        PlanetEvents position = calculator.events(mercury, obs);

        assertEquals(RiseSetStatus.ALWAYS_BELOW_HORIZON, position.getStatus());
        assertNull(position.getRise());
        assertNotNull(position.transit);
        assertNull(position.getSet());
        assertEquals(ZoneId.of("Europe/Oslo"), position.transit.getZone());
    }

    @Test
    public void planetPositionReportsAlwaysAboveHorizonWithoutRiseOrSet() {
        ZonedDateTime time = ZonedDateTime.of(2020, 6, 21, 12, 0, 0, 0, ZoneId.of("UTC"));
        Observatory obs = longyearbyenObservatory(time);

        PlanetEvents position = calculator.events(uranus, obs);

        assertEquals(RiseSetStatus.ALWAYS_ABOVE_HORIZON, position.getStatus());
        assertNull(position.getRise());
        assertNotNull(position.transit);
        assertNull(position.getSet());
        assertEquals(ZoneId.of("Europe/Oslo"), position.transit.getZone());
    }

    private Observatory hassanObservatory(ZonedDateTime time) {
        Place place = new Place("Hassan", 13.0068, Pole.NORTH, 76.0996, Pole.EAST,
                TimeZone.getTimeZone("Asia/Kolkata"), "", "");
        return new Observatory(place, time);
    }

    private Observatory longyearbyenObservatory(ZonedDateTime time) {
        Place place = new Place("Longyearbyen", 78.2232, Pole.NORTH, 15.6469, Pole.EAST,
                TimeZone.getTimeZone("Europe/Oslo"), "", "");
        return new Observatory(place, time);
    }
}
