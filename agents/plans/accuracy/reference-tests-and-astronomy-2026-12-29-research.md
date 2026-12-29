# Independent reference evidence · 2026-12-29

## Reproduction

[Settings and limits](../../../src/test/resources/astronomy/sources.properties)
apply by family. [NASA/JPL Solar System Dynamics](https://ssd.jpl.nasa.gov/faq.html)
identifies its data as public domain. Derived numbers use the
[DE440s](https://ssd.jpl.nasa.gov/doc/de440_de441.html) kernel. No kernel,
provider table, software or logo is redistributed. USNO minute tables are
cross-checks only. IANA zone data is public domain. Fixed inputs come from
the repository's Apache-licensed catalog.

Use Python 3.14 outside Gradle, with skyfield 1.55, jplephem 2.24, numpy 2.6.0,
scipy 1.18.1, pyerfa 2.0.1.5 and tzdata 2026.1. Check the kernel SHA-256
against the settings. Run from repository root in a fresh temporary directory
for the output. The site list, sampling contracts and source settings are
manual inputs.

```sh
out=$(mktemp -d)
cp src/test/resources/astronomy/{sites.tsv,sampling.tsv,sources.properties,inventory.sha256} "$out"
git show 84507035fab8e9f416b1ba8df6e90af392135c89:src/main/java/com/singulariti/os/ephemeris/utils/StarCatalog.java >"$out/StarCatalog.java"
OPENBLAS_NUM_THREADS=1 python agents/plans/accuracy/reference-tests-and-astronomy-2026-12-29-derive.py "$out" /tmp/de440s.bsp "$out/StarCatalog.java"
(cd "$out" && sha256sum -c inventory.sha256)
```

[Derivation](reference-tests-and-astronomy-2026-12-29-derive.py) uses the
[Skyfield apparent vector](https://rhodesmill.org/skyfield/positions.html)
and ERFA GAST with UT1 fixed to UTC. The planet targets are system
barycenters. This distinction matters for comparisons with planet centers.
Use the same time and direction conventions for daily events and positions.
A 72-hour UTC query includes adjacent dates. ZoneInfo selects intervals on
a five-minute grid, exact for these transitions. JDK rules independently
check intervals. Solve all roots of cubic interpolants of signed altitude
or sine of hour angle. Reject lower passages. Direct ephemeris evaluations
50 ms either side verified each retained root. Rounding contributes at most
0.5 s. The two-second allowance includes both, with margin for frame and
numerical differences. This measures the specified model, not future UT1
or observable refraction.

## Coverage

| Set | Evidence |
| --- | --- |
| 413 civil cases | 84 Sun, 88 Moon, 67 Mars, 29 each other planet. 1,356 total events. |
| 165 positions | All bodies and fixed stars at 2000, 2010, 2020, 2030, 2040 and 2050. March and September equinoxes, both solstices, equatorial, middle, polar-circle and pole sites in both hemispheres. |
| Held out | All `hold-` rows. Quito 2037, McMurdo 2048 and +180° 2003. Compare strictly, exclude from model fitting. |
| Clock boundaries | Before, on and after Prague, Lord Howe, Santiago, Sydney, Chatham, New York, London, Apia and Casey changes. Non-changing Kolkata, Kathmandu, Phoenix and Kiritimati. |
| Reentry | Casey March 4–5 confirms both disjoint periods. Solar nautical state changes in the gap. Synthetic equatorial sites with Casey rules force Moon and Mars reentry state changes independently. Mars at Casey has two March 5 transits. Saturn at Lord Howe has none on 2026-10-04. |
| Near extrema | Tromsø Sun May 15–19 and July 26–28, Moon June and August triples or short intervals plus neighbors. Longyearbyen January transitions and both solstices. Southern polar controls at McMurdo. |
| Positions | Lunar April 2024 quarters, new, full, before/after, perigee and apogee. Inner planets near both conjunctions, outer planets near conjunction and opposition. All planets on 2024-03-31. |
| Other | 109 fixed catalog entries, 57 numerical controls and 18 elapsed sampling contracts. Both Albireo records remain distinct. All 32 negative declinations have fractional parts. |

Analytic cases for the later unit tests use exact values. In seconds on
[0,3600), `(t-1200)(t-1210)` goes down then up, `(t-1200)^2` only touches.
Use `t-k` for k equal to zero, an interior sample boundary and 3600.
Only the first two produce one upward crossing. For wrap, sine of hour
angle increasing across zero gives upper passage, across π gives lower.
For sampling at Instant.MAX, use a start one second earlier and a two-second
step. Contract-only checks for nulls, invalid coordinates, Earth rejection,
immutability, nonconvergence and observer zone independence require no
ephemeris. Never drive an unbounded legacy sampler with an invalid step.

## Budgets

A degree of hour angle takes about 240 seconds. The frozen RA limits use
about 5, 7 and 12 seconds respectively for Sun, Moon and planets. Equal
declination and altitude limits detect coordinate errors. Near grazing,
only the separate event test can enforce timing. Azimuth is less stable
near vertical. The fixed-direction projection budget allows about two
seconds of sidereal error. Catalog conversion itself is a numeric identity.
The solar distance budget corresponds to about 0.1 arcsecond of disk radius,
the lunar distance budget to about 1 arcsecond of horizon correction.
Planet distance is a separate orbit check, with no term in the fixed
planet horizon. A tenth of a degree of phase changes illumination by at most
0.088 percentage points. Numeric uncertainties describe reproduction of
the exact chosen target, including rounding, not alternative frame or body
definitions. Numeric limits include that margin. Controls use ERFA calendar,
IAU 2006/2000A nutation and mean obliquity, USNO sidereal and solar
equations and analytic signed angles. JD precision accounts for binary64
spacing. EOT uncertainty allows the approximate solar RA's arcminute scale.

## Source checks and conflicts

- [USNO API](https://aa.usno.navy.mil/data/api) v4.0.1, `rstt/oneday`
  with fixture coordinates, UTC for both Prague 2026 changes and Lord Howe
  October 3–4, +2 for the Tromsø anchors. Converting the UTC results gives
  the stated Prague and Lord Howe clock clues. July 27 and both June Moon
  triples agree to the minute. Rounded times do not set tolerances.
- Tromsø May 18 solar minute labels differ from the frozen set and rise
  by 102 and 84 seconds. Rounding alone cannot account for this. At those
  labels the center lies 26.9 and 21.8 arcseconds above the specified
  threshold. Use the explicit geocentric center criterion. The table
  cannot establish its precise root. August 31 lunar set sits just across
  the minute rounding boundary, 31 seconds from the rounded clue.
- Recheck via [Horizons](https://ssd.jpl.nasa.gov/horizons/manual.html)
  observer, center 500@399, quantities 2,20, ANG_FORMAT DEG, EXTRA_PREC YES,
  UTC TLIST one second either side of each frozen event. Project apparent
  RA and declination by the spherical sine formula using ERFA GAST. For
  target 10 on May 17 UTC the residuals in arcseconds bracket set
  (+0.241, −0.251) and rise (−0.328, +0.163). For 301 August 31 they
  bracket set (+0.396, −0.143) and rise (−0.388, +0.150). Both
  independent solutions support the frozen times.
- Same Horizons setup with quantities 2,10,20,24 at JD 2461129 (301),
  2460401 (799, 899), 2460390 (10). RA agrees within 0.00002°.
  The reported outer-planet discrepancies cannot follow from frame rounding
  or choosing the barycenter. Lunar distance and illumination reproduce the
  clue. Horizons phase differs by 0.006° from Skyfield's apparent-vector
  angle. Use the latter consistently for phase and lit fraction. USNO
  solar equations give the expected March 20 EOT without a wrap.
- Compared old solar fixture labels to the new independent events, in seconds
  (old minus reference). New York rise/set −110/+68, Singapore −70/+68,
  Seattle −112/+114. All twilight labels differ by at most 34 seconds
  including Stockholm and Longyearbyen. The older two-minute window does
  not establish accuracy. Seattle's asserted June 22 dusk belongs to June
  22. June 21 has its own early dusk. Longyearbyen summer and winter statuses
  agree. Keep the cases and replace the old timing assertions.
