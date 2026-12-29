# Phase 4 audit

No open findings. 23 affected tests passed and 47 unaffected passes retained. See [verification](reference-tests-and-astronomy-2026-12-29-verify-phase-4.md).

- [x] Medium — `utils/PlanetCatalog.java:31–32`, `utils/StarCatalog.java:160,165`, `utils/CollectionUtils.java:32–33`. Unknown and ambiguous lookup arguments threw `IllegalStateException`. Callers handling the planned `IllegalArgumentException` missed these input errors.
  Fix verified: The shared collector throws `IllegalArgumentException` with distinct missing and ambiguous messages. Catalog tests also check null rejection and lookup identities.

## Evidence

The strict output matches all 1,488 remaining fields. Compared with phase 3, 318 numeric and 81 daily failures cleared. The six new phase 8 failures match [the numerical record](reference-tests-and-astronomy-2026-12-29-numeric.md). No change to frozen inputs or budgets.

The existing Kepler and lunar methods own the calculations. The periodic terms have a published source and comparison against PLAN94. Solar positions reuse the Earth orbit. Shared frame and projection functions cover nutation, sidereal time and undefined azimuth. Catalog data and coefficient arrays cannot be mutated by callers. Iterations are bounded and failure is explicit.

The changes use Java 8 and local data. No new dependency or duplicate solver. The old daily methods remain temporary. Probe brackets check local timing only. Event discovery belongs to phases 6–8.
