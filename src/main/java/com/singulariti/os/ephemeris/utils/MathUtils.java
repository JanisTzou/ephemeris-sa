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

import java.util.OptionalDouble;

/**
 *
 * @author John
 */
public class MathUtils {

    private MathUtils() {
    }

    public static double rev(double angle) {
        double value = angle % 360;
        if (value < 0) value += 360;
        return value == 360 || value == 0 ? 0 : value;
    }

    public static double sind(double angle) {
        return Math.sin((angle * Math.PI) / 180.0);
    }

    public static double cosd(double angle) {
        return Math.cos((angle * Math.PI) / 180.0);
    }

    public static double asind(double c) {
        return (180.0 / Math.PI) * Math.asin(c);
    }

    public static double atan2d(double y, double x) {
        return Math.toDegrees(Math.atan2(y, x));
    }

    public static final class Horizontal {
        public final double altitudeDegrees;
        public final OptionalDouble azimuthDegrees;

        private Horizontal(double altitudeDegrees, OptionalDouble azimuthDegrees) {
            this.altitudeDegrees = altitudeDegrees;
            this.azimuthDegrees = azimuthDegrees;
        }
    }

    public static Horizontal horizontal(double hourAngleDegrees, double declination, double latitude) {
        double x = cosd(hourAngleDegrees) * cosd(declination);
        double east = -sind(hourAngleDegrees) * cosd(declination);
        double z = sind(declination);
        double north = z * cosd(latitude) - x * sind(latitude);
        double up = x * cosd(latitude) + z * sind(latitude);
        double radius = Math.hypot(north, east);
        OptionalDouble azimuth = Math.abs(latitude) == 90 || radius < 1e-15
                ? OptionalDouble.empty() : OptionalDouble.of(rev(atan2d(east, north)));
        return new Horizontal(atan2d(up, radius), azimuth);
    }
}
