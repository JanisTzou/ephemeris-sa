# Reference gate before production changes

At f6020f81, the strict run found 1,263 mismatched fields and 618 missing
interface entries. The temporary ledger at
`56352f8:src/test/resources/astronomy/legacy.tsv` names every case, field, owning phase and reason. Inspect the original deltas
at the phase 2 commit with

```sh
REFERENCE_STRICT=1 ./gradlew --no-daemon test --tests '*ReferenceTest' --rerun-tasks
```

The expected failure writes all differences to the JUnit XML system output.
Without the variable every unlisted mismatch and every listed field that
now passes fails the run. Remove resolved entries immediately. No reference
numbers depend on this list. The [research record](reference-tests-and-astronomy-2026-12-29-research.md)
owns independent checks and analytic inputs.

## Field review

| Family | Cases | Cases with measured mismatches |
| --- | ---: | ---: |
| Sun days | 84 | 28 |
| Moon days | 88 | 19 |
| Planet days | 241 | 174 |
| Positions | 165 | 94 |
| Stars | 109 | 32 |
| Controls | 57 | 11 |
| Sampling | 18 | 1 |

The table excludes unavailable fields when counting mismatches. Sampling
reports a single reversed case across four calculators. A field failure
does not identify a unique cause. Event indices are zero-based, in instant
order. A missing crossing or a neighbor date can change several later
indices, including the compared kind and time. No returned events were
filtered. Each mismatched time exceeded the frozen budget including
uncertainty. The ledger distinguishes timing with equal event kind from a
different event at the same index.

- 16 wrong counts, five wrong statuses, 230 changed kinds, 70 dates,
  12 offsets and 608 time errors. No split status was inferred. The old
  noon pair can select an adjacent day and cannot follow changing
  declination near polar crossings. Prague sunrise March 29 2026 was
  3,633 s early and Lord Howe October 4 was 1,819 s early. Transition
  timing includes orbit and noon approximation error. A clock shift alone
  cannot correct it. Moon refinement mixed elapsed hours with clock labels
  and the 24-hour scan lost repeated and short crossings. The Moon at the
  north pole was 86 s late even without a clock change. Check time scales
  and distance-dependent threshold in phases 4 and 7.
- Compared raw helios/radecr, moonpos and catalog projections using the
  legacy west-positive input convention. No zone discrepancies. All Sun
  and inner planet position failures were undefined azimuth at poles.
  Jupiter, Saturn, Uranus and Neptune missed RA limits on 4, 11, 14 and
  14 dates. March 31 2024 Uranus and Neptune RA errors were +0.95613°
  and −0.53902°. Separate projection and orbit terms in phase 4.
- Folded lunar phase missed 16 cases, derived lit percentage seven.
  The legacy approximation missed phase by 1.91245° at Singapore in
  2000. All negative catalog declinations add the fractional part instead
  of subtracting it, also changing star projections.
- JD, LMST, nutation and mean obliquity passed. The binding subtracts
  nutation from true obliquity and converts arcseconds to degrees.
  EOT was almost a day high March 20–21. All four undefined azimuths
  lacked explicit absence. The near-horizon az-9 quadrant missed by
  180° with signed zero in the ratio used by atan2d. Three two-part
  angles discarded minutes. The signed three-part control failed too.

## Binding inventory

- Phase 3 binds civil boundaries for every days.tsv ID and elapsed
  samples for every sampling.tsv ID to the new primitives. Check
  Instant.MAX as in the research record. Phase 5 replaces each sampler
  entry through all four public APIs. Whole-minute cases run now, with
  one minute for equal, oversize and reversed bounds where the precise
  positive step cannot affect endpoint selection. All returned the end
  for reversed inputs. The partial step cannot be expressed. Zero and
  negative steps could loop forever and must first run on the new sampler.
- Phase 4 owns raw positions, catalog and controls. Phase 5 replaces the
  numericApi entries with direct observations, including instant, metadata,
  precision and sample equality.
- Phases 6–8 bind each body's full daily result. Missing entries cover
  410 sets of bounds and initial states, 22 split statuses, three skipped
  days, 165 numeric results and 18 sampler contracts. Apia cannot be
  supplied by an observation instant. For split dates the comparison
  uses all events across both periods in order.
- Synthetic search inputs in the research record require the new search
  function in phase 6. Location validation, overflow, convergence, Earth
  rejection, mutability, exact ranges and exception contracts are unit
  tests of the owning primitives and public methods.

## Original 55 tests

| Classes | Disposition |
| --- | --- |
| SunPositionCalculatorTest (10) | Replace paired status and two-minute assertions with all four thresholds, including both Seattle dates. June 22 dusk cannot belong to June 21. Keep polar, zone and sampling coverage. |
| MoonPositionCalculatorTest (3), PlanetPositionCalculatorTest (5), StarPositionCalculatorTest (3) | Keep instants, changing coordinates, identity, units, endpoints and polar transit via reference and API checks. Replace string shape and mutated observer assertions with precision and immutability. Use folded lunar phase. |
| PlaceTest (2), ObservatoryTest (2) | Replace reversed longitude, raw offsets, string rounding, copy and field tests with signed location, zone and immutability contracts. |
| DateTimeUtilsTest (10) | Keep Julian date, rollover, leap, UTC independence, local-day and sidereal checks. Use LMST references instead of implementation digits. Retain cutover and carry only for retained conversion. Drop Date, manual DST and clock rounding with those methods. |
| FormatUtilsTest (4) | Retire display checks. Replace the incorrect 12:30 → 12 assertion with exact fractional and signed controls. Keep valid parsing for supported shapes. |
| MathUtilsTest (4) | Keep angle wrapping, trig, quadrants and any retained inverse round trips. −225° is equivalent to 135°, avoid fixing a branch to that representation. Drop parsing and sign helpers only if removed. |
| StarCatalogTest (6), PlanetCatalogTest (3), CollectionUtilsTest (3) | Preserve identity, case-insensitive lookup, no match and ambiguous Albireo, plus singleton behavior if retained. Use frozen catalog metadata and orbital outputs instead of mutable table dimensions and coefficients. |
