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

import static com.singulariti.os.ephemeris.domain.DailyEvents.Threshold.HORIZON;
import static org.junit.Assert.*;

public class MoonPositionCalculatorTest {
    private final MoonPositionCalculator calculator = new MoonPositionCalculator();
    private final Location site = new Location(13.0068, 76.0996, ZoneId.of("Asia/Kolkata"));
    private final LocalDate date = LocalDate.of(2017, 11, 7);

    @Test
    public void usesLocationZoneForEvents() {
        DailyEvents day = calculator.events(site, date);
        assertEquals("Hassan zone", site.getZone(), day.getZone());
        Period period = day.getPeriods().get(0);
        assertEquals("Both crossing directions", RiseSetStatus.NORMAL, period.getStatuses().get(HORIZON));
        assertEquals("Hassan crossing count", 2, period.getEvents().size());
        for (DailyEvents.Event event : period.getEvents()) {
            assertEquals("Hassan local date", date, event.getInstant().atZone(day.getZone()).toLocalDate());
        }
    }

    @Test
    public void inputsRequired() {
        assertThrows("location", NullPointerException.class, () -> calculator.events(null, date));
        assertThrows("date", NullPointerException.class, () -> calculator.events(site, null));
    }
}
