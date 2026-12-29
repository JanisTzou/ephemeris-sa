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

import java.util.Objects;

public final class Star {
    private final String id;
    private final String constellation;
    private final String traditionalName;
    private final double rightAscensionHours;
    private final double declinationDegrees;
    private final double magnitude;
    private final String type;
    private final String spec;

    public Star(String id, String constellation, String traditionalName, double rightAscensionHours,
                double declinationDegrees, double magnitude, String type, String spec) {
        if (!(rightAscensionHours >= 0 && rightAscensionHours < 24)
                || !(Math.abs(declinationDegrees) <= 90) || !Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Invalid star coordinates or magnitude");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.constellation = Objects.requireNonNull(constellation, "constellation");
        this.traditionalName = Objects.requireNonNull(traditionalName, "traditionalName");
        this.rightAscensionHours = rightAscensionHours;
        this.declinationDegrees = declinationDegrees;
        this.magnitude = magnitude;
        this.type = Objects.requireNonNull(type, "type");
        this.spec = Objects.requireNonNull(spec, "spec");
    }

    public String getId() {
        return id;
    }

    public String getConstellation() {
        return constellation;
    }

    public String getTraditionalName() {
        return traditionalName;
    }

    public double getRightAscensionHours() {
        return rightAscensionHours;
    }

    public double getDeclinationDegrees() {
        return declinationDegrees;
    }

    public double getMagnitude() {
        return magnitude;
    }

    public String getType() {
        return type;
    }

    public String getSpec() {
        return spec;
    }
}
