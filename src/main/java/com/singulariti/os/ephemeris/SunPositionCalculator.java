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

import com.singulariti.os.ephemeris.domain.Location;
import com.singulariti.os.ephemeris.domain.Coord3D;
import com.singulariti.os.ephemeris.domain.DailyEvents;
import com.singulariti.os.ephemeris.domain.DailyEvents.Threshold;
import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.domain.SunPosition;
import com.singulariti.os.ephemeris.utils.MathUtils;
import static com.singulariti.os.ephemeris.utils.MathUtils.cosd;
import static com.singulariti.os.ephemeris.utils.MathUtils.rev;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author John
 */
public class SunPositionCalculator {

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

    public DailyEvents events(Location location, LocalDate date) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(date, "date");
        Map<Threshold, ToDoubleFunction<Instant>> functions = new EnumMap<>(Threshold.class);
        functions.put(Threshold.HORIZON, t -> altitude(location, t) + 50.0 / 60);
        functions.put(Threshold.CIVIL, t -> altitude(location, t) + 6);
        functions.put(Threshold.NAUTICAL, t -> altitude(location, t) + 12);
        functions.put(Threshold.ASTRONOMICAL, t -> altitude(location, t) + 18);
        return CrossingSearch.day(date, location.getZone(), functions);
    }

    private static double altitude(Location location, Instant t) {
        SkyFrame frame = new SkyFrame(t);
        return coordinates(frame).horizontal(frame, location).altitudeDegrees;
    }

    public SunPosition position(Location location, Instant instant) {
        Objects.requireNonNull(location, "location");
        SkyFrame frame = new SkyFrame(instant);
        Equatorial eq = coordinates(frame);
        MathUtils.Horizontal h = eq.horizontal(frame, location);
        return new SunPosition(instant, eq.raHours, eq.decDegrees, h.altitudeDegrees,
                h.azimuthDegrees, eq.distance);
    }

    public List<SunPosition> sample(Location location, Instant start, Instant end, Duration step) {
        Objects.requireNonNull(location, "location");
        return Sampler.sample(start, end, step, t -> position(location, t));
    }
}
