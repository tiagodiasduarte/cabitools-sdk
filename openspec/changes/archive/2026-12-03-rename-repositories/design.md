# Design

## Context

The interfaces live in `:cabitools-sdk-domain` (`…sdk.domain.repository`) and the
implementations in `:cabitools-sdk-infrastructure` (`…sdk.infrastructure`). They're used in all
four SDK modules: the use cases (domain), `HttpLogs` (infrastructure),
`PresentationDependencies` and the logs ViewModels (presentation), and `SdkContainer`
(application). The two sides are in different packages, so after the rename `IAppInfoRepository`
and `AppInfoRepository` never share a simple name in the same file.

Visibility doesn't change: `AppInfoRepository` and `DeviceInfoRepository` (implementations) stay
`public` because `SdkContainer` builds them, `HttpLogsRepository` (implementation) stays
`internal`, and the interfaces stay `public`. detekt's `ClassNaming` (`[A-Z][a-zA-Z0-9]*`)
accepts the `I` prefix. No keep rules or Kover filters mention these classes.

## Goals / Non-Goals

**Goals:**
- One convention across the SDK: `IXRepository` for the domain interface, `XRepository` for the
  infrastructure implementation.
- Keep git history for every renamed file.

**Non-Goals:**
- Renaming anything other than the three repositories and their implementation tests:
  properties, parameters, use cases, `HttpLogs`, DAOs and the test fake `FakeHttpLogsRepository`
  stay as they are.
- Applying the convention to other interfaces (`PresentationDependencies`, `HttpLogsDsl`), or to
  the host app API.

## Decisions

- **Rename files with `git mv`, not delete and recreate.** Git then records them as renames, so
  `git log --follow` and blame still work on the new names. Alternative: let the IDE or a script
  rewrite the files, which may show up as delete plus add in big diffs.
- **Rename the interfaces first, then the implementations.** Once the interfaces are
  `IXRepository`, the plain names `XRepository` are free in every module. Renaming the
  implementations first would leave two meanings of `AppInfoRepository` across modules partway
  through. In both orders the build only passes at the end, so the change lands as one commit.
- **Rename the implementation tests with their classes** (`AppInfoRepositoryImplTest` →
  `AppInfoRepositoryTest`), following the existing `<ClassUnderTest>Test` naming. The fakes keep
  their names, because `FakeHttpLogsRepository` already reads as a fake of the repository and
  doesn't contain `Impl`.
- **Record the convention in `CLAUDE.md`** next to the dependency rules, so new repositories
  follow it.

## Risks / Trade-offs

- [A leftover reference to an old name] → The compiler finds it. Any import of
  `…domain.repository.AppInfoRepository` or of `…infrastructure.*Impl` fails to build, and a
  final `git grep` for `RepositoryImpl` and the old interface imports catches any mention in
  comments or docs.
- [`AppInfoRepository` changes meaning, from the interface to the implementation] → Anyone
  reading old PRs or the archived OpenSpec changes sees the old meaning. Archived changes are a
  historical record and stay unchanged.
- [The layer artifacts' public class names change] → Only the SDK's own modules use them (the
  application module depends on the layers with `implementation`), and the host API and
  `checkNoOpApi` don't change.
