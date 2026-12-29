# Astronomy calculation conventions

Use these rules to interpret [calculator results](../../../README.md).
[Reference Tests](reference-tests-spec.md) check them against independent data.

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
  covers minutes and seconds even for negative zero degrees. Catalog literals
  use hundredths of a magnitude. `Star.getMagnitude()` returns magnitudes.
- Project the geocentric direction onto the local horizon without refraction
  or observer displacement. Azimuth runs clockwise from north. At either
  geographic pole, zenith or nadir it is undefined. Moon altitude therefore
  differs from topocentric altitude by up to roughly a degree.
- Lunar phase is the Sun–Moon–Earth angle, zero at full. Illumination is
  the lit fraction of the apparent disk in percent. Normalize the
  [equation of time](https://aa.usno.navy.mil/faq/sun_approx) around zero
  so the RA wrap does not add a day.

## Numerical models

- Planet and solar directions use Kepler orbits with mean elements of date.
  Mean elements alone omit the large periodic shifts of the outer planets.
  Apply the semimajor axis and mean longitude terms from
  [Simon et al. (1994), §§5.9 and 6, Table 6](https://articles.adsabs.harvard.edu/pdf/1994A%26A...282..663S).
  The Earth orbit approximates the Earth–Moon barycenter. This leaves a
  small displacement from Earth's center. Do not apply a second J2000
  precession to elements of date.
- Use [USNO leap seconds](https://maia.usno.navy.mil/ser7/tai-utc.dat)
  from 2000 onward, holding the first offset for earlier instants. TT
  approximates TDB for the series. Use [JPL units](https://ssd.jpl.nasa.gov/astro_par.html)
  for light travel. Retard planetary positions and apply first-order
  annual aberration. The short nutation series gives true obliquity
  and the correction to mean sidereal time.
- The Moon uses the Meeus longitude, latitude and distance series
  (first edition, chapter 45), with mean lunar light time. Annual
  aberration cancels to first order for the geocentric orbit. Use
  both projected equatorial directions and distances for the phase
  triangle. Longitude difference alone omits lunar latitude near
  conjunction and opposition.

## Civil dates and samples

A date owns every instant that maps to it under the supplied zone rules.
Each maximal continuous period includes its start and excludes its end.
An offset change alone keeps a period intact, even on a 23- or 25-hour day.
A rollback across midnight can split the date, as in
[Casey](https://data.iana.org/time-zones/tzdb/antarctica).
A skipped date has zero periods.

Sampling advances by elapsed duration, including through clock changes.
Include both endpoints once, shortening only the last step when needed.

## Events

Use the [USNO definitions](https://aa.usno.navy.mil/faq/RST_defs) for an
unobstructed level horizon. The exact constants and units are in
[the reference settings](../../../src/test/resources/astronomy/sources.properties).

| Body | Event rule |
| --- | --- |
| Sun | Center crosses the standard sunrise horizon or a twilight depression. |
| Moon | Center crosses horizontal parallax minus angular semidiameter minus standard refraction. Recompute both angles from distance using the [Earth equatorial radius](https://ssd.jpl.nasa.gov/planets/phys_par.html) and [Moon mean radius](https://ssd.jpl.nasa.gov/sats/phys_par/). |
| Planet | Retain the library's fixed horizon convention. Upper transit occurs at hour angle zero, independent of elevation or horizon crossings. |

A crossing changes side. A touch does not. Check extrema between samples.
Two crossings can occur in one hour, as in `Sun-tromso-2026-05-18`.
Keep each occurrence as an instant. Use the date’s zone to recover its offset.

Determine state just before each period independently. Apply any crossing
at its start once. In `Sun-casey-2010-03-04` nautical dusk falls outside
the date and the Sun returns below that threshold in the second period.

For each threshold in a period, both directions in either order mean
`NORMAL`. Only rises mean `NO_SET`, only sets mean `NO_RISE`. With no
crossings, the initial state distinguishes `ALWAYS_ABOVE_HORIZON` from
`ALWAYS_BELOW_HORIZON`. A skipped date has no threshold states.

The reference target spans local dates 2000–2050. A finite sample cannot
certify every instant or location. Terrain, actual weather and future
clock changes are outside the comparison.
