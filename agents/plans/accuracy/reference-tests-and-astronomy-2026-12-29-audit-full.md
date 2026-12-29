# Final audit · 2026-12-29

No findings. Reviewed all nine phases from `84507035` through `55a99b0`.
[Final verification](reference-tests-and-astronomy-2026-12-29-verify-full.md)
passed 51 tests with no skips in each of the three environments. Build and
sample passed. No separate E2E suite or boundary command.

## Evidence and coverage

- Phases 1–2 changed no production code. Checked the derivation, source settings,
  [independent reproduction](reference-tests-and-astronomy-2026-12-29-audit-phase-1.md)
  and [legacy inventory](reference-tests-and-astronomy-2026-12-29-legacy.md).
  Phase 1 fixtures and limits remain unchanged. The temporary ledger is gone.
- The strict comparisons cover all 762 cases, including held-out inputs.
  Negative controls exercise missing crossings, direction, time, offset,
  date and sign. The [release report](reference-tests-and-astronomy-2026-12-29-release.md)
  covers 1,356 events and 165 positions. The largest event error including
  uncertainty was 17.779 s. Finite coverage cannot guarantee every location
  or predict weather, terrain and future zone rules.

## Boundaries

- Phases 3–5 use signed locations, explicit zones and immutable numeric results.
  All calculators share elapsed sampling. Positions use the instant and
  coordinates independently of zone. Checked angle units, missing azimuth,
  phase, catalog identity, invalid inputs and bounded orbital iteration.
  Solar calculations reuse the Earth orbit. The existing lunar and planetary
  calculations, shared frame and horizon projection have no competing paths.
- Phases 6–8 share civil periods and crossing refinement. Checked offset
  transitions, Casey reentry, skipped dates, close crossings, tangency,
  inclusive starts, exclusive ends and status reconstruction. Lunar limits
  use current distance. Upper transits leave horizon state unchanged.
- Phase 9 leaves domain values independent of calculators and presentation.
  Production uses Java 8 APIs and local data. No runtime fixtures, host zone,
  legacy observers, paired event methods, consumer changes or new dependencies.
  Formatting stays in the sample. README migration examples, AGENTS.md routes
  and both specifications match the public API. No further doc changes suggested.
