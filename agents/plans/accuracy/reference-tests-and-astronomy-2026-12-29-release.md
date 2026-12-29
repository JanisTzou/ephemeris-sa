# Release accuracy · 2026-12-29

All 762 frozen cases passed strict comparisons. No exceptions or missing
bindings. The largest event error was 15.779 s for Uranus setting at
McMurdo on 2048-01-19, or 17.779 s including reference uncertainty.
The target was 60 s.

## Evidence

- [Reference selection](../../../docs/agents/curated/reference-tests-spec.md)
  exercised 413 local dates, 165 positions, 109 catalog entries, 57 controls
  and 18 sampling cases. All held-out rows passed, including 27 dates
  with 74 events and 30 positions.
- A separate Java 8 probe called the four public calculators on the same
  inputs. It exported the ordered instants, local offsets and numeric
  positions. Joined by ID to the frozen rows, compared each occurrence
  in order and grouped absolute errors by body and type. Counts, order,
  types, dates and offsets matched for all 1,356 events. The JUnit
  comparisons also check period bounds, initial states and statuses.
- [Research and source limitations](reference-tests-and-astronomy-2026-12-29-research.md)
  and [model checks](reference-tests-and-astronomy-2026-12-29-numeric.md)
  apply. The finite sample cannot guarantee all locations or dates.
  No measured error includes actual weather, terrain or future clock changes.

## Event maxima

Times in seconds rounded to milliseconds for display only.
[Event codes and uncertainty](../../../src/test/resources/astronomy/sources.properties)
apply. The last time column adds uncertainty.

| Body | Event | Count | Raw | With uncertainty | Worst case |
| --- | --- | ---: | ---: | ---: | --- |
| Jupiter | H+ | 25 | 4.435 | 6.435 | `Jupiter-northcircle-2040-03-20` |
| Jupiter | H- | 25 | 1.841 | 3.841 | `Jupiter-singapore-2000-03-20` |
| Jupiter | T | 29 | 1.944 | 3.944 | `Jupiter-howe-2026-04-04` |
| Mars | H+ | 64 | 4.516 | 6.516 | `Mars-casey-2010-03-03` |
| Mars | H- | 62 | 9.318 | 11.318 | `Mars-casey-2010-03-04` |
| Mars | T | 67 | 2.608 | 4.608 | `Mars-casey-2010-03-05` |
| Mercury | H+ | 25 | 1.081 | 3.081 | `Mercury-howe-2026-04-06` |
| Mercury | H- | 25 | 1.220 | 3.220 | `Mercury-prague-2024-04-01` |
| Mercury | T | 29 | 0.896 | 2.896 | `Mercury-prague-2024-04-01` |
| Moon | H+ | 72 | 3.669 | 5.669 | `Moon-tromso2-2024-08-31` |
| Moon | H- | 78 | 6.863 | 8.863 | `Moon-north-2026-06-21` |
| Neptune | H+ | 26 | 1.089 | 3.089 | `Neptune-casey-2010-03-03` |
| Neptune | H- | 26 | 0.792 | 2.792 | `Neptune-kiritimati-2050-06-21` |
| Neptune | T | 29 | 0.743 | 2.743 | `Neptune-casey-2010-03-03` |
| Saturn | H+ | 26 | 8.985 | 10.985 | `Saturn-southcircle-2030-12-21` |
| Saturn | H- | 26 | 5.506 | 7.506 | `hold-Saturn-east-2003-11-04` |
| Saturn | T | 28 | 5.259 | 7.259 | `Saturn-southcircle-2030-12-21` |
| Sun | A+ | 63 | 1.044 | 3.044 | `Sun-apia-2011-12-31` |
| Sun | A- | 63 | 1.535 | 3.535 | `Sun-prague-2024-03-30` |
| Sun | C+ | 65 | 1.470 | 3.470 | `Sun-casey-2010-03-05` |
| Sun | C- | 66 | 1.250 | 3.250 | `Sun-ny-2023-03-11` |
| Sun | H+ | 72 | 5.177 | 7.177 | `Sun-tromso-2026-07-26` |
| Sun | H- | 72 | 4.336 | 6.336 | `Sun-tromso-2026-07-26` |
| Sun | N+ | 67 | 1.325 | 3.325 | `Sun-casey-2010-03-05` |
| Sun | N- | 68 | 1.681 | 3.681 | `Sun-longyearbyen-2026-12-21` |
| Uranus | H+ | 26 | 7.431 | 9.431 | `hold-Uranus-mcmurdo-2048-01-19` |
| Uranus | H- | 26 | 15.779 | 17.779 | `hold-Uranus-mcmurdo-2048-01-19` |
| Uranus | T | 29 | 4.347 | 6.347 | `hold-Uranus-mcmurdo-2048-01-19` |
| Venus | H+ | 24 | 0.875 | 2.875 | `Venus-casey-2010-03-05` |
| Venus | H- | 24 | 1.111 | 3.111 | `Venus-prague-2024-03-30` |
| Venus | T | 29 | 0.817 | 2.817 | `Venus-ny-2020-09-22` |

## Position maxima

Angles in degrees, including RA converted from hours. Circular errors
use shortest distance. All undefined azimuths matched and have no numeric
error. Distances in AU except Moon in km. Illumination in percentage points.
Values rounded to five significant figures for display.

| Body | Count | RA | Declination | Altitude | Azimuth | Distance | Phase | Illumination |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Sun | 16 | 0.0026713 | 0.0013704 | 0.0018775 | 0.0031355 | 3.0348e-05 | — | — |
| Moon | 21 | 0.0020076 | 0.00080936 | 0.0020408 | 0.0023063 | 44.135 | 0.0079349 | 0.0065048 |
| Mercury | 14 | 0.0034078 | 0.0015172 | 0.0022408 | 0.0055049 | 3.2095e-05 | — | — |
| Venus | 14 | 0.0062211 | 0.003948 | 0.0025432 | 0.0069619 | 4.7776e-05 | — | — |
| Mars | 14 | 0.0065706 | 0.0023691 | 0.0064935 | 0.0047312 | 5.4969e-05 | — | — |
| Jupiter | 14 | 0.0074349 | 0.004495 | 0.0071174 | 0.0076774 | 0.00036583 | — | — |
| Saturn | 14 | 0.021603 | 0.0084335 | 0.013609 | 0.043948 | 0.0013296 | — | — |
| Uranus | 14 | 0.017776 | 0.0080369 | 0.015675 | 0.018488 | 0.0031218 | — | — |
| Neptune | 14 | 0.0017719 | 0.00063084 | 0.0014993 | 0.0015566 | 0.00080205 | — | — |
| Star | 30 | 3.3339e-11 | 3.3335e-11 | 3.4891e-05 | 8.3632e-05 | — | — | — |

## Test reconciliation

The [original test inventory](reference-tests-and-astronomy-2026-12-29-legacy.md)
maps the original 55 tests. The final suite retains observation, elapsed
time, location, daily status, lookup and numerical coverage. The reference
checks cover Seattle on both dates and signed catalog parsing.
`StarCatalogTest` covers the retained one-, two- and three-part angle forms.
`DateTimeUtilsTest` checks calendar boundaries and `TimeInputsTest` checks
location and clock rules. Tests tied only to mutable objects, presentation
strings, obsolete time conversions, unused inverse projection and removed
numeric helpers were retired with those APIs.
