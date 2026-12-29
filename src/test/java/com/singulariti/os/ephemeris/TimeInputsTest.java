package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.Location;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static com.singulariti.os.ephemeris.utils.DateTimeUtils.localMeanSiderealHours;
import static java.time.ZoneOffset.UTC;
import static org.junit.Assert.*;

public class TimeInputsTest {
    @Test
    public void signedLocationsKeepTheirZone() {
        ZoneId zone = ZoneId.of("Asia/Kathmandu");
        for (double lat : new double[]{-90, -10.125, 0, 23.625, 90}) {
            for (double lon : new double[]{-180, -72.75, 0, 14.5, 180}) {
                Location location = new Location(lat, lon, zone);
                assertEquals("latitude", lat, location.getLatitudeDegrees(), 0);
                assertEquals("longitude", lon, location.getLongitudeDegrees(), 0);
                assertEquals("explicit zone", zone, location.getZone());
            }
        }
        LocalDate date = LocalDate.of(2026, 1, 1);
        assertEquals("fractional offset crosses UTC year", Instant.parse("2025-12-31T18:15:00Z"),
                CivilDay.periods(date, zone).get(0).start);
        assertEquals("same coordinates with UTC", Instant.parse("2026-01-01T00:00:00Z"),
                CivilDay.periods(date, new Location(0, 0, UTC).getZone()).get(0).start);
    }

    @Test
    public void invalidCoordinatesAndNullsRejected() {
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 180.001, -180.001}) {
            assertThrows("longitude " + value, IllegalArgumentException.class, () -> new Location(0, value, UTC));
            assertThrows("latitude " + value / 2, IllegalArgumentException.class, () -> new Location(value / 2, 0, UTC));
        }
        assertThrows("zone required", NullPointerException.class, () -> new Location(0, 0, null));
        assertThrows("date required", NullPointerException.class, () -> CivilDay.periods(null, UTC));
        assertThrows("zone required", NullPointerException.class, () -> CivilDay.periods(LocalDate.MIN, null));
        Instant t = Instant.EPOCH;
        Duration step = Duration.ofSeconds(1);
        assertThrows("start required", NullPointerException.class, () -> Sampler.sample(null, t, step, a -> a));
        assertThrows("end required", NullPointerException.class, () -> Sampler.sample(t, null, step, a -> a));
        assertThrows("step required", NullPointerException.class, () -> Sampler.sample(t, t, null, a -> a));
        assertThrows("observer required", NullPointerException.class, () -> Sampler.sample(t, t, step, null));
    }

    @Test
    public void samplerStopsAtInstantLimit() {
        Instant start = Instant.MAX.minusSeconds(1);
        List<Instant> sample = Sampler.sample(start, Instant.MAX, Duration.ofSeconds(2), t -> t);
        assertEquals("no advance beyond Instant.MAX", Arrays.asList(start, Instant.MAX), sample);
        assertThrows("immutable samples", UnsupportedOperationException.class, sample::clear);
    }

    @Test
    public void rollbackKeepsBothReadings() {
        ZoneId zone = ZoneId.of("Europe/Prague");
        Instant first = Instant.parse("2026-10-25T00:00:00Z");
        Instant second = first.plusSeconds(3600);
        List<Instant> both = Sampler.sample(first, second, Duration.ofHours(1), t -> t);
        assertEquals("rollback instants", Arrays.asList(first, second), both);
        for (Instant t : both) {
            assertEquals("repeated clock label", LocalTime.of(2, 0), t.atZone(zone).toLocalTime());
        }
    }

    @Test
    public void siderealHoursWrapAtDayAndDateLine() {
        Instant noon = Instant.parse("2000-01-01T12:00:00Z");
        double atWrap = (24 - localMeanSiderealHours(noon, 0)) * 15;
        assertEquals("24 becomes zero", 0, localMeanSiderealHours(noon, atWrap), 0);
        assertEquals("both date line signs", localMeanSiderealHours(noon, 180), localMeanSiderealHours(noon, -180), 0);
        for (double offset : new double[]{-1e-8, 1e-8}) {
            double h = localMeanSiderealHours(noon, atWrap + offset);
            assertTrue("sidereal hours out of range " + h, h >= 0 && h < 24);
        }
    }
}
