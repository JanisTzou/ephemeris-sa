# Phase 6 verification

Full regression passed on JDK 17. All 63 tests passed. No skips or baseline failures.

- HEAD `877e9d17b791694b4d1bd61466706f42c2699d1f`
- Diff including untracked file hashes, SHA-256 `c399baaa96c0ff63835b0598b1fee8ff1d84e385ee116f3cc174649098a2847e`
- `JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks` exited 0.
- Logs `/tmp/reference-tests-and-astronomy-phase6-wpaC0x/test.log` and `/tmp/reference-tests-and-astronomy-phase6-wpaC0x/cases.log`

## Retry 1

Same HEAD. Diff SHA-256 `f8225f2c33549b822664256457596fb269829b4956f5e4c1036a4ef0cdd839fd`.

CrossingSearch.java and CrossingSearchTest.java changed. The solar calculator is the only production caller. Solar and reference tests exercise that path.

`JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks --tests '*CrossingSearchTest' --tests '*SunPositionCalculatorTest' --tests '*AstronomyReferenceTest'` exited 0.

8 passed, replacing 7 earlier results and adding one. Retained 56 unaffected passes. All 64 passed, none skipped or unresolved. Logs `/tmp/reference-tests-and-astronomy-phase6-retry1-tlMzLX/test.log` and `/tmp/reference-tests-and-astronomy-phase6-retry1-tlMzLX/cases.log`.
