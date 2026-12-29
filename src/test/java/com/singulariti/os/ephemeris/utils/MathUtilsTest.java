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

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MathUtilsTest {

    @Test
    public void angleAndTrigHelpersReturnExpectedValues() {
        assertEquals(10.0, MathUtils.rev(370.0), 0.0000001);
        assertEquals(350.0, MathUtils.rev(-10.0), 0.0000001);
        assertEquals(0.5, MathUtils.sind(30.0), 0.0000001);
        assertEquals(0.5, MathUtils.cosd(60.0), 0.0000001);
        assertEquals(30.0, MathUtils.asind(0.5), 0.0000001);
        assertEquals("Second quadrant", 135.0, MathUtils.rev(MathUtils.atan2d(1.0, -1.0)), 0.0000001);
    }
}
