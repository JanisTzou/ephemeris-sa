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

import com.singulariti.os.ephemeris.domain.Planet;
import java.util.EnumMap;

final class OrbitalElements {
    private static final EnumMap<Planet, OrbitalElements> ELEMENTS = new EnumMap<>(Planet.class);

    static final OrbitalElements EARTH;

    // L, a, e, i, node, perihelion. Periodic rows follow Simon et al. (1994), Table 6.
    static {
        ELEMENTS.put(Planet.MERCURY, new OrbitalElements(new double[][] {
                {252.250906, 149474.0722491, 0.00030397, 0.000000018},
                {0.387098310, 0.0, 0.0, 0.0},
                {0.20563175, 0.000020406, -0.0000000284, -0.00000000017},
                {7.004986, 0.0018215, -0.00001809, 0.000000053},
                {48.330893, 1.1861890, 0.00017587, 0.000000211},
                {77.456119, 1.5564775, 0.00029589, 0.000000056}
        }, new int[][] {
                {69613, 4, -29, 3086, 21, -342},
                {75645, -13, -1, 15746, -95, 136},
                {88306, 11, 9, 69613, -157, -23},
                {59899, -9, 6, 59899, 41, 62},
                {15746, -9, -6, 75645, -5, 66},
                {71087, -3, 5, 88306, 42, -52},
                {142173, -1, 4, 12661, 23, -33},
                {3086, 4, 0, 2658, 30, 17}
        }));
        ELEMENTS.put(Planet.VENUS, new OrbitalElements(new double[][] {
                {181.979801, 58519.2130302, 0.00031060, 0.000000015},
                {0.723329820, 0.0, 0.0, 0.0},
                {0.00677188, -0.000047766, 0.0000000975, 0.00000000044},
                {3.394662, 0.0010037, -0.00000088, -0.000000007},
                {76.679920, 0.9011190, 0.00040665, -0.000000080},
                {131.563707, 1.4022188, -0.00107337, -0.000005315}
        }, new int[][] {
                {21863, -156, -48, 21863, -160, 524},
                {32794, 59, -125, 32794, -313, -149},
                {26934, -42, -26, 10931, -235, -35},
                {10931, 6, -37, 73, 60, 117},
                {26250, 19, 18, 4387, -74, 151},
                {43725, -20, -13, 26934, -76, 122},
                {53867, -10, -20, 1473, -27, -71},
                {28939, -12, -2, 2157, 34, -62}
        }));
        EARTH = new OrbitalElements(new double[][] {
                {100.466449, 36000.7698231, 0.00030368, 0.000000021},
                {1.000001018, 0.0, 0.0, 0.0},
                {0.01670862, -0.000042037, -0.0000001236, 0.00000000004},
                {0.0, 0.0, 0.0, 0.0},
                {0.0, 0.0, 0.0, 0.0},
                {102.937348, 1.7195269, 0.00045962, 0.000000499}
        }, new int[][] {
                {16002, 64, -150, 10, -325, -105},
                {21863, -152, -46, 16002, -322, -137},
                {32004, 62, 68, 21863, -79, 258},
                {10931, -8, 54, 10931, 232, 35},
                {14529, 32, 14, 1473, -52, -116},
                {16368, -41, 24, 32004, 97, -88},
                {15318, 19, -28, 4387, 55, -112},
                {32794, -11, 22, 73, -41, -80}
        });
        ELEMENTS.put(Planet.MARS, new OrbitalElements(new double[][] {
                {355.433275, 19141.6964746, 0.00031097, 0.000000015},
                {1.523679342, 0.0, 0.0, 0.0},
                {0.09340062, 0.000090483, -0.0000000806, -0.00000000035},
                {1.849726, -0.0006010, 0.00001276, -0.000000006},
                {49.558093, 0.7720923, 0.00001605, 0.000002325},
                {336.060234, 1.8410331, 0.00013515, 0.000000318}
        }, new int[][] {
                {6345, 124, -621, 10, 2268, 854},
                {7818, 621, 532, 6345, -979, -205},
                {15636, -145, -694, 7818, 802, -936},
                {7077, 208, -20, 1107, 602, -240},
                {8184, 54, 192, 15636, -668, 140},
                {14163, -57, -94, 7077, -33, -341},
                {1107, 30, 71, 8184, 345, -97},
                {4872, 15, -73, 532, 201, -232},
                {0, 0, 0, 10, -55, 536}
        }));
        ELEMENTS.put(Planet.JUPITER, new OrbitalElements(new double[][] {
                {34.351484, 3036.3027889, 0.00022374, 0.000000025},
                {5.202603191, 0.0000001913, 0.0, 0.0},
                {0.04849485, 0.000163244, -0.0000004719, -0.00000000197},
                {1.303270, -0.0054966, 0.00000465, -0.000000004},
                {100.464441, 1.0209550, 0.00040117, 0.000000569},
                {14.331309, 1.6126668, 0.00103127, -0.000004569}
        }, new int[][] {
                {1760, -23437, -14614, 19, 7610, -56980},
                {1454, -2634, -19828, 1760, -4997, 8016},
                {1167, 6601, -5869, 1454, -7689, 1012},
                {880, 6259, 1881, 287, -5841, 1448},
                {287, -1507, -4372, 1167, -2617, -3024},
                {2640, -1821, -2255, 880, 1115, -3710},
                {19, 2620, 782, 574, -748, 318},
                {2047, -2115, 930, 2640, -607, 503},
                {1454, -1489, 913, 19, 6074, 3767},
                {0, 0, 0, 1454, 354, 577}
        }));
        ELEMENTS.put(Planet.SATURN, new OrbitalElements(new double[][] {
                {50.077471, 1223.5110141, 0.00051952, -0.000000003},
                {9.554909596, -0.0000021389, 0.0, 0.0},
                {0.05550862, -0.000346818, -0.0000006456, 0.00000000338},
                {2.488878, -0.0037363, -0.00001516, 0.000000089},
                {113.665524, 0.8770979, -0.00012067, -0.000002380},
                {93.056787, 1.9637694, 0.00083757, 0.000004899}
        }, new int[][] {
                {574, 62911, 139737, 19, -18549, 138606},
                {0, -119919, 0, 574, 30125, -13478},
                {880, 79336, 24667, 287, 20012, -4964},
                {287, 17814, 51123, 306, -730, 1441},
                {19, -24241, -5102, 1760, 824, -1319},
                {1760, 12068, 7429, 12, 23, -1482},
                {1167, 8306, -4095, 31, 1289, 427},
                {306, -4893, -1976, 38, -352, 1236},
                {574, 8902, -9566, 19, -14767, -9167},
                {0, 0, 0, 574, -2062, -1918}
        }));
        ELEMENTS.put(Planet.URANUS, new OrbitalElements(new double[][] {
                {314.055005, 429.8640561, 0.00030434, 0.000000026},
                {19.218446062, -0.0000000372, 0.00000000098, 0.0},
                {0.0463812221, -0.00002729293, 0.000000078913, 0.0000000002447},
                {0.773196, 0.0007744, 0.00003749, -0.000000092},
                {74.005947, 0.5211258, 0.00133982, 0.000018516},
                {173.005159, 1.4863784, 0.00021450, 0.000000433}
        }, new int[][] {
                {204, 389061, -138081, 4, -135245, 71234},
                {0, -262125, 0, 204, -14594, -41116},
                {177, -44088, 37205, 177, 4197, 5334},
                {1265, 8387, -49039, 8, -4030, -4935},
                {4, -22976, -41901, 31, -5630, -1848},
                {385, -2093, -33872, 200, -2898, 66},
                {200, -615, -27037, 1265, 2540, 434},
                {208, -9720, -12474, 102, -306, -1748},
                {204, 6633, 18797, 4, 2939, 3780},
                {0, 0, 0, 204, 1986, -701}
        }));
        ELEMENTS.put(Planet.NEPTUNE, new OrbitalElements(new double[][] {
                {304.348665, 219.8833092, 0.00030926, 0.000000018},
                {30.110386869, -0.0000001663, 0.00000000069, 0.0},
                {0.0094557470, 0.00000603263, 0.0, -0.0000000000483},
                {1.769952, -0.0093082, -0.00000708, 0.000000028},
                {131.784057, 1.1022057, 0.00026006, -0.000000636},
                {48.123691, 1.4262677, 0.00037918, -0.000000003}
        }, new int[][] {
                {0, -412235, 0, 4, 89948, -47645},
                {102, -157046, 28492, 102, 2103, 11647},
                {106, -31430, 133236, 106, 8963, 2166},
                {4, 37817, 69654, 8, 2695, 3194},
                {98, -9740, 52322, 98, 3682, 679},
                {1367, -13, -49577, 1367, 1648, 0},
                {487, -7449, -26430, 487, 866, -244},
                {204, 9644, -3593, 204, -154, -419},
                {0, 0, 0, 4, -1963, -2531},
                {0, 0, 0, 102, -283, 48}
        }));
    }

    private final double[][] mean;
    private final int[][] terms;

    private OrbitalElements(double[][] mean, int[][] terms) {
        this.mean = mean;
        this.terms = terms;
    }

    static OrbitalElements of(Planet planet) {
        return ELEMENTS.get(planet);
    }

    double nodeDegrees(double centuries) {
        return mean(4, centuries);
    }

    double inclinationDegrees(double centuries) {
        return mean(3, centuries);
    }

    double eccentricity(double centuries) {
        return mean(2, centuries);
    }

    double perihelionDegrees(double centuries) {
        return mean(5, centuries);
    }

    private double mean(int index, double centuries) {
        double[] c = mean[index];
        return c[0] + centuries * (c[1] + centuries * (c[2] + centuries * c[3]));
    }

    double longitudeDegrees(double centuries) {
        return mean(0, centuries) + Math.toDegrees(perturbation(3, centuries / 10));
    }

    double axisAu(double centuries) {
        return mean(1, centuries) + perturbation(0, centuries / 10);
    }

    private double perturbation(int column, double millennia) {
        double angle = 0.35953620 * millennia;
        double sum = 0;
        for (int i = 0; i < terms.length; i++) {
            int[] row = terms[i];
            double arg = row[column] * angle;
            double term = row[column + 1] * Math.cos(arg) + row[column + 2] * Math.sin(arg);
            sum += i < 8 ? term : term * millennia;
        }
        return sum * 1e-7;
    }
}
