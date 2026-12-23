# android-build-logic

[![CI](https://github.com/rahul-0402/android-build-logic/actions/workflows/ci.yml/badge.svg)](https://github.com/rahul-0402/android-build-logic/actions/workflows/ci.yml)

Gradle convention plugins, a shared version catalog and a CI setup for multi-module Android projects.

In a project with 30+ modules, every `build.gradle.kts` used to repeat the same 60–80 lines: SDK levels, JVM target, Compose setup, test dependencies. One module would drift, and you'd find out when the release build broke. This repo moves all of that into a handful of plugins, so a module declares *what* it is and nothing else:

```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.compose)
}

android {
    namespace = "dev.rahulghag.sample.greeting"
}
```

## Plugins

| Plugin id | Use it for | What it sets up |
|---|---|---|
| `convention.android.application` | The app module | compileSdk / minSdk / targetSdk, Java 17, Kotlin compiler options |
| `convention.android.library` | Feature and core Android modules | Same as above, plus a module-derived `resourcePrefix` |
| `convention.android.compose` | Any Android module with UI | Compose compiler, Compose BOM, tooling, optional stability reports |
| `convention.android.screenshot` | Modules with screenshot tests | Roborazzi on Robolectric (native graphics), goldens in `src/test/screenshots` |
| `convention.android.abi` | Android libraries with a public API | `apiCheck` / `apiDump` against a committed `api/<module>.api` dump |
| `convention.jvm.library` | Pure Kotlin modules (models, domain) | Kotlin JVM, Java 17 |
| `convention.spotless` | The root project only | Formats root build scripts and the `build-logic` sources |
| `convention.dependency.analysis` | The root project only | `buildHealth` task: unused, misdeclared and undeclared dependencies |
| `convention.coverage` | The root project only | Merged Kover coverage report for all modules, with a minimum enforced |
| `convention.publishing` | Library modules you ship | Maven Central publishing with sources + javadoc jars, signing when keys are present |

Every module plugin also applies Spotless with ktlint, JUnit 5 for unit tests, Kover coverage, and dependency analysis — so a new module gets formatting, tests and dependency checks without extra setup.

SDK levels live in one file — [`AndroidConfig.kt`](build-logic/convention/src/main/kotlin/dev/rahulghag/buildlogic/AndroidConfig.kt). Bumping `compileSdk` for the whole project is a one-line change.

## Using the conventions in another project

The plugins and the version catalog are published from `build-logic/`. Releases are tags, served by JitPack:

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        maven("https://jitpack.io")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id.startsWith("convention.")) {
                useModule("com.github.rahul-0402.android-build-logic:convention:v1.0.0")
            }
        }
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://jitpack.io")
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") { from("com.github.rahul-0402.android-build-logic:catalog:v1.0.0") }
    }
}
```

Then declare the underlying plugins once in the root `build.gradle.kts` (`alias(libs.plugins.android.library) apply false`, and so on — see [`tests/consumer`](tests/consumer/build.gradle.kts)) and use the `convention.*` plugins in modules exactly as in this repo.

Two things worth knowing:

- **The catalog is part of the contract.** The plugins read versions from `libs`, so a consumer imports the published catalog. Need extra libraries? Add a second catalog (`create("appLibs")`) instead of editing this one.
- **AGP, Kotlin and the tooling plugins are `compileOnly`.** The consumer's root build decides their versions; upgrading the conventions never silently upgrades AGP.

Moving an existing project over? [docs/adopting.md](docs/adopting.md) walks through it one layer at a time, using `spotless.ratchetFrom` and `dependencyAnalysis.severity=warn` so `main` stays green throughout.

[`tests/consumer`](tests/consumer) is a separate project built in CI against freshly published artifacts, so a change that would break consumers fails the PR here first.

## Adding a module

```bash
./scripts/new-module feature:profile            # Android library + Compose (default for feature:*)
./scripts/new-module core:database --android    # Android library without Compose
./scripts/new-module core:model                 # pure Kotlin/JVM (default otherwise)
```

The script creates the build file, `src/main` and `src/test` folders, an empty lint baseline for Android modules, and registers the module in `settings.gradle.kts` and the root coverage report. Packages come from `module.basePackage` in `gradle.properties` (`feature:profile-settings` → `dev.rahulghag.feature.profilesettings`). CI generates one module of each kind on every PR and builds them with all checks, so the generator can't silently rot.

## Formatting

ktlint rules live in [`.editorconfig`](.editorconfig) (Android Studio style, 120 columns, Composables allowed in PascalCase). Android Studio reads the same file, so the IDE formatter and the build agree.

```bash
./gradlew spotlessApply   # fix formatting
./gradlew spotlessCheck   # what CI runs
```

## Unit tests

Every module runs unit tests on JUnit 5 (Jupiter) and gets `kotlinx-coroutines-test` and Turbine on the test classpath. Failed tests print the full exception in the console, not just a link to the HTML report.

[`GreetingViewModelTest`](sample/feature-greeting/src/test/kotlin/dev/rahulghag/sample/greeting/GreetingViewModelTest.kt) shows the pattern for ViewModels: a JUnit 5 `MainDispatcherExtension` replaces `Dispatchers.Main`, `runTest` drives virtual time, and Turbine asserts each emitted state in order.

```bash
./gradlew test
```

## Coverage

```bash
./gradlew :koverHtmlReportCoverage   # merged report: build/reports/kover/htmlCoverage/index.html
./gradlew :koverVerifyCoverage       # fails below coverage.minLines (gradle.properties, currently 80%)
```

Every module contributes its unit-test coverage (debug variant for Android, the JVM variant otherwise); the root merges them. Composables, previews and Activities are excluded — they're tested with UI and screenshot tests, and counting them would only reward meaningless tests. On every PR, CI posts the coverage table as a comment and updates it on each push.

## Publishing a library

Add `alias(libs.plugins.convention.publishing)` to a library module, then give it a `gradle.properties`:

```properties
POM_ARTIFACT_ID=feature-greeting
POM_NAME=Sample greeting feature
POM_DESCRIPTION=Compose greeting screen and ViewModel.
```

Group, version, license, developer and SCM details are shared in the root `gradle.properties`. Android libraries publish their `release` variant as an AAR; Kotlin/JVM modules publish a JAR. Both get sources and javadoc jars, which Maven Central requires. Dependencies versioned by a BOM (Compose) are published with the version the build resolved, so consumers don't need the same BOM to compile against the library. CI checks that with `scripts/check-published-versions.py`.

```bash
./gradlew publishToMavenLocal      # works anywhere, no credentials
./gradlew publishToMavenCentral    # needs the secrets below
```

To publish from CI, set these repository secrets and expose them as environment variables
(`ORG_GRADLE_PROJECT_<name>`): `mavenCentralUsername`, `mavenCentralPassword` (a Central Portal user token),
`signingInMemoryKey`, `signingInMemoryKeyPassword`. Signing only switches on when a key is present, so local and
PR builds don't need one. Uploads arrive in the Central Portal as a staged deployment that you release manually.

## Binary compatibility

Add `alias(libs.plugins.convention.android.abi)` to an Android library. It dumps the public ABI of the release
classes to `api/<module>.api` in the format of the Kotlin
[binary-compatibility-validator](https://github.com/Kotlin/binary-compatibility-validator), and `check` fails when
the compiled classes stop matching it.

```bash
./gradlew :feature:apiDump    # write api/feature.api; commit it
./gradlew :feature:apiCheck   # fails with a diff if the ABI changed (part of `check`)
```

Any change fails, additions included, so every API change shows up as a reviewed line in the dump. Generated
classes nobody calls are left out: `R`, `BuildConfig` and Compose's `ComposableSingletons` lambda holders.

Why not the Kotlin Gradle plugin's `abiValidation` or the validator's own plugin? Both read the Kotlin
compilation's output directories, and with AGP's built-in Kotlin those are empty, so they dump nothing. This
convention takes the release classes from AGP's artifacts API and runs the validator's dump code on them in an
isolated worker. The output format is the same, so switching back later only changes the plugin, not the dump.

## Lint

All Android modules share [`config/lint/lint.xml`](config/lint/lint.xml): security-sensitive checks are errors, version-nag checks are off (the version catalog owns versions). Each module has a `lint-baseline.xml` — existing issues are recorded there, anything new fails the build.

```bash
./gradlew lint                         # run lint everywhere
./gradlew :sample:app:updateLintBaseline   # re-record a module's baseline
```

On PRs, CI uploads lint results as SARIF to GitHub code scanning, so findings appear inline on the diff.

## Dependency health

```bash
./gradlew buildHealth
```

Fails if a module declares a dependency it doesn't use, uses one it only gets transitively, or uses `implementation` where `api` is needed (and the reverse). Advice lands in `build/reports/dependency-analysis/build-health-report.txt`. Compose and Activity artifacts are grouped as bundles, so declaring `material3` is enough for the rest of Compose.

## Useful flags

```bash
# Gradual adoption (see docs/adopting.md)
./gradlew spotlessCheck -Pspotless.ratchetFrom=origin/main
./gradlew buildHealth -PdependencyAnalysis.severity=warn

# Fail the build on any Kotlin warning (CI always runs with this)
./gradlew build -PwarningsAsErrors=true

# Write Compose compiler stability reports to build/compose/
./gradlew assembleRelease -PcomposeReports=true
```

## Sample

[`sample/`](sample) is a tiny 3-module app that uses only these conventions — it's the integration test for the plugins:

```
sample/
├── app/               convention.android.application + compose
├── feature-greeting/  convention.android.library + compose
└── core-model/        convention.jvm.library
```

## Design notes

- **Included build, not `buildSrc`.** Changes to `buildSrc` invalidate the whole build's cache; an included build only rebuilds what changed, and it can be extracted into a published plugin later without rewriting anything.
- **Plugins read the version catalog** instead of hardcoding versions, so `gradle/libs.versions.toml` stays the single source of truth for every dependency.
- **`warningsAsErrors` is a flag, not a default.** Strict locally slows iteration; strict in CI is what keeps the codebase clean.
- **Compose is a separate plugin** rather than a flag on the library plugin, so non-UI modules don't pay for the Compose compiler.

## Requirements

JDK 17+ (CI uses 21), Android SDK with platform 37.2.

## Roadmap

See [ROADMAP.md](ROADMAP.md).

## Releasing

1. Update [CHANGELOG.md](CHANGELOG.md) in a PR and merge it.
2. Tag `main` (`git tag v1.1.0 && git push origin v1.1.0`) and publish a GitHub release from the tag.
3. JitPack builds the tag on first request; check `https://jitpack.io/#rahul-0402/android-build-logic`.

Consumers upgrade by changing the version in their `settings.gradle.kts`.

## License

MIT
