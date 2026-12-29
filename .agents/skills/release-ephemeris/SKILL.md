---
name: release-ephemeris
description: Release Ephemeris locally with an automatic version bump and distribute its JAR to the sibling SkyAccuracy backend. Use when asked to release the library or update its backend JAR.
---

# Release Ephemeris

Run from the library root with JDK 17. For a version estimate or dry run,
only inspect and report. Never push, publish to a registry or deploy.

## Choose the version

1. Read `version` in `build.gradle`. Locate the single `ephemeris-*.jar`
   in `../weather-forecast-checker/libs/`. Stop before changes if the
   target is missing, ambiguous or locally modified. Preserve unrelated work.
2. Compare HEAD with the latest release tag on this branch (`vX.Y.Z` or
   `X.Y.Z`). Review public signatures, behavior and implementation changes.
   Without a tag, use the backend JAR's version and API as the baseline.
   Inspect it with `jar tf` and `javap -public -classpath`. Check documented
   contracts and history for behavior changes that signatures cannot show.
3. Strip `-SNAPSHOT` and fill a missing patch with zero. Bump the baseline
   automatically, highest applicable rule first. Reset lower components to zero.
   - Major for incompatible API or behavior changes.
   - Minor for compatible new functionality.
   - Patch for compatible fixes or internal improvements.

Skip a new release if the library is unchanged. For distribution of an
already tagged HEAD, reuse that version. Never overwrite a release tag.

## Build and distribute

1. Require a clean library tree so the release commit matches the build.
   For a new release, change only `version` in `build.gradle`.
2. Run `./gradlew --no-daemon clean build --rerun-tasks`. Require passing
   tests and a readable `build/libs/ephemeris-<version>.jar`. Stop on failure.
3. For a new release, commit only the version change and tag that commit
   `v<version>` locally.
4. The backend loads every JAR in `libs/`. Copy the exact built JAR to a
   temporary non-JAR file there. Verify SHA-256 against the build before
   renaming it to the release filename and removing the previous JAR if
   its name differs. If removal fails, delete only the new JAR and only
   if its SHA-256 still matches the build. Report both paths and any
   cleanup failure. Retry only after successful cleanup.
5. Verify exactly one Ephemeris JAR remains with the expected name and
   checksum. Leave backend changes uncommitted.

Report the baseline, version, reason, breaking changes, build result,
commit, tag, destination and checksum. Distinguish a local release from
successful delivery. On delivery failure, retry the same tagged version.
Leave backend source, tests, builds and migration to the backend owner.
