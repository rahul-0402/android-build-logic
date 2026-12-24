# Changelog

Versions are git tags. JitPack builds each tag into
`com.github.rahul-0402.android-build-logic:convention:<tag>` and `:catalog:<tag>`.

## v1.1.0

Screenshot tests, ABI checks, and a publishing fix found while publishing compose-design-system.

### Added
- `convention.android.screenshot` — Roborazzi screenshot tests on Robolectric with native graphics and hardware rendering. Goldens live in `src/test/screenshots`; `recordRoborazziDebug` writes them, `verifyRoborazziDebug` compares. A plain `test` run renders without comparing.
- Catalog: Roborazzi 1.82.0, Robolectric 4.18.1, JUnit 4.13.2 with the JUnit 5 vintage engine, Compose `ui-test-junit4` / `ui-test-manifest`.
- `buildHealth` treats the Roborazzi and Robolectric artifacts each as one family, like Compose.
- `convention.android.abi` — `apiDump` / `apiCheck` for an Android library's public ABI, in the binary-compatibility-validator `.api` format. `apiCheck` runs as part of `check`. Works with AGP's built-in Kotlin, which the Kotlin Gradle plugin's `abiValidation` doesn't see yet.
- Catalog: binary-compatibility-validator 0.18.2, kotlin-metadata-jvm, ASM 9.11.1, java-diff-utils 4.12 (the ABI convention's worker classpath).

### Fixed
- `convention.publishing` publishes the versions the build resolved for BOM-managed dependencies. Before, the POM and the Gradle metadata's API variant listed Compose artifacts without a version, so a consumer without the same Compose BOM couldn't compile against the library. `scripts/check-published-versions.py` checks this in CI.

### Built against
AGP 9.5.3 · Kotlin 2.5.0 · Gradle 9.9.4 · Compose BOM 2026.12.00

## v1.0.0 — 2026-12-18

First release.

### Plugins
- `convention.android.application`, `convention.android.library`, `convention.android.compose`, `convention.jvm.library` — SDK levels (compileSdk 37.2, minSdk 26, targetSdk 37), Java 17, Kotlin options, Compose setup
- `convention.spotless` — ktlint formatting for root scripts and build-logic sources
- `convention.dependency.analysis` — `buildHealth` fails on unused, undeclared or misdeclared dependencies
- `convention.coverage` — merged Kover report with a minimum line coverage (`coverage.minLines`)
- `convention.publishing` — Maven Central publishing with sources and javadoc jars

### Applied by every module convention
- Spotless + ktlint, Android Lint with a shared config and optional per-module baselines
- JUnit 5 with coroutines-test and Turbine
- Kover coverage and dependency analysis

### Tooling
- `scripts/new-module` creates convention-wired modules
- Version catalog published alongside the plugins
- Gradual adoption switches: `spotless.ratchetFrom`, `dependencyAnalysis.severity=warn` — see [docs/adopting.md](docs/adopting.md)

### Built against
AGP 9.5.3 · Kotlin 2.5.0 · Gradle 9.9.4 · Compose BOM 2026.12.00
