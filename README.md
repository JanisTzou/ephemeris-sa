# ephemeris

Calculate Sun, Moon, planet and fixed star positions offline in Java.
Sun, Moon and planet calculators also return events for a local date.

Use JDK 17 for [building and testing](AGENTS.md). The library targets Java 8.
Run [Application](src/main/java/com/singulariti/os/ephemeris/Application.java)
with `./gradlew --no-daemon run`.

## Migrating callers

This release breaks source and binary compatibility. Replace the old calls
and recompile. No compatibility layer is included.
For changes to planet targets and threshold statuses, see the
[enum rollout guide](docs/api-rollout.md).

| Old usage | Replacement |
| --- | --- |
| `Place`, `Pole`, `TimeZone`, mutable `Observatory` | `Location` with signed decimal degrees (north and east positive) and a required `ZoneId`. Supply time separately. |
| `getPosition` and formatted strings | `position` at an `Instant`. Read numeric fields and format in the caller. |
| `getEphemeris` and integer minutes | `sample` with start and end instants and a positive `Duration`. |
| Paired rise and set getters on positions | `events` for a `LocalDate`. Read each period and its ordered events. |

### Positions and sampling

```java
import com.singulariti.os.ephemeris.*;
import com.singulariti.os.ephemeris.domain.*;
import com.singulariti.os.ephemeris.utils.StarCatalog;
import java.time.*;
import java.util.List;

class Example {
    public static void main(String[] args) {
        Location site = new Location(50.0755, 14.4378, ZoneId.of("Europe/Prague"));
        Instant start = Instant.parse("2026-03-29T12:00:00Z");
        SunPositionCalculator sun = new SunPositionCalculator();
        SunPosition position = sun.position(site, start);
        System.out.println(position.getAltitudeDegrees());
        position.getAzimuthDegrees().ifPresent(System.out::println);

        List<SunPosition> samples = sun.sample(site, start,
                start.plus(Duration.ofHours(1)), Duration.ofMinutes(10));
        MoonPosition moon = new MoonPositionCalculator().position(site, start);
        PlanetPosition mars = new PlanetPositionCalculator().position(site, start, Planet.MARS);
        Star sirius = StarCatalog.byName("Sirius");
        StarPosition star = new StarPositionCalculator().position(site, start, sirius);

        DailyEvents day = sun.events(site, LocalDate.of(2026, 3, 29));
        for (DailyEvents.Period period : day.getPeriods()) {
            System.out.println(period.getInitiallyAbove());
            System.out.println(period.getStatuses());
            for (DailyEvents.Event event : period.getEvents()) {
                System.out.println(event.getInstant().atZone(day.getZone()) + " "
                        + event.getKind() + " " + event.getThreshold());
            }
        }
    }
}
```

All four calculators support `sample`. The example gives seven samples.
For a planet or star, pass the target last. Earth cannot be a target.
Stars support positions and sampling only. An undefined azimuth gives
an empty `OptionalDouble`.

### Reading daily events

Moon calls use the same arguments as Sun calls. For planets use
`events(site, date, Planet.MARS)`. A transit has an empty threshold.
Check `day.getStatus()` for `SKIPPED_DATE`. On other dates, read every
period, even if it has no events. Start from its own initial states.

See [astronomy calculations](docs/agents/curated/astronomy-calculations-spec.md)
for time, frames, status meanings and limits. See
[Reference Tests](docs/agents/curated/reference-tests-spec.md) for offline checks.

## Origin and license

Based on Peter Hayes' JavaScript Ephemeris and Jean Meeus' calculations.
Related [JavaScript version](https://github.com/clicktrend/ephemeris).
[Apache License 2.0](LICENSE).
