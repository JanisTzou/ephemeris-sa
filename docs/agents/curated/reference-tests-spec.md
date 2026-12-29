# Reference Tests

A Reference Test compares a public result or a numerical control with
independent frozen evidence.
It runs offline. Use the JUnit suffix `ReferenceTest`. Unit tests of validation,
immutability, analytic functions and comparisons to earlier output serve other purposes.

Run the comparisons from the repository root with
`./gradlew --no-daemon test --tests '*ReferenceTest' --rerun-tasks`.

`AstronomyReferenceTest` covers the public calculators, catalog and controls.
`TimeReferenceTest` also checks the civil periods and elapsed samples directly.

## Evidence

Use [astronomy fixtures](../../../src/test/resources/astronomy/). Join rows by ID,
site and body. [Source settings](../../../src/test/resources/astronomy/sources.properties)
apply to every row in the relevant family. See [calculation conventions](astronomy-calculations-spec.md)
for frames and definitions.

Prefer a primary ephemeris with enough precision to resolve the event.
Bracket both sides in elapsed time, including neighboring UTC dates, then
select by instant. Fixed offsets cannot represent a changing local day.
Use rounded tables only to check plausibility. For a supplied catalog use
the original literals and independent arithmetic. Contract examples use
exact calendar, geometric or elapsed-time identities.

For example, find `Sun-prague-2026-03-29` in
[days.tsv](../../../src/test/resources/astronomy/days.tsv), join `prague` to
[sites.tsv](../../../src/test/resources/astronomy/sites.tsv), and read the
ordered crossings with their own offsets. Run the fixture checks with
`./gradlew --no-daemon test --tests '*FixtureValidationTest'`.

## Acceptance

- Compare periods, initial states, statuses, event types, direction, count,
  order, local date and offset exactly. Add reference uncertainty to the
  absolute instant difference before applying the time limit.
- Apply numeric limits to unrounded absolute errors in the recorded units.
  Use shortest distance for circular values. Convert RA hours to degrees
  for position comparisons. Missing directions must match exactly.
  No averaging, percentage allowance or exemption for held-out cases.
- A mismatch requires checking coordinates, time scale, frame, units,
  threshold, precision and day ownership. Resolve conflicts with another
  independent calculation at higher resolution. Keep unresolved cases
  out of approval. Never choose by agreement with the library.

## Adding or revising evidence

1. Choose stable IDs and held-out inputs before examining candidate output.
   Record the query, retrieval date, release, rights, input, units, zone
   rules, conventions, uncertainty and limits. Retain the derivation with
   the plan. No runtime queries.
2. Independently reproduce the values, including direction and state on
   both sides of crossings. Explain any corrected evidence and obtain
   approval for exceptions before changing a limit.
3. Review added and removed IDs. Refresh the SHA-256 inventory over the
   reviewed UTF-8 TSVs and source settings with LF endings. Re-run fixture
   checks and affected comparisons. A checksum guards the reviewed set,
   it cannot establish that a new value is correct.
