package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.Planet;
import com.singulariti.os.ephemeris.utils.StarCatalog;
import java.time.Instant;
import java.util.Locale;
import org.junit.Test;

import static org.junit.Assert.*;

public class NumericAstronomyTest {
    private static final Instant NOON = Instant.parse("2024-03-20T12:00:00Z");

    @Test
    public void targetsAreIndependentOfCallerState() {
        assertThrows("Catalog mutation", UnsupportedOperationException.class, () -> StarCatalog.getStars().clear());
        Planet[] planets = Planet.values();
        planets[0] = null;
        SkyFrame frame = new SkyFrame(NOON);
        Locale original = Locale.getDefault();
        try {
            for (Planet planet : Planet.values()) {
                if (planet == Planet.EARTH) continue;
                Equatorial first = PlanetPositionCalculator.coordinates(planet, frame);
                Locale.setDefault(Locale.forLanguageTag("cs-CZ"));
                Equatorial next = PlanetPositionCalculator.coordinates(planet, new SkyFrame(NOON));
                assertEquals(planet + " RA", first.raHours, next.raHours, 0);
                assertEquals(planet + " declination", first.decDegrees, next.decDegrees, 0);
                assertEquals(planet + " distance", first.distance, next.distance, 0);
                Locale.setDefault(original);
            }
        } finally {
            Locale.setDefault(original);
        }
        assertThrows("Earth cannot observe itself", IllegalArgumentException.class,
                () -> PlanetPositionCalculator.coordinates(Planet.EARTH, frame));
    }

    @Test
    public void eccentricAnomalyConvergesOrThrows() {
        double e = 0.21;
        double anomaly = PlanetPositionCalculator.eccentricAnomaly(1.2, e);
        assertEquals("Kepler residual", 1.2, anomaly - e * Math.sin(anomaly), 1e-12);
        assertThrows("Failed iteration must be bounded", ArithmeticException.class,
                () -> PlanetPositionCalculator.eccentricAnomaly(0, 1));
    }

    @Test
    public void solarRightAscensionWrapsAtEquinox() {
        double before = SunPositionCalculator.coordinates(new SkyFrame(NOON.minusSeconds(86400))).raHours;
        double after = SunPositionCalculator.coordinates(new SkyFrame(NOON)).raHours;
        assertTrue("Expected signed RA wrap across zero", before > 23 && before < 24 && after >= 0 && after < 1);
    }
}
