# Adopting the conventions in an existing project

Turning every check on at once in a project with 40 modules and years of history fails the first build in a few hundred places, and the migration stalls. This guide adopts the conventions one layer at a time, so `main` stays green after every step. Each step is one PR.

## 0. Before you start

- Gradle 9.x and AGP 9.x. The conventions use AGP 9's built-in Kotlin, so projects on AGP 8 upgrade AGP first, as its own change.
- Note your current `compileSdk`/`minSdk`/`targetSdk`. The conventions set them from [`AndroidConfig.kt`](../build-logic/convention/src/main/kotlin/dev/rahulghag/buildlogic/AndroidConfig.kt). If yours differ, decide whether to move to these values or fork the constants. Don't let the migration quietly change your `minSdk`.

## 1. Import the catalog and plugins, apply nothing yet

Add the JitPack repository, the `resolutionStrategy` mapping and the catalog import from the [README](../README.md#using-the-conventions-in-another-project) to `settings.gradle.kts`. If you already have a `libs` catalog, import the published one under a different name first (`create("conventionLibs")`) and merge later. Declare the underlying plugins `apply false` in the root `build.gradle.kts`.

**Done when:** the build is unchanged and still green. Nothing uses the conventions yet.

## 2. Move modules over, leaf modules first

Start with modules that nothing depends on (features), then work inward to `core` modules. For each module:

1. Replace `com.android.library` + `kotlin-android` + the `android { … }` boilerplate with `convention.android.library` (and `convention.android.compose` if it has UI).
2. Keep only what's specific to the module: `namespace`, its dependencies, anything unusual.
3. Build it. Differences show up as compile errors, not runtime surprises: the most common are the Java 17 target and the module-derived `resourcePrefix` (see step 4).

Migrating 5–10 modules per PR keeps reviews readable.

## 3. Formatting without a mass reformat

The module conventions apply Spotless right away. In a large codebase, check only what changes:

```properties
# gradle.properties: only files changed since origin/main are checked
spotless.ratchetFrom=origin/main
```

Code gets formatted as people touch it. When most files are clean, run `./gradlew spotlessApply` once in its own commit, add that commit to `.git-blame-ignore-revs`, and remove the ratchet.

## 4. Lint: freeze the old, block the new

```bash
./gradlew updateLintBaseline
```

This writes a `lint-baseline.xml` per module with every existing issue. From then on only new issues fail the build. Copy [`config/lint/lint.xml`](../config/lint/lint.xml) to get the shared severities. Both files are optional: without them lint runs with AGP defaults.

If lint now reports `ResourceName` issues, that's the `resourcePrefix` the library convention sets. Either rename the resources (best done module by module) or baseline them.

## 5. Dependency health in warn mode

```properties
# gradle.properties
dependencyAnalysis.severity=warn
```

`./gradlew buildHealth` now lists problems without failing. Work through `build/reports/dependency-analysis/build-health-report.txt` in small PRs. Unused dependencies are the quick wins; `api` vs `implementation` fixes pay off most in incremental build time. Remove the property when the report is empty, so it fails from then on.

## 6. Tests and coverage

- Existing JUnit 4 tests keep compiling only if JUnit 4 stays on the classpath. Add `testImplementation("junit:junit:4.13.2")` and `testRuntimeOnly("org.junit.vintage:junit-vintage-engine")` to modules that still have them, and migrate to JUnit 5 as you touch them.
- Add the root `convention.coverage` plugin and `kover(projects.…)` for each module. Set `coverage.minLines` to **today's** number (run `./gradlew :koverXmlReportCoverage` and read it), not a target. The gate exists to stop coverage from dropping. Raise it when it has clearly moved up.

## 7. CI

Copy [`.github/workflows/ci.yml`](../.github/workflows/ci.yml). Its steps map one to one to the checks above, so you can enable them in the same order you adopted the conventions.

## Rollback

Every step is a normal PR touching build files only. Reverting one restores the previous build. Nothing in the conventions changes runtime behaviour of the app apart from SDK levels, so check `AndroidConfig.kt` against step 0.
