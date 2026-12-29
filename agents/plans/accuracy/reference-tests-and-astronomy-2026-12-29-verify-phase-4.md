# Phase 4 verification

Full regression passed on JDK 17. All 68 tests passed. No skips or baseline failures.

- HEAD `12a79a94d6e7fb203c4e4439e1e232cbfae34ea8`
- Diff including untracked file hashes, SHA-256 `436f8da1684f79fd85d41916ecc6afbad23c883d4eaf080a9e67268d0aa4641a`
- `JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks` exited 0.
- Logs `/tmp/reference-tests-and-astronomy-phase4-HxAl0O/test.log` and `/tmp/reference-tests-and-astronomy-phase4-HxAl0O/cases.log`

## Retry 1

Same HEAD. Diff SHA-256 `74b0b6cd843b6af07bfc6105a356c4eba5ff0bdf7095432ea76116294eabd5f1`.

CollectionUtils.java changed exceptions for missing and ambiguous lookups. CollectionUtilsTest.java, PlanetCatalogTest.java and StarCatalogTest.java changed. Both calculator tests and AstronomyReferenceTest also call these lookups.

`JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC' ./gradlew --no-daemon test --rerun-tasks --tests '*CollectionUtilsTest' --tests '*CatalogTest' --tests '*StarPositionCalculatorTest' --tests '*PlanetPositionCalculatorTest' --tests '*AstronomyReferenceTest'` exited 0.

23 passed, replacing 21 earlier results and adding two. Retained 47 unaffected passes. All 70 passed, none skipped or unresolved. Logs `/tmp/reference-tests-and-astronomy-phase4-retry1-c29tBO/test.log` and `/tmp/reference-tests-and-astronomy-phase4-retry1-c29tBO/cases.log`.
