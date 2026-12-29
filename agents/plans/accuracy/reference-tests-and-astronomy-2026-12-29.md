# Plan: Verify astronomical references, then correct the library

## Baseline
- Commit: 84507035fab8e9f416b1ba8df6e90af392135c89
- Branch: master
- Date: 2026-12-29
- Root AGENTS.md was added during planning at the user's request. Preserve this local file.

## Summary
Verify a complete set of independent reference cases before changing production. Then replace the public API, correct calculations and prove the results against the same cases. Target an absolute event error of at most 60 seconds worldwide for 2000–2050 inclusive. Report measured accuracy on the tested cases. Sampling cannot prove every possible location and instant.

## Scope
- Kind: Complete
- End state: ephemeris-sa alone. Numeric Sun, Moon, planet and fixed-catalog star positions, elapsed-time sampling, and complete local-day Sun, Moon and planet events. Intentional breaking release. No compatibility layer.
- Existing applications, JAR replacement outside this repo, forecast intervals, map filtering, notifications and consumer verification are excluded.
- Engineering self-check: new public ownership of daily event lists and starting state, shared numerical search and temporary test comparisons. No service, persistent state or new runtime dependency approved. Independent engineering review required.

## Discovery
- Single Gradle project, Java 8 source/target, JDK 17 verification, JUnit 4.13.2. The starting 55 tests pass in the default environment. Czech decimal formatting can break Place construction. README also lists obsolete Maven instructions.
- Sun and planet events mix elapsed time and local clock labels. Moon search covers 24 hours, refines on a different clock and misses short crossings. Existing sampling already steps by elapsed minutes and includes the end.
- Prague on 2026-03-29 returns sunrise near 05:45 instead of 06:46. Lord Howe on 2026-10-04 returns 05:28 instead of 05:58. A blanket shift would break Moon events before the change. Three crossings occur on real dates.
- PlanetPositionCalculator supplies Earth coordinates to the Sun. On 2024-03-31 at 12:00 UTC, Uranus and Neptune right ascensions differ from JPL by about 0.96° and 0.54°. Investigate across dates. Signed parsing affects 32 of 109 catalog stars. Old string results can conceal bad calculations.

## Architecture & Boundaries

### Module / Ownership Map
- Root calculators — immutable numeric positions at an Instant, sampled positions and daily astronomical events. Star support stays position and sampling only.
- domain — immutable location, body identities, numeric results, daily threshold states and events. Java 8 value types.
- utils — time and angle conversions, fixed catalogs and shared math. Keep orbital calculations in their existing owner unless research requires a reviewed change.
- One internal sampling path for all four calculators. A shared internal crossing search owns time bracketing and refinement. Each calculator supplies its own altitude, threshold or meridian function.
- Application — runnable example and display formatting. src/test — frozen references, provenance and assertions.

### Dependency Rules
- Calculators may use domain, utilities and shared numerical code. Domain values must be independent of calculators and presentation.
- Production uses Java 8 APIs and local data. No test resources, online lookups, host timezone, consumer classes or forecast rules. Tests may use JUnit and production entry points.
- Keep one implementation of each calculation. Temporary migration bindings must disappear by completion.

### Contracts / Interfaces Touched
- Location takes finite latitude [−90,90], longitude [−180,180] in degrees, north and east positive, and a required ZoneId. Same coordinates with different zones can select different days. Never infer zones from longitude. Reject null required inputs immediately with NullPointerException and invalid values with IllegalArgumentException.
- Position takes location, Instant and body where applicable. Return the observation instant and numeric values with units in names. Right ascension in hours [0,24), signed declination and altitude in degrees, azimuth clockwise from north [0,360). Use explicit absence for undefined directions, including azimuth at zenith/nadir and geographic poles. Preserve catalog identity and units. Sun and planet distance in AU, Moon in km. Moon phase angle 0–180° (0 full), illumination 0–100 percent, unrounded. Compare the old wrapped angle folded about 180°. Preserve star metadata and document magnitude units.
- Use geocentric equatorial coordinates of date for solar-system bodies. Preserve the existing geocentric direction projected onto the local horizon without refraction for altitude/azimuth. Document the lunar parallax distinction. Test fixed stars using supplied catalog directions without implied proper motion.
- Sampling takes start/end Instant and positive Duration. Include start and exact end once, including a partial last step. Equal bounds yield one sample. Reject reversed bounds and nonpositive steps before work. Never advance beyond the representable end. No observation state mutation.
- Daily calculation takes location and LocalDate, plus planet when applicable. Return date, ZoneId and an immutable chronological list of periods. A period is a maximal continuous interval of instants mapping to that date in the supplied zone. Each owns inclusive start, exclusive end, initial above/below states, threshold statuses and an immutable list of events ordered by Instant. Each event identifies threshold and upward/downward crossing, or upper meridian transit for planets. Keep every occurrence. No fake rise/set for a transit.
- Resolve periods using zone transitions and actual local dates. Merge contiguous pieces even when offsets differ. Ordinary 23/25-hour dates each have one period. A skipped date has explicit SKIPPED_DATE and zero periods. A midnight rollback can produce separate periods. Recompute the initial state immediately before each start, then apply any crossing at that start once. Exclude events at the end. A touch without a side change is not a crossing.
- In each period per threshold derive NORMAL for both directions in any order, NO_RISE for sets only, NO_SET for rises only, otherwise ALWAYS_ABOVE_HORIZON or ALWAYS_BELOW_HORIZON from state. Do not infer the start from NORMAL. No paired-event getters. Seattle's next-date astronomical dusk belongs to that next date.

### Invariants
- Preserve distinct instants during clock rollback, local date ownership, event direction and all legitimate repeated crossings. Identical instant and coordinates give identical positions across zones.
- All production changes follow the reference gate. Freeze expectations independently of the algorithm. No later redefinition to fit implementation output.

### Reuse Targets
- Reuse the raw helios/radecr, moonpos, nutation, sidereal and horizontal math where independently verified. Keep existing catalog lookup identities and Gradle wrapper.
- Use standard java.time rules. Maintain elapsed instant arithmetic throughout numerical search. Resolve civil dates only at the boundary. Never propagate horizon state through time owned by a different date.

### Deprecated / Do-Not-Replicate
- Remove mutable Observatory, legacy Place/Pole inputs, TimeZone conversions, manual DST helpers, mutable global tables, public presentation strings and old sampling overloads. No parallel legacy API. Retain needed sexagesimal parsing internally.
- Avoid fixed 24-hour days, noon-only proofs of polar states, hourly endpoint-only crossing detection, and rounding before comparison.

## Verification Commands
- Tests (non-e2e): `JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks`
- E2E (relevant set): none — no separate e2e suite.
- Build: `JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon build`
- Typecheck/Lint: none — compilation runs in build. No separate lint task.
- Boundary check: none — boundary conformance verified by the auditor against Architecture & Boundaries.
- Final additional checks: `JAVA_TOOL_OPTIONS='-Duser.language=cs -Duser.country=CZ -Duser.timezone=Europe/Prague' ./gradlew --no-daemon test --rerun-tasks` and `JAVA_TOOL_OPTIONS='-Duser.language=de -Duser.country=DE -Duser.timezone=Pacific/Auckland' ./gradlew --no-daemon test --rerun-tasks`. Run `./gradlew --no-daemon run` for the sample.

## Assumptions
- The target covers local dates 2000–2050, using the recorded timezone rules and an ideal unobstructed horizon. Preserve usability outside this range without an accuracy guarantee. Atmospheric conditions, terrain and future legal clock changes are outside the claim.
- Standard [USNO definitions](https://aa.usno.navy.mil/faq/RST_defs) apply. Solar center −50 arcminutes, twilight −6°, −12°, −18°. Moon threshold depends on horizontal parallax, apparent radius and 34 arcminutes refraction. Use the existing planet convention near −0.583° and upper meridian passage. Pin exact conventions and reference precision before acceptance.

## Affected Docs (likely)
- docs/agents/curated/reference-tests-spec.md owns **Reference Tests**. These are deterministic, offline tests against independently verified evidence. Define what qualifies, source selection, reproducibility, independence, acceptance, uncertainty, how to resolve conflicts and how to add or revise a case. Separate them from ordinary unit tests and comparisons to earlier output. Give one stable case ID as a worked pointer and a runnable selection. Name the JUnit classes with the ReferenceTest suffix.
- docs/agents/curated/astronomy-calculations-spec.md owns non-obvious calculation rules and consequential research findings. Capture each rule, rationale, authority or supporting case IDs, limits and rejected alternative only where needed. Cover day ownership, threshold conventions, directions, astronomical frames, time scales, model validity and singularities. Write concise tables or short sections. Keep low-level mechanics in code.
- Record durable research conclusions as they become current. Keep exact case inputs, expected numbers, source queries and tolerances in the frozen fixtures. Keep investigation history, measured errors and unresolved work in plan evidence. Do not copy rules into tests, comments or guides. Update each owner with the phase that changes its contract.
- README.md owns library usage and breaking migration examples. Root AGENTS.md routes to both specs and owns general verification commands. Link from README to the owners. Keep every path live.

## Phase 1: Research and freeze independent references

### Objective
Establish the evidence before testing library output. Research may take as many iterations as needed.

### In Scope
- Start from the independent per-issue research above. The phase implementer verifies the evidence against primary sources and expands it for each case. The separate phase auditor reproduces references and checks signs, units, frame, day selection, uncertainty and coverage. Record results with the plan. If new issues need separate research agents, have the parent coordinate those reviews serially before resuming the gate. Workers do not delegate.
- Use [USNO](https://aa.usno.navy.mil/data/api) and [JPL Horizons](https://ssd.jpl.nasa.gov/horizons/manual.html) or comparably documented independent sources. For precise events use second-resolution results or bracket and refine independent elevation/meridian data. Query adjacent UTC dates, convert by instant and select the location day. A fixed-offset table alone is insufficient on transition days. Verify publication and redistribution terms before storing derived data.
- Freeze compact offline cases keyed by ID. Include coordinates, zone, date or instant, source query/version, retrieval date, relevant time scale, reference frame, horizon, units, expected results, uncertainty and tolerance. Record timezone rules version for civil cases. Use [USNO solar equations](https://aa.usno.navy.mil/faq/sun_approx), [sidereal references](https://aa.usno.navy.mil/faq/GAST) and [calendar references](https://aa.usno.navy.mil/data/JulianDate) for separate checks.
- For each timed event require absolute instant difference plus reference uncertainty ≤60 seconds. Prefer reference uncertainty ≤5 seconds. Use minute tables as cross-checks. Resolve disagreements and reference rounding before freezing. Require exact event count, category, order, local date, offset and state. No percentage pass rule.
- Set separate numeric budgets from independent precision and sensitivity to event times. Record exact per-quantity limits before looking at candidate fixes. Compare circular angles by shortest distance. Reconcile all previously reported discrepancies and old solar fixtures. If evidence conflicts, expand research. Stop for user approval of any tolerance exception, replacement model, runtime dependency or material scope change, with measured error, cause, alternatives and cost.
- Include every named case below and every subsequent phase's cases. Add held-out cases chosen independently before fixes. Cover each body at 2000, intermediate decades and 2050, both solstices and equinoxes across the set, latitude bands near the equator, middle latitudes, polar circles and poles in both hemispheres, east/west and date-line sites. Include before/on/after each clock transition, ordinary controls, and dates bracketing polar transitions. Use a coverage table to identify omissions without a full Cartesian product.
- Establish the Reference Tests spec and link it from AGENTS.md. Record verified astronomical conventions in the calculation spec with evidence pointers. Identify which are reference conventions without claiming current production compliance. Add its route at creation.

### Out Of Scope
- Production edits, test-time network access and bulk copying provider outputs.

### Likely Files
- src/test/resources/astronomy/ and fixture validation tests under src/test/java/com/singulariti/os/ephemeris/. Review evidence under agents/plans/accuracy/. Both curated specs and AGENTS.md.

### Tests That Must Pass
- Reject missing required cases, duplicate IDs, missing provenance, invalid units, nonfinite values, inconsistent civil dates/offsets and events outside their period. Reject missing periods and spurious splits at ordinary DST changes. Validate chronology, state transitions and derived statuses including empty and skipped dates.
- Independently verify the following research anchors. Times are local rounded clues for sourcing, never exact expected seconds.
  - Prague 50.0755 N 14.4378 E, Europe/Prague. 2026-03-29 Sun 06:46–19:29, Moon set 05:31 then rise 15:24. 2026-10-25 Sun 06:40–16:52, Moon set 05:44 then rise 16:06. Include all twilight events.
  - Lord Howe 31.5558 S 159.1547 E, Australia/Lord_Howe, 2026-04-05 and 10-04. October Moon rise near 01:07 +10:30, Sun rise 05:58 +11. Santiago 2026-09-06 starts 01:00. Include Sydney, Chatham, Kolkata, Kathmandu, Phoenix, Kiritimati and Pacific/Apia 2011-12-30.
  - [Antarctica/Casey](https://data.iana.org/time-zones/tzdb/antarctica). On 2010-03-04 UTC, 13:00 begins local March 5, 15:00 resumes March 4 and 16:00 resumes March 5. Verify March 4 periods [March 3 13:00Z, March 4 13:00Z) and [March 4 15:00Z, 16:00Z). March 5 covers [March 4 13:00Z, 15:00Z) and [March 4 16:00Z, March 5 16:00Z). Verify both days against independent astronomy and zone rules.
  - Tromsø 69.649 N 18.955 E, Europe/Oslo. [2026-05-18](https://aa.usno.navy.mil/api/rstt/oneday?date=2026-05-18&coords=69.649,18.955&tz=2) set then rise. [2026-07-27](https://aa.usno.navy.mil/api/rstt/oneday?date=2026-07-27&coords=69.649,18.955&tz=2) set, rise, set. Include May 16 rise only and May 19 continuous daylight.
  - Tromsø 69.6492 N 18.9553 E, 2024 Moon [June 17](https://aa.usno.navy.mil/api/rstt/oneday?date=2024-06-17&coords=69.6492,18.9553&tz=2) double set, [June 29](https://aa.usno.navy.mil/api/rstt/oneday?date=2024-06-29&coords=69.6492,18.9553&tz=2) double rise, August 31 set 23:11 and rise 23:37.
- Review confirms frozen references for all required families, including later phases. No unresolved source disagreements. Audit both specs against sources and case IDs.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Keep the fixtures readable with Java 8 and JUnit 4. Keep source facts in one place. Record any newly discovered required cases before proceeding.

## Phase 2: Exercise the entire reference suite before fixes

### Objective
Prove what already works, what fails and what the old API cannot express. This phase is a mandatory stop before production changes until all evidence passes review.

### In Scope
- Implement all Reference Tests from phase 1, including the cases in phases 3–8. Use small test-only bindings to drive today's APIs against frozen expectations. Keep comparisons and cases independent of old types. Verify comparison sensitivity by perturbing expected direction, time past the limit, field sign, count and day in isolated test inputs.
- First run strict comparisons on every safely callable case. Inspect failures individually. While fixes are pending require exact agreement with a reviewed temporary list of failing case IDs and fields including reason. Unexpected failures and unexpected passes fail the gate. Never approve a fixture by matching legacy output. Do not suppress exceptions or skip tests.
- Where no API exists yet, test expected data and comparison behavior, demonstrate the old loss where possible, and track each missing binding explicitly by case and owning phase. For dangerous zero/negative steps use the new sampler tests as soon as its entry point exists. Do not start a known unbounded loop. Record the test scenario now.
- Have the independent audit check the full matrix, reproduce numerical evidence, verify failure classifications, record reviewed baseline and confirm no production diff. Expand research for ambiguous findings before any fix. Every future phase must retire its own missing bindings and expected failures, including incidental improvements. New defects need independent references before their fixes.

### Out Of Scope
- Production changes, ignored tests, new build tasks and tuning reference values to make the suite pass.

### Likely Files
- src/test/java/com/singulariti/os/ephemeris/, test resources, reference-tests-spec.md and phase evidence.

### Tests That Must Pass
- All fixture validation, all already-correct comparisons and exact known discrepancy accounting. Every case has a strict comparison or explicit unavailable-interface check. No unclassified failures. Current passing behavior includes normal sampling and zone independence for the same instant.
- Negative controls detect a missing third crossing, offset error during rollback, a 61-second timing error and incorrect signed declination. Verify the reference selection runs real cases with `./gradlew --no-daemon test --tests '*ReferenceTest' --rerun-tasks`.
- Check all prior tests for independent support. Record the replacement or deliberate removal of obsolete assertions, including two-part parsing and Seattle's next-date dusk. Preserve valid coverage.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
No fix before the reference gate passes. During each migration, run the affected comparisons strictly first and confirm the intended failure, then make them pass. If a new public entry point is required, bind its already verified cases before writing its calculation.

## Phase 3: Replace location, time and sampling inputs

### Objective
Provide immutable signed locations, precise civil boundaries and a shared elapsed-time sampler for the new API.

### In Scope
- Add the new location and internal shared sampler. Correct sidereal longitude sign for east-positive inputs, UTC conversion, date rollover and exact wrapping. Isolate remaining legacy callers during migration. Keep only necessary calendar and sidereal math.
- Specify precise local-day selection and skipped dates in the calculation spec. Tests for the new primitives start here. Exercise all four public sampling methods in phase 5.

### Out Of Scope
- Refactoring the old loops, keeping obsolete DST offsets or replacing astronomical models.

### Likely Files
- domain location and day values, utils/DateTimeUtils, shared sampler, associated tests and calculation spec.

### Tests That Must Pass
- Hemispheres, zero, ±90°, ±180° equivalence with identical zones, fractional offsets and invalid inputs including nonfinite values. UTC date differing from location date. First valid instant, overlap, skipped and split date rules in phase 1. Casey periods partition the timeline across both dates without gaps or duplicates.
- J2000 noon UTC equals JD 2451545.0. Test subsecond and pre-epoch instants, February 2000 and 2024, nonleap 2100 and December rollover. If retained, rounded calendar conversion carries date and weekday. Preserve documented Gregorian cutover where applicable.
- Prague rollback 2026-10-25 has two distinct 02:00 readings an hour apart. Local mean sidereal times near 03:11:21 and 04:11:30, within two seconds. Exact wrap in [0,24). Check east/west longitudes independently.
- Inclusive hourly samples on Prague transition dates number 24 and 26. Lord Howe April and October totals 26 and 25. Santiago 24. Ten-minute totals respectively 139, 151, 148, 142 and 139. Test a fractional step, oversize step, exact and partial endpoint, equality, reverse, zero and negative. Include both rollback instants.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Test civil boundaries and elapsed sampling independently. Preserve compilation while the old calculators still exist. Do not expose new compatibility adapters.

## Phase 4: Correct numeric astronomy and catalog inputs

### Objective
Resolve position errors independently of daily event search.

### In Scope
- Correct signed sexagesimal conversion, local horizontal transformations, orbital and lunar calculations, normalized equation of time and immutable catalog data. Investigate coefficient transcription, epochs, perturbations, light travel, parallax and time scale before attributing errors.
- Check every planet across the reference years and independent holdouts. If current formulas cannot meet the verified targets, research alternatives as deeply as needed. Present a measured comparison of the smallest correction and viable replacement with accuracy, licensing, runtime cost and maintenance. Obtain approval before replacing a model or adding a dependency.
- Keep catalog and numerical tables private from caller mutation. Reject Earth as observation target while retaining the Earth orbit internally. Bound iterative calculations and report nonconvergence explicitly.

### Out Of Scope
- New star motion model, new bodies, formatting repairs to APIs scheduled for removal.

### Likely Files
- Calculator numeric methods, utils math and catalogs, domain body values, related tests and calculation spec.

### Tests That Must Pass
- All four position families satisfy the frozen numeric limits. Solar March 19–22 2024 at 12 UTC crosses zero right ascension. Equation of time near −7.32 minutes on March 20 without a day jump. Check obliquity, nutation and distance where retained.
- Lunar new, full and both quarter phases, phase wrapping, near/far distances. March 29 2026 at 12 UTC near RA 148.48036°, declination +14.01856°, 381599 km, 86.62% illuminated. Verify position and projection separately.
- All seven observable planets, March 31 2024 noon UTC and dispersed epochs, inner and outer planets, near conjunction and opposition where applicable. Verify signed angles, distances and convergence.
- Validate all catalog entries and lookup ambiguity. Sirius −16:43 → −16.716667° and Mintaka −00:18 → −0.3° within catalog precision. Verify actual altitude/azimuth for southern stars and Polaris. Quadrants, near horizon, zenith, nadir, both poles and angular wrap. No undefined direction silently becomes zero. Repeated queries unaffected by caller mutations or locale.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Keep numerical results separate from output rounding. Recheck Sun results after any Earth orbit change. Record only stable research decisions in the calculation spec.

## Phase 5: Publish numeric positions and sampling

### Objective
Expose verified values through the new observation interfaces.

### In Scope
- Provide position and sampling methods on each calculator using the contracts above. Delegate to phase 3 sampling and phase 4 math. Keep daily event calculations out of position sampling. Migrate sample usage and test bindings for positions.
- Retain only temporarily necessary legacy paths for event work. Replace tests of obsolete string padding and coordinate constructor conventions with numeric precision, validation and locale independence.

### Out Of Scope
- Day event discovery and consumer migration.

### Likely Files
- Four calculators, domain position types, shared sampler, Application and position/reference tests.

### Tests That Must Pass
- Repeat phase 3 sampling cases through each calculator. Every sample equals a direct observation at the same instant. Same instant through different zones gives identical numbers. No earlier result changes. Check units, metadata, raw precision, input errors, immutable collections and Earth rejection.
- Ten-minute Moon samples over four days spanning both DST directions have correct cadence and endpoints. No daily event search runs for each sample. Verify by code review and a representative run.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Use a single raw calculation per observation. Do not reconstruct numbers from rendered output. Keep the sample buildable throughout.

## Phase 6: Deliver complete daily solar events

### Objective
Find all solar and twilight crossings within the location date, including grazing polar days.

### In Scope
- Add immutable daily results and threshold states. Use elapsed instants and refine crossings with the verified position functions. Check extrema between coarse samples so two close crossings cannot hide behind equal endpoint signs. Distinguish a tangency from a sign change. Reuse the search for later bodies.
- Search each phase 3 period independently, classify direction using both sides of a candidate and avoid duplicates at segment boundaries. Derive statuses from the complete sequence. Retire solar pair paths and migrate sample and tests.

### Out Of Scope
- Forecast night ownership, terrain and weather-specific corrections.

### Likely Files
- SunPositionCalculator, internal crossing search, domain daily results, Application, solar and search tests, calculation spec.

### Tests That Must Pass
- All phase 1 solar references at all four thresholds, including all clock changes and adjacent controls. Exact ordered counts, states, date and offset. Validate initial state plus crossings reconstructs the state through the day independently of requesting adjacent dates.
- Tromsø May 18 starts above, sets and rises. July 27 has three events with the last sunset before midnight. Longyearbyen 2026-12-21 has no sunrise or civil dawn but nautical and astronomical crossings. Include stable polar day and darkness, southern counterparts, Stockholm, Singapore, New York and Seattle next-day dusk.
- Search tests include two close crossings, a tangent, a crossing exactly at start, exactly at end and on a shared sample boundary. Separate Apia's skipped date from real polar days. In Casey, test a threshold change in the excluded interval and verify fresh initial state on reentry. Repeat period ownership checks for Moon and planet events in phases 7 and 8.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Verify event direction on both sides and compare to independent times. Self-consistency alone cannot certify accuracy.

## Phase 7: Deliver complete daily Moon events

### Objective
Use distance-dependent lunar crossings for the whole civil day.

### In Scope
- Apply the shared search with lunar altitude and distance at each evaluation. Include the last partial interval. Replace Moon pair output and migrate sample and tests.

### Out Of Scope
- Application-specific Moon phase labels or representative sampling policies.

### Likely Files
- MoonPositionCalculator, shared event logic if needed, Application, Moon tests and calculation spec.

### Tests That Must Pass
- All phase 1 Moon references, including both three-event dates and the short Tromsø interval. Prague and Lord Howe before and after the offset changes.
- New York 2023-03-12 set only and 2023-11-05 rise near 23:36 in the 25th hour. London 2024-10-27 rise in the second 01:00 hour. Use Europe/London and America/New_York with explicit coordinates from the reference set.
- Longyearbyen January 2024 days 3, 6, 16, 19 respectively NO_RISE, always below, NO_SET, always above. Validate real initial states even without events. Verify no following-day event leaks into a short day.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Check parallax and semidiameter conventions against the independent source. Never copy a fixed solar correction to the Moon.

## Phase 8: Deliver daily planet events

### Objective
Correct planetary rise, upper transit and set without shifting pre-transition events.

### In Scope
- Use the common day contract and crossing search. Find upper meridian passages independently of altitude peaks. Include every in-day transit even when no horizon crossing exists. Replace legacy planet event paths and update sample and tests.

### Out Of Scope
- Transit-based pairing across dates and new catalog objects.

### Likely Files
- PlanetPositionCalculator, shared event types and math as needed, Application, planet tests and calculation spec.

### Tests That Must Pass
- All seven planets, normal, polar, fractional-offset and DST cases. Test meridian angle wrap without spurious lower transit, repeated or absent transit where supported by verified references.
- Prague Mars March 31 2024 rise about 05:47, transit 11:00, set 16:14. October 27 transit about 05:36 and set 13:34. The rise at about 22:36 on October 26 stays on that date with its original offset. Include all additional crossings belonging to either day.
- Earth remains usable for solar calculations and rejected as an observation target across all new methods.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Separate orbit errors from clock errors using the numeric position controls. Retire every remaining temporary discrepancy and missing binding.

## Phase 9: Remove obsolete surface and certify the release

### Objective
Leave one documented calculation API and one permanent reference suite.

### In Scope
- Delete remaining unused legacy entry points, old mutable models, presentation helpers and temporary test bindings or discrepancy lists. Update the runnable example, README migration guidance, curated specs and AGENTS.md links. Remove stale Maven and JaCoCo directions.
- Independently review final references and held-out comparisons. Report worst errors by body and event, cases tested, source limitations, any explicitly approved exceptions and supporting evidence under the plan area. Keep measured results out of standing specs.

### Out Of Scope
- Publishing artifacts, changing another repository or introducing CI infrastructure.

### Likely Files
- src/main and src/test library packages, Application, README.md, AGENTS.md, both curated specs and plan evidence.

### Tests That Must Pass
- Run strict Reference Tests without allowances. Every case is bound and exercised. Confirm no skipped cases or undisclosed exceptions. Verify all body types through the final public API, raw numeric outputs, exact dates and states, independent event budgets and held-out inputs.
- All three verification environments and sample run succeed. Review public surface against Architecture & Boundaries. Verify links, stable case IDs, source reproducibility and examples against actual outputs.

### Regression Tier
- full

### Scoped E2E Command
- none — no e2e coverage relevant to this phase

### Implementer Handoff
Reconcile removed tests with the case inventory. A removed legacy API must not erase a still-relevant calculation check.

## Deferred Work & Accepted Tradeoffs
- Deferred: consuming application changes until its separate migration. A clean API avoids two implementations but breaks existing callers. Retaining paired getters would still lose real events.
- Deferred: new runtime dependencies, replacement astronomy models or changes to the accuracy target require a separate user decision when evidence warrants it. Further research is in scope. Never silently widen a limit or drop a difficult case.
- Design choice: daily results expose periods. Callers must iterate them, usually once. A single interval would misassign Casey events. Filtering events alone would carry the wrong starting state across a gap.
- Accepted tradeoff: worldwide modern reference coverage costs research time. The 2000–2050 interval keeps the work bounded. Earlier and later dates lack certification. A short forecast-only window would omit useful historical regressions.
- Accepted tradeoff: shared sampling and crossing logic touch multiple calculators. Full regression runs cost more but catch shared failures. Implement directly for the new surface instead of refactoring retiring loops.
- Accepted tradeoff: temporary exact discrepancy accounting permits the tests-first sequence with passing phase gates. It costs review effort and can conceal a changed failure within one field. Review actual deltas, keep strict checks available, and remove all allowances. Ignoring failing tests would lose evidence.

## Final Checks
- Full non-e2e suite and build pass. E2E relevant set is empty. No separate manual e2e suite exists. Run the pinned locale checks and sample.
- Reference selection passes offline with every required case exercised. Check worst errors including uncertainty, all event counts, no unapproved exceptions and no missing bindings.
- Verify no consumer edits, runtime data services or leftover compatibility API. Reconcile project docs against the implementation. Confirm both specs are reachable and distinct.
