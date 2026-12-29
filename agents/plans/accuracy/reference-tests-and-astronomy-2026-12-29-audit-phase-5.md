# Phase 5 audit — Publish numeric positions and sampling

No findings. [Full verification](reference-tests-and-astronomy-2026-12-29-verify-phase-5.md) passed 65 tests with no skips.

- All four calculators delegate to one elapsed sampler. Each call computes a direct observation without a daily search. Positions reuse the existing orbital, lunar, sidereal and horizontal calculations. Formatting stays in Application. Domain results have final fields and only Java 8 and domain dependencies.
- AstronomyReferenceTest compares 165 observations with frozen values and checks every field across zones. All four calculators exercise 18 sampling cases, including exact endpoint and cadence checks for 571 spring and 583 autumn observations. Each sample is compared with a direct calculation.
- PositionApiTest and catalog checks retain identity, units, motion, precision and input coverage after removing the old string and observer mutation tests. The sample uses the new API.
- Frozen evidence is unchanged. The 1,301 remaining temporary entries cover only daily results in phases 6–8.
