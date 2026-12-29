# Phase 7 audit

No findings. [Verification](reference-tests-and-astronomy-2026-12-29-verify-phase-7.md) passed all 65 tests with no skips.

- Reviewed 88 Moon days with 150 events. The reference checks cover period bounds, initial states, statuses, order, directions, local dates, offsets and timing. All 123 Moon allowances are gone. Frozen expectations are unchanged.
- Cases include Tromsø repeated and close crossings, Longyearbyen polar states, both clock changes in Prague and Lord Howe, New York short and long days, London rollback and Apia. The Casey test site changes state in the excluded interval on March 4.
- The calculator rejects nulls and uses the shared civil periods, crossing search and projection. Each evaluation uses current lunar distance for parallax and semidiameter. No fixed day length, paired Moon API, new dependency or presentation code in the calculation.
