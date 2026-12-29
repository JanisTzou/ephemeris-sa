# Phase 2 verification

Full regression passed on JDK 17. All 63 tests passed. No skips or baseline failures.

- HEAD `f6020f81bd0331b0027ba9339b253a7e7437be2f`
- Diff including untracked file hashes, SHA-256 `e1daacf9b3c4e3f8fa29ff75375b0f9d53390b61e049b1af5d1353423f7fd2d1`
- `JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks` exited 0.
- Logs `/tmp/reference-tests-and-astronomy-phase2-lYcT32/test.log` and `/tmp/reference-tests-and-astronomy-phase2-lYcT32/cases.log`
