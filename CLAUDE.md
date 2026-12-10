# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

Wardex is a single-module Android app (`:app`, package `com.gabrielfreire.wardex`) built with Jetpack Compose + Material 3. It is currently the unmodified Android Studio "Empty Activity" template: `MainActivity` renders a `Greeting` inside `WardexTheme`. There is no app-specific architecture yet. Update this file as real structure is introduced.

## Commands

Run from the repo root. On Windows use `.\gradlew.bat` (PowerShell) or `./gradlew` (Git Bash).

- Build debug APK: `./gradlew assembleDebug`
- Install on a connected device/emulator: `./gradlew installDebug`
- Unit tests (JVM): `./gradlew testDebugUnitTest`
- Single unit test: `./gradlew testDebugUnitTest --tests "com.gabrielfreire.wardex.ExampleUnitTest.addition_isCorrect"`
- Instrumented tests (needs a device/emulator): `./gradlew connectedDebugAndroidTest`
- Single instrumented test: `./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.gabrielfreire.wardex.ExampleInstrumentedTest`
- Lint: `./gradlew lintDebug`

## Build setup notes

- Toolchain is recent: Gradle 9.5, AGP 9.3, Kotlin 2.2, compileSdk/targetSdk 37, minSdk 24. The Gradle daemon JVM is provisioned as JDK 25 (`gradle/gradle-daemon-jvm.properties` via the foojay resolver); app bytecode targets Java 11.
- AGP 9 has built-in Kotlin support, so there is no `org.jetbrains.kotlin.android` plugin; only `kotlin.compose` is applied alongside `android.application`. Don't add the Kotlin Android plugin back.
- All dependency and plugin versions live in the version catalog `gradle/libs.versions.toml`; reference them as `libs.*` in build scripts. Compose library versions come from the Compose BOM.
- Repositories are declared only in `settings.gradle.kts` (`FAIL_ON_PROJECT_REPOS`), so module build files must not declare repositories.
- Configuration cache is enabled (`gradle.properties`); custom build logic must be configuration-cache compatible.
- R8 keep rules go in `app/src/main/keepRules/` (AGP 9 style, not `proguard-rules.pro`). Release minification is currently disabled (`optimization { enable = false }`).
- `WardexTheme` uses dynamic color on Android 12+, so the static palette in `ui/theme/Color.kt` only applies on older devices or when `dynamicColor = false`.
