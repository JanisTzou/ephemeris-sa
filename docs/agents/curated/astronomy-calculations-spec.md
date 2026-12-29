# Astronomy calculation conventions

These conventions define the [independent references](reference-tests-spec.md).
They do not certify a particular implementation.

## Time and position

- Use UTC instants and east-positive longitude. Use [Gregorian Julian dates](https://aa.usno.navy.mil/data/JulianDate)
  with the day boundary at noon. For reproducible rotation set UT1 equal to
  UTC. Convert to TT for precession and nutation and TDB for orbital data.
  Use the recorded leap-second table, with no assumed future insertions.
  Future Earth rotation and civil rules can change.
- Use [apparent geocentric directions of date](https://rhodesmill.org/skyfield/positions.html)
  including light travel, aberration and nutation for solar-system bodies.
  Use apparent sidereal time for their hour angle. The fixed star catalog
  supplies directions as given, with mean sidereal time and no motion
  or epoch correction. [Local sidereal time](https://aa.usno.navy.mil/faq/GAST)
  adds east longitude converted to hours. The sign of a catalog angle
  covers minutes and seconds even for negative zero degrees. Magnitudes
  are stored in hundredths of a magnitude.
- Project the geocentric direction onto the local horizon without refraction
  or observer displacement. Azimuth runs clockwise from north. At either
  geographic pole, zenith or nadir it is undefined. Moon altitude therefore
  differs from topocentric altitude by up to roughly a degree.
- Lunar phase is the Sun–Moon–Earth angle, zero at full. Illumination is
  the lit fraction of the apparent disk in percent. Normalize the
  [equation of time](https://aa.usno.navy.mil/faq/sun_approx) around zero
  so the RA wrap does not add a day.

## Events

Use the [USNO definitions](https://aa.usno.navy.mil/faq/RST_defs) for an
unobstructed level horizon. The exact constants and units are in
[the reference settings](../../../src/test/resources/astronomy/sources.properties).

| Body | Event rule |
| --- | --- |
| Sun | Center crosses the standard sunrise horizon or a twilight depression. |
| Moon | Center crosses horizontal parallax minus angular semidiameter minus standard refraction. Recompute both angles from distance using the [Earth equatorial radius](https://ssd.jpl.nasa.gov/planets/phys_par.html) and [Moon mean radius](https://ssd.jpl.nasa.gov/sats/phys_par/). |
| Planet | Retain the library's fixed horizon convention. Upper transit occurs at hour angle zero, independent of elevation or horizon crossings. |

A crossing changes side. A touch does not. Each uninterrupted interval
of the requested civil date includes its start and excludes its end.
Determine state just before each start independently. A clock rollback
can temporarily give time to a different date, as in
[Casey](https://data.iana.org/time-zones/tzdb/antarctica). Keep repeated
events and their original offsets. A skipped date has no interval.

The reference target spans local dates 2000–2050. A finite sample cannot
certify every instant or location. Terrain, actual weather and future
clock changes are outside the comparison.
