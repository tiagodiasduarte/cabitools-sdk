# Proposal

## Why

Host apps can only use Cabitools through a composite build of a local checkout, which breaks on CI and for anyone without the repository next to their app. Publishing the SDK to Maven Central lets any app add it with a normal dependency line, and lets the interview project drop the sibling checkout.

## What Changes

- Publish five artifacts under the verified `pt.tiagodiasduarte` namespace, group `pt.tiagodiasduarte.cabitools`: `cabitools-sdk-application`, `cabitools-sdk-domain`, `cabitools-sdk-infrastructure`, `cabitools-sdk-presentation` and `cabitools-sdk-application-no-op`. Host apps only declare the application module (or its no-op); the layers come in as its dependencies.
- Use the `com.vanniktech.maven.publish` plugin: release AARs (a jar for the JVM domain module), sources and Javadoc jars, the POM metadata Maven Central requires, and signing with the GPG key from CI secrets.
- Add an MIT `LICENSE` file.
- Keep the version in one `VERSION_NAME` property: `develop` carries `0.1.0-SNAPSHOT`, and the first release sets it to `0.1.0-alpha01`.
- Add a release workflow: pushing a `v<version>` tag on `main` runs the checks, verifies that the tag matches `VERSION_NAME`, then publishes and releases to Maven Central.
- Add a manual workflow that publishes the current `-SNAPSHOT` version to the Central Portal snapshot repository, for testing unreleased changes in real apps.
- Document the coordinates, the OkHttp 4.12+ requirement and the release steps.

Out of scope: running the first release (done by hand after review, by merging `develop` into `main` and pushing the tag), Dokka-generated Javadoc (Maven Central accepts an empty Javadoc jar), and switching the interview project to the published artifacts.

## Capabilities

### New Capabilities
<!-- None. -->

### Modified Capabilities
<!-- None: no SDK behavior changes. The change sets skip_specs: true. -->

## Impact

- **Build:** the publish plugin in the catalog and the five published modules; shared POM properties in `gradle.properties`, artifact ids per module.
- **CI:** a new `release.yml` workflow using the `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY` and `SIGNING_KEY_PASSWORD` secrets (already set).
- **Host apps:** can depend on `pt.tiagodiasduarte.cabitools:cabitools-sdk-application:<version>` from `mavenCentral()`.
- **Irreversible:** versions published to Maven Central can't be deleted or replaced, so the artifacts are verified locally with `publishToMavenLocal` before any release.
