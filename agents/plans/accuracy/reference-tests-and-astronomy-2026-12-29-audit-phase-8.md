# Phase 8 audit

No findings. [Verification](reference-tests-and-astronomy-2026-12-29-verify-phase-8.md) passed 65 tests with no skips.

- All seven planets use the shared civil periods and crossing search. The sine of the hour angle crosses upward at upper transit across the wrap. Lower transits cross downward and are omitted. Transits carry no threshold and leave horizon state unchanged.
- Strict checks cover 241 days and 670 events, including Prague offsets, two Mars transits on Casey March 5, fresh Casey reentry state and no Saturn transit on Lord Howe October 4. They compare period bounds, initial states, statuses, count, order, date, offset and timing. No allowances remain.
- Earth stays available to solar calculations. All planet entry points reject Earth, including events on skipped dates. Dependencies, immutable results and example formatting respect the plan. No duplicate search or legacy event path added.
