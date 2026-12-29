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
import com.singulariti.os.ephemeris.domain.Star;
import com.singulariti.os.ephemeris.domain.StarPosition;
import com.singulariti.os.ephemeris.utils.DateTimeUtils;
import com.singulariti.os.ephemeris.utils.MathUtils;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class StarPositionCalculator {

    public StarPosition position(Location location, Instant instant, Star star) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(star, "star");
        double hours = DateTimeUtils.localMeanSiderealHours(instant, location.getLongitudeDegrees())
                - star.getRightAscensionHours();
        MathUtils.Horizontal h = MathUtils.horizontal(hours * 15, star.getDeclinationDegrees(),
                location.getLatitudeDegrees());
        return new StarPosition(instant, star, h.altitudeDegrees, h.azimuthDegrees);
    }

    public List<StarPosition> sample(Location location, Instant start, Instant end, Duration step, Star star) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(star, "star");
        return Sampler.sample(start, end, step, t -> position(location, t, star));
    }
}
