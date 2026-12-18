# Changelog

Versions are git tags. JitPack builds each tag into
`com.github.rahul-0402.android-build-logic:convention:<tag>` and `:catalog:<tag>`.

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
