package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.*;
import com.singulariti.os.ephemeris.utils.StarCatalog;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.OptionalDouble;
import org.junit.Test;

import static org.junit.Assert.*;

public class PositionApiTest {
    private final Location site = new Location(50.0755, 14.4378, ZoneId.of("Europe/Prague"));
    private final Instant t = Instant.parse("2026-03-29T12:00:00.123456789Z");
    private final SunPositionCalculator sun = new SunPositionCalculator();
    private final MoonPositionCalculator moon = new MoonPositionCalculator();
    private final StarPositionCalculator stars = new StarPositionCalculator();
    private final PlanetPositionCalculator planets = new PlanetPositionCalculator();
    private final Star polaris = StarCatalog.byName("Polaris");

    @Test
    public void observationsRetainPrecisionAndIdentity() {
        SkyFrame frame = new SkyFrame(t);
        SunPosition s = sun.position(site, t);
        MoonPosition m = moon.position(site, t);
        PlanetPosition p = planets.position(site, t, Planet.MARS);
        StarPosition a = stars.position(site, t, polaris);
        assertEquals("Sun AU", SunPositionCalculator.coordinates(frame).distance, s.getDistanceAu(), 0);
        assertEquals("Mars AU", PlanetPositionCalculator.coordinates(Planet.MARS, frame).distance, p.getDistanceAu(), 0);
        assertSame("Mars identity", Planet.MARS, p.getPlanet());
        Equatorial coordinates = MoonPositionCalculator.moonpos(frame);
        assertEquals("Moon km", coordinates.distance, m.getDistanceKm(), 0);
        assertEquals("Moon RA", coordinates.raHours, m.getRightAscensionHours(), 0);
        double phase = MoonPositionCalculator.phaseDegrees(coordinates, SunPositionCalculator.coordinates(frame));
        assertEquals("Phase degrees", phase, m.getPhaseAngleDegrees(), 0);
        assertEquals("Lit percent", MoonPositionCalculator.illuminationPercent(phase), m.getIlluminationPercent(), 0);
        assertSame("Star metadata", polaris, a.getStar());
        assertEquals("Star RA", polaris.getRightAscensionHours(), a.getRightAscensionHours(), 0);
        assertEquals("Star declination", polaris.getDeclinationDegrees(), a.getDeclinationDegrees(), 0);
        Instant later = t.plusSeconds(21600);
        for (Position first : new Position[]{s, m, p, a}) {
            assertEquals("Nanosecond observation instant", t, first.getInstant());
        }
        assertNotEquals("Solar motion", s.getAltitudeDegrees(), sun.position(site, later).getAltitudeDegrees(), 0);
        assertNotEquals("Lunar motion", m.getAltitudeDegrees(), moon.position(site, later).getAltitudeDegrees(), 0);
        assertNotEquals("Mars motion", p.getAltitudeDegrees(),
                planets.position(site, later, Planet.MARS).getAltitudeDegrees(), 0);
        assertNotEquals("Polaris motion", a.getAltitudeDegrees(), stars.position(site, later, polaris).getAltitudeDegrees(), 0);
        assertEquals("First observation changed", t, m.getInstant());
    }

    @Test
    public void localeIndependent() {
        Locale initial = Locale.getDefault();
        double[] expected = altitudes();
        try {
            Locale.setDefault(Locale.forLanguageTag("cs-CZ"));
            assertArrayEquals("Locale changed altitude", expected, altitudes(), 0);
        } finally {
            Locale.setDefault(initial);
        }
    }

    private double[] altitudes() {
        return new double[]{sun.position(site, t).getAltitudeDegrees(), moon.position(site, t).getAltitudeDegrees(),
                planets.position(site, t, Planet.MARS).getAltitudeDegrees(), stars.position(site, t, polaris).getAltitudeDegrees()};
    }

    @Test
    public void invalidResultsCannotBeConstructed() {
        OptionalDouble absent = OptionalDouble.empty();
        assertThrows("Unwrapped RA", IllegalArgumentException.class, () -> new SunPosition(t, 24, 0, 0, absent, 1));
        assertThrows("Invalid declination", IllegalArgumentException.class,
                () -> new SunPosition(t, 0, -91, 0, absent, 1));
        assertThrows("Nonfinite altitude", IllegalArgumentException.class,
                () -> new SunPosition(t, 0, 0, Double.NaN, absent, 1));
        assertThrows("Unwrapped azimuth", IllegalArgumentException.class,
                () -> new SunPosition(t, 0, 0, 0, OptionalDouble.of(360), 1));
        assertThrows("Invalid distance", IllegalArgumentException.class,
                () -> new PlanetPosition(t, 0, 0, 0, absent, Planet.MARS, 0));
        assertThrows("Invalid phase", IllegalArgumentException.class,
                () -> new MoonPosition(t, 0, 0, 0, absent, 380000, 181, 50));
        assertThrows("Invalid illumination", IllegalArgumentException.class,
                () -> new MoonPosition(t, 0, 0, 0, absent, 380000, 90, 101));
    }

    @Test
    public void everyPlanetSupportsAllOperations() {
        LocalDate date = t.atZone(site.getZone()).toLocalDate();
        assertEquals(7, Planet.values().length);
        for (Planet target : Planet.values()) {
            assertSame(target, planets.position(site, t, target).getPlanet());
            assertSame(target, planets.sample(site, t, t, Duration.ofHours(1), target).get(0).getPlanet());
            assertEquals(date, planets.events(site, date, target).getDate());
        }
    }

    @Test
    public void rejectInvalidTargetsAndNullInputs() {
        Duration step = Duration.ofHours(1);
        assertThrows("Missing star", NullPointerException.class, () -> stars.position(site, t, null));
        assertThrows("Missing planet", NullPointerException.class, () -> planets.position(site, t, null));
        assertThrows("Missing sample planet", NullPointerException.class, () -> planets.sample(site, t, t, step, null));
        assertThrows("Missing sample star", NullPointerException.class, () -> stars.sample(site, t, t, step, null));
        assertThrows("Missing location", NullPointerException.class, () -> sun.position(null, t));
        assertThrows("Missing instant", NullPointerException.class, () -> moon.position(site, null));
        assertThrows("Missing sample location", NullPointerException.class, () -> sun.sample(null, t, t, step));
        assertThrows("Missing start", NullPointerException.class, () -> moon.sample(site, null, t, step));
        assertThrows("Missing end", NullPointerException.class, () -> planets.sample(site, t, null, step, Planet.MARS));
        assertThrows("Missing step", NullPointerException.class, () -> stars.sample(site, t, t, null, polaris));
    }
}
