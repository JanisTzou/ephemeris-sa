# Numerical investigation · Phase 4

[Calculation conventions](../../../docs/agents/curated/astronomy-calculations-spec.md)
own the adopted rules and primary sources. No held-out rows were used for
fitting. No replacement model, runtime dependency or tolerance change.

## Orbit checks

Starting from 12a79a9, the strict run reproduced 1,881 keys. March 31
2024 Prague RA errors were +0.95613° for Uranus and −0.53902° for Neptune.
Both initial mean longitudes agree with Simon et al. §5.9. Their
eccentricities differ. No J2000 rotation is missing from this of-date
catalog. The large errors survive apparent-frame and light-time corrections.

The independent Python probe used the [reference environment](reference-tests-and-astronomy-2026-12-29-research.md).
Read the six mean polynomials per planet from the phase 3 PlanetCatalog.
For each frozen epoch evaluate them in TT centuries, solve Kepler's equation
and rotate the resulting ecliptic vectors to ICRS with ERFA ecm06 inverse.
Use three target passes for light travel, a centered ±0.01 day difference
for Earth's velocity, first-order aberration, pnm06a and gst06a.
Use the research interpolation method within each frozen period. Compare
the resulting angles and ordered roots. The maxima below are before
reference uncertainty, over 98 planet positions and 670 planet events.
Timing maxima exclude periods with different event sequences.

| Probe | Worst absolute RA | Worst timing | Different sequences |
| --- | ---: | ---: | ---: |
| Mean elements with frame and light corrections | 1.06004° | 567.58 s | 2 |
| Also correct leading Uranus and Neptune eccentricities | 1.04885° | 565.74 s | 2 |
| Also add the omitted periodic terms | 0.02157° | 15.75 s | 0 |
| Replace the orbit calculation with ERFA plan94 | 0.02148° | 15.80 s | 0 |

For the third row add the Table 6 terms to the same axis and longitude
before solving Kepler. For the last row use plan94 heliocentric J2000
positions including its Earth–Moon barycenter. The retained solution
adds at most 20 sine/cosine pairs per heliocentric evaluation. PLAN94
has similar periodic cost and requires a different frame and element
catalog. Porting it would add maintenance and [ERFA notice requirements](https://github.com/liberfa/erfa/blob/v2.0.1/LICENSE).
Only numerical facts transcribed from the paper enter production.
Compared every periodic row to [ERFA](https://github.com/liberfa/erfa/blob/v2.0.1/src/plan94.c).
All agree. Both 60-row lunar tables match
[moon98](https://github.com/liberfa/erfa/blob/v2.0.1/src/moon98.c).
The Moon phase discrepancy came from the truncated phase expression,
not those tables. Topocentric parallax would change the reference frame.

## Corrected Java outputs

Strict raw positions, stars and controls clear all 318 phase 4 discrepancies.
The Prague RA errors above are now −0.00100° and +0.00057°. Maximum absolute
Moon phase and illumination errors are 0.00794° and 0.00651 percentage
points. Worst distance differences are 0.000031 AU for Sun, 44.14 km for
Moon and 0.00313 AU for planets.

To isolate model timing errors, evaluate each frozen event at ±58 s
with the phase 4 Java coordinates and apparent hour angle. Check both
sides, then bisect the signed altitude residual or wrapped upper hour angle
20 times. Every root was bracketed in the correct direction. Maximum
differences before uncertainty are 5.18 s for Sun, 6.87 s for Moon,
15.78 s for planets (hold-Uranus-mcmurdo-2048-01-19 set).
This does not test discovery, event counts or state.

## Legacy daily results

Retired 80 phase 8 keys and one phase 7 key that passed after the position
changes. Six phase 8 fields now fail the frozen comparison. The old noon
calculation treats sidereal hour differences as elapsed hours and assumes
a single transit-centered pair. Prior orbital errors masked these fields.

| Case and event | Legacy output error | Corrected local root error |
| --- | ---: | ---: |
| Mars-casey-2010-03-06 set | +68 s | −8.21 s |
| Saturn-south-2026-12-21 transit | +65 s | +2.01 s |
| Uranus-southcircle-2030-12-21 set | −84 s | −0.41 s |
| hold-Neptune-mcmurdo-2048-01-19 transit | +91 s | +0.33 s |
| Neptune-longyearbyen-2026-12-21 set | next date | +0.41 s |
| Uranus-sydney-2010-06-21 rise | preceding date | −1.14 s |

The last two already had wrong kinds at those indices. They now fail
date too. Keep all six explicit until phase 8. The temporary ledger
contains 1,488 keys across phases 5–8.
