# Roadmap

Goal: one place for the Gradle conventions every Android project of mine starts from, so a new module is three lines of config instead of eighty.

## Milestone 1 — Conventions
- [x] Gradle wrapper, version catalog, included `build-logic` build
- [x] Convention plugins: Android application, Android library, Compose, JVM library
- [x] Sample app + sample feature module that use only the conventions
- [x] GitHub Actions CI: build, unit tests, lint

## Milestone 2 — Code quality
- [x] Spotless + ktlint convention, enforced in CI
- [x] Android Lint baseline and shared lint config
- [x] Dependency analysis for unused or leaking dependencies

## Milestone 3 — Testing
- [x] Unit test convention (JUnit 5, Turbine, coroutines-test)
- [x] Test coverage with Kover, report published on PRs

## Milestone 4 — Release
- [x] Module generator script (`./scripts/new-module feature:profile`)
- [x] Publishing convention for libraries (Maven Central)
- [x] Publish the convention plugins themselves (JitPack, versioned tags) so other repos can apply them without copying `build-logic/`
- [x] Docs: how to adopt these conventions in an existing project
- [x] v1.0.0 release
