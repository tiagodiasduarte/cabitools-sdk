# Design

## Context

See proposal.md - Why. The SDK is five Gradle modules: four layers plus the no-op. The application module depends on domain, infrastructure and presentation with `implementation`. OkHttp is `compileOnly` in the application, infrastructure and no-op modules. The namespace `pt.tiagodiasduarte` is verified on the Sonatype Central Portal, and the token and signing secrets are set in the repository.

## Goals / Non-Goals

**Goals:**
- A host app adds one dependency line (the application module or its no-op) and Gradle resolves the layers from their POMs.
- Releases are reproducible from a tag and can't publish a version that doesn't match the code.
- Local verification without any secrets.

**Non-Goals:**
- Generated API docs (Dokka).

## Decisions

### vanniktech maven publish plugin

`com.vanniktech.maven.publish` 0.37.0 handles Android and Kotlin/JVM publications, sources and Javadoc jars, POM generation, signing and the Central Portal upload. Alternative: hand-written `maven-publish` and `signing` configuration plus a Central Portal upload step, which is more code to maintain for the same result.

### Coordinates and metadata

- Group `pt.tiagodiasduarte.cabitools`, a sub-group of the verified namespace.
- Artifact ids equal the module names.
- `VERSION_NAME` (`0.1.0-SNAPSHOT` on `develop`, the release version on `main`) and the shared POM data (name, description, URL, MIT license, developer, SCM) live in the root `gradle.properties`. Each module's own `gradle.properties` sets its `POM_ARTIFACT_ID`, `POM_NAME` and `POM_DESCRIPTION`. The developer entry has no email address.
- Android modules publish the `release` variant with sources and an empty Javadoc jar. The domain module publishes its jar the same way.

### Signing only when a key is present

Modules call `signAllPublications()` only when the `signingInMemoryKey` Gradle property exists. CI sets it from `SIGNING_KEY`, while `publishToMavenLocal` on a developer machine works unsigned. Maven Central rejects unsigned uploads, so the release workflow can't publish unsigned by mistake.

### Release workflow

`.github/workflows/release.yml` runs on tags `v*`:

1. Fail unless the tag equals `v` + `VERSION_NAME` and the tagged commit is on `main`.
2. Run the same checks as CI (tests with the coverage minimum, lint, detekt, `checkNoOpApi`).
3. Run `./gradlew publishToMavenCentral` with the four secrets passed as `ORG_GRADLE_PROJECT_*` environment variables. In plugin 0.37, `publishToMavenCentral(automaticRelease = true)` uploads and releases in one task; the tag check is a small script, `.github/scripts/check-release-tag.sh`.

Automatic release, so the deployment is published without a manual step in the portal. Alternative: upload only and release by hand in the portal, which gives a last look at the files but adds a manual step to every release. Local verification covers that check before the first release.

### Snapshots and versions

`develop` carries the next `-SNAPSHOT` version; a release PR into `main` sets the release version, and `develop` moves to the next snapshot afterwards. `.github/workflows/publish-snapshot.yml` publishes the current snapshot on demand (`workflow_dispatch`) to the Central Portal snapshot repository, enabled for the namespace, and refuses non-snapshot versions, so it can never publish a release. The plugin routes `-SNAPSHOT` versions there by itself. `publishToMavenCentral(automaticRelease = ...)` reads the `cabitoolsAutomaticRelease` property (default `true`), so a release can also be uploaded without releasing, checked in the portal and dropped.

Alternative: publish snapshots on every push to `develop`. Manual runs keep the snapshot stable until someone wants to test a new one.

### Verification before the first release

`./gradlew publishToMavenLocal`, then the POMs are inspected for the right dependencies and scopes, and the interview project builds against the artifacts from `mavenLocal()` instead of the composite build. That is a local, uncommitted change to the interview project, reverted afterwards.

## Risks / Trade-offs

- [The plugin's Android publishing does not support AGP 9 built-in Kotlin] → Checked first with `publishToMavenLocal`. Fallback: plain `maven-publish` with the `release` software component.
- [A published version is wrong and can't be replaced] → Local verification first, tag and version check in the workflow, and alpha versions that can be superseded.
- [Host apps without OkHttp] → OkHttp stays `compileOnly`, as the SDK's design requires; the README states the 4.12+ requirement.

## Migration Plan

Nothing changes for existing composite build users. After the first release, host apps can switch to `mavenCentral()` coordinates.
