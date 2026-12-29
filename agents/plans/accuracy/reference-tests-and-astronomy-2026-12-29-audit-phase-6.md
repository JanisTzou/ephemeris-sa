# Phase 6 audit

No open findings. Retry passed 8 affected tests and retained 56 passes, no skips. See [verification](reference-tests-and-astronomy-2026-12-29-verify-phase-6.md).

[x] Medium — `CrossingSearch.java:47–55,69–80`. For seconds x from period start, `x * (x + 1800)` is zero at both the previous sample and start. The search missed the upward crossing at start.

Fix verified: An earlier sample brackets the preceding turn. `startCrossingAfterAnotherRootAtPreviousSample` checks both signs, initial state, count, exact time and direction.

The 84 solar cases check all thresholds, state reconstruction, offsets, order and periods. Casey reentry, skipped dates, tangencies and close pairs have direct checks. CivilDay and verified coordinates are reused. The search and domain have no forbidden dependencies. No duplicate solar pair path or frozen data change.
