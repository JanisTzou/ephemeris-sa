# Phase 1 verification

Full regression passed on JDK 17. All 59 tests passed. No skips or baseline failures.

- HEAD `84507035fab8e9f416b1ba8df6e90af392135c89`
- Diff including untracked file hashes, SHA-256 `659c7e5dbc8c96286f4239e43abae5b11114f94ba0f7b20d4362faabf7d3ffdb`
- `JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks` exited 0.
- Logs `/tmp/reference-tests-and-astronomy-phase1-pv3NHx/test.log` and `/tmp/reference-tests-and-astronomy-phase1-pv3NHx/cases.log`
