# Proposal

## Why

The repository names follow `XRepository` for the domain interface and `XRepositoryImpl` for the
infrastructure class. The owner wants the other convention, as in their sample:
`AuthenticationRepository` → `IAuthenticationRepository` for the interface, and
`AuthenticationRepositoryImpl` → `AuthenticationRepository` for the implementation. The
interface gets the `I` prefix, and the implementation takes the plain name without `Impl`.

## What Changes

Rename the three repositories and everything that refers to them. No behavior changes.

| Module | Before | After |
|---|---|---|
| domain (interfaces, `…sdk.domain.repository`) | `AppInfoRepository` | `IAppInfoRepository` |
| | `DeviceInfoRepository` | `IDeviceInfoRepository` |
| | `HttpLogsRepository` | `IHttpLogsRepository` |
| infrastructure (implementations, `…sdk.infrastructure`) | `AppInfoRepositoryImpl` | `AppInfoRepository` |
| | `DeviceInfoRepositoryImpl` | `DeviceInfoRepository` |
| | `HttpLogsRepositoryImpl` | `HttpLogsRepository` |

- Files are renamed to match their class (`IAppInfoRepository.kt`, `AppInfoRepository.kt`, …).
- Tests of the implementations follow the new class names: `AppInfoRepositoryImplTest` →
  `AppInfoRepositoryTest` (unit and instrumented), `DeviceInfoRepositoryImplTest` →
  `DeviceInfoRepositoryTest`, `HttpLogsRepositoryImplTest` → `HttpLogsRepositoryTest`.
- Every user of the interfaces switches to the `I` names: the use cases, `HttpLogs`,
  `PresentationDependencies`, the ViewModels, `SdkContainer` and the test fakes.
- Property and parameter names (`appInfoRepository`, `repository`, …) and the test fake
  `FakeHttpLogsRepository` keep their names.
- `CLAUDE.md` names the new classes and records the convention.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. This is a rename with no change to requirements, so the change sets `skip_specs: true`.

## Impact

- **Code:** all four SDK modules (domain, infrastructure, presentation, application) and their
  tests. The sample app and the no-op don't reference these classes.
- **Public API for host apps:** unchanged. The renamed classes are public only between SDK
  modules; host apps only see `Cabitools`, `HttpLogsConfig`, `Retention` and `HttpLogsDsl`, so
  `checkNoOpApi` is unaffected.
- **Published artifacts:** the layer artifacts' class names change in the next snapshot. Nothing
  outside the SDK should depend on them, since the application module uses `implementation`.
- **Docs:** `CLAUDE.md` (infrastructure's public surface lists `AppInfoRepositoryImpl` and
  `DeviceInfoRepositoryImpl`).
