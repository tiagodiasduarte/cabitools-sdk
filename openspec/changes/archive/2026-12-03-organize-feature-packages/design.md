# Design

## Context

Kotlin has no package-private visibility, so moving declarations between packages of the same
module doesn't change what they can see. `internal` still means "this module", and the public
declarations other SDK modules use (the interfaces, models, use cases, `HttpLogs`, `HeaderRules`,
`AppInfoRepository`, `DeviceInfoRepository`) keep their visibility. Only their package, and so
the imports, change.

Room writes `schemas/<fully qualified database class>/<version>.json` and checks it during the
build. Today that path is `schemas/pt.tiagodiasduarte.cabitools.sdk.infrastructure.local.HttpLogsDatabase/1.json`.
No Kover filter, detekt rule or keep rule mentions these packages: Kover excludes only the
application module's `di` and `theme` packages, and the only keep rules are the sample app's.

## Goals / Non-Goals

**Goals:**
- Feature-first packages in domain (`app`, `device`, `http`, each with `model`, `repository`,
  `usecase` where there's code) and infrastructure (`app`, `device`, `http`, each with `mapper` and
  `repository` where there's code).
- Keep git history for every moved file.

**Non-Goals:**
- Renaming classes, splitting files (for example `HttpLog.kt` keeps its several models), or
  changing visibility.
- Adding the use cases that `domain/http/usecase` would hold. The logs ViewModels keep using
  `IHttpLogsRepository` directly.
- Reorganizing presentation or the application module.

## Decisions

- **Extra sub-packages under `http` in infrastructure: `interceptor` and `local`.** The capture
  code (`HttpLogsInterceptor`, `BodyCapture`, `TeeSource`, `HttpLogSink`, `HeaderRules`) and the
  Room store are neither mappers nor repositories. Putting them in `http/repository` would hide two
  separate concerns behind a misleading name. `HttpLogs`, the module's public entry point for the
  feature, sits at `http/`. Chosen by the owner.
- **`device/mapper` in domain and `DeviceBuildSource` in `device/repository`.** The mapper keeps
  the project rule that mappers live in a `mapper` package, now one per feature.
  `DeviceBuildSource` is used only by `DeviceInfoRepository`, so it sits next to it. Chosen by the
  owner.
- **No empty packages.** A package without files doesn't exist in Kotlin, and git doesn't track
  empty directories. Placeholder files would be clutter, so a sub-package is created with its first
  class.
- **Move the Room schema folder with `git mv`, keeping `1.json` unchanged.** Moving the database
  class changes only the folder name Room expects. The identity hash depends on the tables, not the
  package, so no migration or version bump is needed. Alternative: let Room export a new folder and
  delete the old one, which loses the file's history and risks committing both.
- **Move one feature at a time with `git mv` and fix package declarations and imports, building
  after each feature.** Each step stays small enough to review, and a broken import fails at the
  next build. IDE refactoring would give the same result but can't be scripted or checked the same
  way.

## Risks / Trade-offs

- [The Room schema check fails, or Room exports a second folder] → The tasks verify that only
  `schemas/…http.local.HttpLogsDatabase/1.json` exists after the build and that its content is
  unchanged from `develop`. The infrastructure database tests (`HttpLogsDatabaseTest`,
  `HttpLogsDaoTest`, `HttpLogsStoreTest`) run against it.
- [A file stays in its old package, or a package declaration doesn't match its folder] → After the
  move, no file may remain directly under the old `model`, `repository`, `usecase`, `mapper`,
  `local` or root `http` folders, and every file's `package` line must match its path. Both get a
  scripted check.
- [Wildcard imports or same-package references that needed no import before] → Files that used
  classes from their old package without an import now need one. The compiler reports each case.
