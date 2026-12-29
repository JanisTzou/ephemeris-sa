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
package com.singulariti.os.ephemeris.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.OptionalDouble;

public final class PlanetPosition extends Position {
    private final Planet planet;
    private final double distanceAu;

    public PlanetPosition(Instant instant, double rightAscensionHours, double declinationDegrees,
                           double altitudeDegrees, OptionalDouble azimuthDegrees,
                           Planet planet, double distanceAu) {
        super(instant, rightAscensionHours, declinationDegrees, altitudeDegrees, azimuthDegrees);
        if (planet == Planet.EARTH) throw new IllegalArgumentException("Earth is the observer");
        this.planet = Objects.requireNonNull(planet, "planet");
        this.distanceAu = distance(distanceAu);
    }

    public Planet getPlanet() {
        return planet;
    }

    public double getDistanceAu() {
        return distanceAu;
    }
}
