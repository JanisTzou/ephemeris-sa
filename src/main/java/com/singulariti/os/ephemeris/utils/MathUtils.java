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

import com.singulariti.os.ephemeris.domain.Observatory;
import java.util.OptionalDouble;
import static com.singulariti.os.ephemeris.utils.DateTimeUtils.local_sidereal;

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

    public static double tand(double angle) {
        return Math.tan((angle * Math.PI) / 180.0);
    }

    public static double asind(double c) {
        return (180.0 / Math.PI) * Math.asin(c);
    }

    public static double acosd(double c) {
        return (180.0 / Math.PI) * Math.acos(c);
    }

    public static double atan2d(double y, double x) {
        return Math.toDegrees(Math.atan2(y, x));
    }

    public static int SGN(int x) {
        return (x < 0) ? -1 : +1;
    }

    public static int intr(double num) {
        int n = (int) Math.floor(Math.abs(num));
        if (num < 0) {
            n = n * -1;
        }
        return n;
    }

    public static float numFloat(String num) {
        return Float.valueOf(num);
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

    public static double[] radtoaa(double ra, double dec, Observatory obs) {
        Horizontal h = horizontal(15 * (local_sidereal(obs) - ra), dec, obs.getLatitude());
        return new double[]{h.altitudeDegrees, h.azimuthDegrees.orElse(Double.NaN)};
    }

    public static double[] aatorad(double alt, double az, Observatory obs) {
        double lst = local_sidereal(obs);
        double lat = obs.getLatitude();
        double j = MathUtils.sind(alt) * MathUtils.sind(lat) + MathUtils.cosd(alt) * MathUtils.cosd(lat) * MathUtils.cosd(az);
        double dec = MathUtils.asind(j);
        j = (MathUtils.sind(alt) - MathUtils.sind(lat) * MathUtils.sind(dec)) / (MathUtils.cosd(lat) * MathUtils.cosd(dec));
        double s = MathUtils.acosd(j);
        j = MathUtils.sind(az);

        if (j > 0) {
            s = 360 - s;
        }

        double ra = lst - s / 15;
        if (ra < 0) {
            ra += 24;
        }

        if (ra >= 24) {
            ra -= 24;
        }

        return new double[]{ra, dec};
    }

}
