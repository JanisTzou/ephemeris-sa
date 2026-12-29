# Phase 1 audit · Research and freeze independent references

No findings. [Independent verification](reference-tests-and-astronomy-2026-12-29-verify-phase-1.md) passed 59 tests with no skips.

## Independent reproduction

- Checked the pinned DE440s checksum, [JPL publication terms](https://ssd.jpl.nasa.gov/faq.html), [USNO horizons](https://aa.usno.navy.mil/faq/RST_defs), [sidereal conventions](https://aa.usno.navy.mil/faq/GAST) and [Casey rollback](https://data.iana.org/time-zones/tzdb/antarctica). Both specs match the [research record](reference-tests-and-astronomy-2026-12-29-research.md) and case IDs.
- Used separate calculations with DE440s apparent vectors, ERFA precession and nutation matrices and spherical horizon equations. All 165 positions agreed within 0.000000012° for angles, 0.00000000005 AU or 0.000000002 km for distance. Checked lunar illumination, all 109 catalog records and 57 controls including equation of time against apparent solar hour angle.
- Checked all 687 initial threshold states immediately before period start. Direct evaluations one second either side of all 1,356 frozen events confirmed direction or upper passage within the two-second allowance. A separate three-minute scan of the periods confirmed counts by direction and threshold. Checked offsets and date ownership, including repeated events, split periods and the named transition and polar cases.

## Boundaries

Only test data, JUnit validation, specifications, routes and plan evidence changed. No production edits or new build dependencies. Research tools run separately. No production time helpers, mutable observer or presentation API used for expectations. No existing fixture validator to reuse. The inventory guards the reviewed case set and provenance. Refreshing it requires fresh evidence review. Sampling coverage remains finite.
