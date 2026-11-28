# Tasks

## 1. Publishing setup

- [x] 1.1 Add the `com.vanniktech.maven.publish` plugin (0.37.0) to the catalog, the shared POM properties and `VERSION_NAME=0.1.0-alpha01` to `gradle.properties`, and an MIT `LICENSE`. Verify with `./gradlew help --configuration-cache`
- [x] 1.2 Apply the plugin to the five published modules with their artifact ids, release-variant publications with sources and an empty Javadoc jar, and signing only when a key is present. Verify that `./gradlew publishToMavenLocal` produces the five artifacts in `~/.m2` with signed-off POMs that list the layer modules as runtime dependencies of the application module

## 2. Verification

- [x] 2.1 Build the interview project's listing debug and release variants against the artifacts from `mavenLocal()` (temporarily replacing the composite build), then revert that change. Verify that both variants build and the debug app records HTTP calls on an emulator
- [x] 2.2 Run `./gradlew assembleDebug test :cabitools-sdk-application:koverVerify lint detekt checkNoOpApi` and verify that all pass

## 3. Release workflow and docs

- [x] 3.1 Add `.github/workflows/release.yml` (tag `v*` on `main`, tag/version check, checks, `publishAndReleaseToMavenCentral` with the secrets). Verify that the YAML is valid and the version check fails for a mismatched tag
- [x] 3.2 Document the Maven Central coordinates, the OkHttp 4.12+ requirement and the release steps in the README and `CLAUDE.md`. Verify that the README's coordinates match the published artifact ids and `VERSION_NAME`

## Workflow follow-up

- Open the PR into `develop`, and archive the change as its last commit.
- First release, by hand: merge `develop` into `main`, then `git tag v0.1.0-alpha01 && git push origin v0.1.0-alpha01`.
