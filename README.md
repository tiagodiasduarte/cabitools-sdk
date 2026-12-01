# Cabitools

[![Maven Central](https://img.shields.io/maven-central/v/pt.tiagodiasduarte.cabitools/cabitools-sdk-application)](https://central.sonatype.com/artifact/pt.tiagodiasduarte.cabitools/cabitools-sdk-application)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

An in-app debug and QA tools screen for Android apps, built with Jetpack Compose. Named after
*cabidela*: a bit of everything you need, in one pot.

Add it to the debug and QA builds of an app, and open it from anywhere with
`Cabitools.open(context)`. The screen shows:

- **Application**: version name, version code and app id.
- **Device**: manufacturer and model, Android version and API level.
- **Logs**: the HTTP calls made through the Cabitools OkHttp interceptor, with their request
  and response headers and bodies. Sensitive headers are redacted before they're saved.

Production builds use a no-op artifact with the same API, so the app's code compiles unchanged
and production never ships the screen or records traffic.

## Quick start

```kotlin
dependencies {
    debugImplementation("pt.tiagodiasduarte.cabitools:cabitools-sdk-application:0.1.0-alpha01")
    releaseImplementation("pt.tiagodiasduarte.cabitools:cabitools-sdk-application-no-op:0.1.0-alpha01")
}
```

```kotlin
// Open the screen
Cabitools.open(context)

// Record HTTP calls
val client = OkHttpClient.Builder()
    .addInterceptor(Cabitools.httpInterceptor(context) { redactHeaders("X-Api-Key") })
    .build()
```

Requirements: minSdk 24, compileSdk 37.1 or later, and OkHttp 4.12 or later in the host app.
The SDK is in alpha, so its API may still change between versions.

See the [SDK README](cabitools-sdk-application/README.md) for the full integration guide:
all HTTP logs options, snapshots, custom build types and how logs are stored.

## Modules

| Module | What it holds |
|---|---|
| `cabitools-sdk-application` | The artifact host apps depend on: the public API (`Cabitools`, `HttpLogsConfig`, `Retention`), manual DI and the screen's Activity. |
| `cabitools-sdk-application-no-op` | The same public API, doing nothing. For production builds. |
| `cabitools-sdk-presentation` | Compose screens, ViewModels and Navigation 3. |
| `cabitools-sdk-infrastructure` | Repository implementations, the HTTP logs interceptor and the Room store. |
| `cabitools-sdk-domain` | Models, repository interfaces and use cases, in pure Kotlin. |
| `app` | A sample host app that opens Cabitools and makes HTTP calls through the interceptor. Not published. |

Host apps only declare the application module (or its no-op); the layer modules come in as its
dependencies. The [SDK README](cabitools-sdk-application/README.md#architecture) explains how
the layers depend on each other.

## Building

Requires JDK 21 (or 17+) and the Android SDK.

```bash
./gradlew assembleDebug          # build the sample app
./gradlew installDebug           # install it on a device or emulator
./gradlew test                   # unit tests, including Robolectric and Compose UI tests
./gradlew connectedAndroidTest   # instrumented tests, needs a device
./gradlew lint detekt            # static analysis
./gradlew checkNoOpApi           # the SDK and its no-op must expose the same public API
./gradlew :cabitools-sdk-application:koverVerify   # merged SDK coverage, 90% minimum
./gradlew publishToMavenLocal    # publish the SDK to ~/.m2 to try it in another app
```

CI runs the build, unit tests with the coverage check, lint, detekt and `checkNoOpApi` on every
pull request into `develop` and `main`, and on every push to `develop`.

## Versions and releases

- **Releases** are on [Maven Central](https://central.sonatype.com/namespace/pt.tiagodiasduarte.cabitools)
  as `pt.tiagodiasduarte.cabitools:<module>:<version>`. They're pre-releases (`0.1.0-alpha01`,
  `-alpha02`, …) until the API is stable, and only happen through the manual **Release**
  workflow on `main`.
- **Snapshots** of `develop` (the next version with `-SNAPSHOT`, see `VERSION_NAME` in
  `gradle.properties`) are published on demand with the manual **Publish snapshot** workflow, to
  `https://central.sonatype.com/repository/maven-snapshots/`. That repository can't be browsed;
  Gradle resolves the files from its `maven-metadata.xml`.

## Contributing

`develop` is the integration branch and `main` holds released code. Work on a branch named
`<type>/<short-description>` (`feature/`, `fix/`, `chore/`, `refactor/`, `docs/`, `test/`) and
open a pull request into `develop` with a [Conventional Commits](https://www.conventionalcommits.org/)
title, such as `feat(sdk): add a build info section`. Pull requests into `develop` are squash
merged. `develop` reaches `main` through a merge commit.

Planned changes are written up with [OpenSpec](https://github.com/Fission-AI/OpenSpec) in
`openspec/`.

## License

[MIT](LICENSE) © 2026 Tiago Duarte
