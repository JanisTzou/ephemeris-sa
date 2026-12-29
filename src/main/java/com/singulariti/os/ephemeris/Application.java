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
import com.singulariti.os.ephemeris.domain.Location;
import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.domain.Position;
import com.singulariti.os.ephemeris.domain.Star;
import com.singulariti.os.ephemeris.utils.StarCatalog;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

public class Application {
    public static void main(String[] args) {
        Location site = new Location(13.0068, 76.0996, ZoneId.of("Asia/Kolkata"));
        Instant start = Instant.parse("2017-11-06T18:30:00Z");
        LocalDate date = start.atZone(site.getZone()).toLocalDate();
        Instant end = start.plus(Duration.ofHours(1));
        Duration step = Duration.ofMinutes(10);
        Star star = StarCatalog.byIdAndConstellation("a", "cas");

        SunPositionCalculator sun = new SunPositionCalculator();
        print("Sun", sun.sample(site, start, end, step));
        print("Sun", sun.events(site, date));
        PlanetPositionCalculator planets = new PlanetPositionCalculator();
        print("Mars", planets.sample(site, start, end, step, Planet.MARS));
        print("Mars", planets.events(site, date, Planet.MARS));
        MoonPositionCalculator moon = new MoonPositionCalculator();
        print("Moon", moon.sample(site, start, end, step));
        print("Moon", moon.events(site, date));
        print(star.getTraditionalName(), new StarPositionCalculator().sample(site, start, end, step, star));
    }

    private static void print(String body, DailyEvents day) {
        System.out.println(body + "  " + day.getDate() + "  " + day.getZone() + "  " + day.getStatus());
        for (DailyEvents.Period p : day.getPeriods()) {
            System.out.println(p.getStart() + " to " + p.getEnd() + "  initially above " + p.getInitiallyAbove()
                    + "  " + p.getStatuses());
            for (DailyEvents.Event event : p.getEvents()) {
                System.out.println(event.getInstant().atZone(day.getZone()) + "  "
                        + event.getThreshold().map(t -> t + "  ").orElse("") + event.getKind());
            }
        }
    }

    private static void print(String body, List<? extends Position> positions) {
        System.out.println(body + "  UTC  RA (h)  declination (deg)  altitude (deg)  azimuth (deg)");
        for (Position p : positions) {
            String azimuth = p.getAzimuthDegrees().isPresent()
                    ? String.format(Locale.ROOT, "%.4f", p.getAzimuthDegrees().getAsDouble()) : "undefined";
            System.out.printf(Locale.ROOT, "%s  %.6f  %.4f  %.4f  %s%n", p.getInstant(),
                    p.getRightAscensionHours(), p.getDeclinationDegrees(), p.getAltitudeDegrees(), azimuth);
        }
    }
}
