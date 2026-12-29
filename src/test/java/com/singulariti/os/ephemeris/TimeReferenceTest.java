package com.singulariti.os.ephemeris;

import com.singulariti.os.ephemeris.domain.Location;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static com.singulariti.os.ephemeris.ReferenceChecks.rows;
import static org.junit.Assert.*;

public class TimeReferenceTest {
    @Test
    public void civilPeriodsForEveryDay() throws Exception {
        Map<String, Location> locations = new HashMap<>();
        for (String[] s : rows("sites")) {
            locations.put(s[0], new Location(Double.parseDouble(s[1]), Double.parseDouble(s[2]), ZoneId.of(s[3])));
        }
        for (String[] d : rows("days")) {
            List<CivilDay.Interval> actual = CivilDay.periods(LocalDate.parse(d[3]), locations.get(d[2]).getZone());
            String[] periods = d[4].equals("SKIPPED_DATE") ? new String[0] : d[4].split(";");
            assertEquals(d[0] + " period count", periods.length, actual.size());
            for (int i = 0; i < periods.length; i++) {
                String[] bounds = periods[i].substring(0, periods[i].indexOf('|')).split("/");
                assertEquals(d[0] + " start " + i, Instant.parse(bounds[0]), actual.get(i).start);
                assertEquals(d[0] + " end " + i, Instant.parse(bounds[1]), actual.get(i).end);
            }
        }
    }

    @Test
    public void elapsedTimeForEverySample() throws Exception {
        for (String[] s : rows("sampling")) {
            Instant start = Instant.parse(s[2]), end = Instant.parse(s[3]);
            Duration step = Duration.parse(s[4]);
            if (s[5].equals("IllegalArgumentException")) {
                assertThrows(s[0] + " must reject before observation", IllegalArgumentException.class,
                        () -> Sampler.sample(start, end, step, t -> { throw new AssertionError(s[0] + " observed"); }));
                continue;
            }
            List<Instant> actual = Sampler.sample(start, end, step, t -> t);
            int count = Integer.parseInt(s[5]);
            assertEquals(s[0] + " sample count", count, actual.size());
            for (int i = 0; i < count - 1; i++) {
                assertEquals(s[0] + " elapsed step " + i, start.plus(step.multipliedBy(i)), actual.get(i));
            }
            assertEquals(s[0] + " exact endpoint", end, actual.get(count - 1));
        }
    }
}
