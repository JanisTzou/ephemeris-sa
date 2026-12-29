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

import java.time.Instant;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DateTimeUtilsTest {

    @Test
    public void julianDaysAcrossCalendarBoundaries() {
        String[][] dates = {
                {"2000-02-29", "2000-03-01"}, {"2024-02-29", "2024-03-01"},
                {"2100-02-28", "2100-03-01"}, {"2024-12-31", "2025-01-01"}
        };
        for (String[] pair : dates) {
            Instant start = Instant.parse(pair[0] + "T00:00:00Z");
            Instant end = Instant.parse(pair[1] + "T00:00:00Z");
            assertEquals(pair[0] + " next UTC midnight", DateTimeUtils.julianDate(start) + 1,
                    DateTimeUtils.julianDate(end), 0);
        }
    }
}
