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
import com.singulariti.os.ephemeris.domain.RiseSetStatus;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.Test;

import static com.singulariti.os.ephemeris.domain.DailyEvents.Threshold.*;
import static org.junit.Assert.*;

public class SunPositionCalculatorTest {
    private final SunPositionCalculator calculator = new SunPositionCalculator();
    private final Location casey = new Location(-66.283333, 110.533333, ZoneId.of("Antarctica/Casey"));
    private final LocalDate date = LocalDate.of(2010, 3, 4);

    @Test
    public void reentryRecomputesNauticalStateWithoutRequestingNextDate() {
        DailyEvents day = calculator.events(casey, date);
        Period first = day.getPeriods().get(0);
        Period second = day.getPeriods().get(1);
        assertTrue("First period starts above nautical", first.getInitiallyAbove().get(NAUTICAL));
        assertEquals("Two crossings leave Sun above nautical",
                2, first.getEvents().stream().filter(e -> e.getThreshold().get() == NAUTICAL).count());
        assertFalse("Nautical dusk belongs to excluded interval", second.getInitiallyAbove().get(NAUTICAL));
        assertTrue("Reentry stays below nautical", second.getEvents().isEmpty());
        assertEquals(RiseSetStatus.ALWAYS_BELOW, second.getStatuses().get(HORIZON));
        assertEquals(RiseSetStatus.ALWAYS_ABOVE, second.getStatuses().get(ASTRONOMICAL));
    }

    @Test
    public void dailyResultsCannotBeChanged() {
        DailyEvents day = calculator.events(casey, date);
        Period p = day.getPeriods().get(0);
        assertThrows("periods", UnsupportedOperationException.class, day.getPeriods()::clear);
        assertThrows("events", UnsupportedOperationException.class, p.getEvents()::clear);
        assertThrows("statuses", UnsupportedOperationException.class, p.getStatuses()::clear);
        assertThrows("initial states", UnsupportedOperationException.class, p.getInitiallyAbove()::clear);
    }

    @Test
    public void inputsRequired() {
        assertThrows("location", NullPointerException.class, () -> calculator.events(null, date));
        assertThrows("date", NullPointerException.class, () -> calculator.events(casey, null));
    }
}
