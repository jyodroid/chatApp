# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

ChatApp is a Kotlin Multiplatform (Compose Multiplatform) project targeting Android, iOS, and Desktop (JVM). It is currently at the initial scaffold stage (default KMP template), so there is no chat feature code yet — the architecture below reflects the module/source-set layout in place and the dependency stack already wired into the version catalog for upcoming work.

## Commands

Build and run (macOS/Linux — use `gradlew.bat` on Windows):

```shell
./gradlew :composeApp:assembleDebug   # build Android debug APK
./gradlew :composeApp:run             # run the Desktop (JVM) app
```

iOS has no CLI run target — open `iosApp/iosApp.xcodeproj` in Xcode and run from there, or use the run configuration in the IDE toolbar (Android Studio/IntelliJ with the KMP plugin).

Tests live in `commonTest` (only `kotlin-test` is wired up so far):

```shell
./gradlew :composeApp:allTests        # run tests across all targets
./gradlew :composeApp:jvmTest         # run tests for the JVM target only
./gradlew :composeApp:testDebugUnitTest --tests "com.jyodroid.chatapp.SomeTest"  # single Android test
```

Other useful checks:

```shell
./gradlew build       # full build across all targets
./gradlew clean        # clean build outputs
```

## Architecture

- Single shared module: `composeApp`, split into KMP source sets under `composeApp/src/`:
  - `commonMain` — shared Compose UI and logic (`App.kt`, `Platform.kt`, resources under `composeResources/`).
  - `androidMain`, `iosMain`, `jvmMain` — platform entry points and `actual` implementations of `expect` declarations from `commonMain` (see `Platform.kt` / `Platform.android.kt` / `Platform.ios.kt` / `Platform.jvm.kt` for the expect/actual pattern used for platform-specific code).
  - `commonTest` — shared tests using `kotlin-test`.
- `iosApp/` is a plain Xcode project that hosts the Compose Multiplatform framework built from `composeApp`; SwiftUI entry point code (if any) goes here, not in `iosMain`.
- App IDs, SDK versions, and version numbers are centralized in `gradle/libs.versions.toml` under the `project-*` and `android-*` version keys — change them there, not inline in `build.gradle.kts`.
- Dependency versions and library coordinates are managed exclusively through the Gradle version catalog (`gradle/libs.versions.toml`) with typesafe project accessors enabled (`enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` in `settings.gradle.kts`); reference dependencies via `libs.*` in build scripts rather than hardcoding coordinates.
- The version catalog already declares (but `composeApp/build.gradle.kts` does not yet wire up) a broader stack intended for the chat app: Koin (DI), Ktor (networking), Room + SQLite bundled driver (persistence), DataStore, Firebase (`firebase-messaging`), Coil 3 (image loading, with Ktor network fetcher), moko-permissions, kotlinx-serialization/datetime, and BuildKonfig. When implementing new features, prefer these pre-declared libraries over introducing new ones, and add the corresponding plugin/dependency blocks to `composeApp/build.gradle.kts` as needed.
- The desktop app entry point is `com.jyodroid.chatapp.MainKt` (`jvmMain/kotlin/com/jyodroid/chatapp/main.kt`), configured in `composeApp/build.gradle.kts` under `compose.desktop.application` with native distribution formats (Dmg, Msi, Deb).
