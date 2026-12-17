# Roadmap

Goal: one place for the Gradle conventions every Android project of mine starts from, so a new module is three lines of config instead of eighty.

## Milestone 1 — Conventions
- [ ] Gradle wrapper, version catalog, included `build-logic` build
- [ ] Convention plugins: Android application, Android library, Compose, JVM library
- [ ] Sample app + sample feature module that use only the conventions
- [ ] GitHub Actions CI: build, unit tests, lint

## Milestone 2 — Code quality
- [ ] Spotless + ktlint convention, enforced in CI
- [ ] Android Lint baseline and shared lint config
- [ ] Dependency guard / dependency analysis for unused or leaking dependencies

## Milestone 3 — Testing
- [ ] Unit test convention (JUnit 5, Turbine, coroutines-test)
- [ ] Test coverage with Kover, report published on PRs

## Milestone 4 — Release
- [ ] Module generator script (`./scripts/new-module feature:profile`)
- [ ] Publishing convention for libraries (Maven Central)
- [ ] Docs: how to adopt these conventions in an existing project
- [ ] v1.0.0 release
