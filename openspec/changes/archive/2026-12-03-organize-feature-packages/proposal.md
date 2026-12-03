# Proposal

## Why

The domain and infrastructure modules are organized by kind of class (`model`, `repository`,
`usecase`, `http`, `local`, root-level repositories), so the code of one feature is spread across
the module. Organizing both modules by feature first (`app`, `device`, `http`) keeps everything
about a feature together and makes the place for new code obvious.

## What Changes

Move files into feature packages. No class is renamed, and no behavior changes. Packages are
relative to `pt.tiagodiasduarte.cabitools.sdk.domain` and `…sdk.infrastructure`.

**Domain:** `<feature>/model`, `<feature>/repository`, `<feature>/usecase`, plus `device/mapper`
for its one mapper.

| Now | After |
|---|---|
| `model/AppInfo.kt` | `app/model/` |
| `repository/IAppInfoRepository.kt` | `app/repository/` |
| `usecase/GetAppInfoUseCase.kt` | `app/usecase/` |
| `model/DeviceInfo.kt`, `model/DeviceDetails.kt` | `device/model/` |
| `repository/IDeviceInfoRepository.kt` | `device/repository/` |
| `usecase/GetDeviceInfoUseCase.kt` | `device/usecase/` |
| `mapper/DeviceInfoMapper.kt` | `device/mapper/` |
| `model/HttpLog.kt`, `model/HttpHeader.kt`, `model/ContentTypes.kt` | `http/model/` |
| `repository/IHttpLogsRepository.kt` | `http/repository/` |

**Infrastructure:** `<feature>/mapper` and `<feature>/repository`, plus two more sub-packages
for http's capture code and Room store.

| Now | After |
|---|---|
| `AppInfoRepository.kt` | `app/repository/` |
| `DeviceInfoRepository.kt`, `DeviceBuildSource.kt` | `device/repository/` |
| `HttpLogs.kt` (public entry point) | `http/` |
| `mapper/HttpLogMapper.kt` | `http/mapper/` |
| `HttpLogsRepository.kt` | `http/repository/` |
| `http/BodyCapture.kt`, `HeaderRules.kt`, `HttpLogSink.kt`, `HttpLogsInterceptor.kt`, `TeeSource.kt` | `http/interceptor/` |
| `local/HeadersConverter.kt`, `HttpLogEntities.kt`, `HttpLogsDao.kt`, `HttpLogsDatabase.kt`, `HttpLogsStore.kt` | `http/local/` |

- The Room schema folder follows the database class:
  `schemas/…infrastructure.local.HttpLogsDatabase/` → `schemas/…infrastructure.http.local.HttpLogsDatabase/`.
- Tests move to the packages of the code they test, in unit and instrumented test source sets.
- Imports are updated in every SDK module (presentation and application use these packages).
- Sub-packages exist only where there is code. Packages like `domain/http/usecase`,
  `infrastructure/app/mapper` and `infrastructure/device/mapper` would be empty today, so they
  aren't created. They appear when their first class is added.
- `CLAUDE.md` describes the feature packages and where mappers live.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. This only moves files between packages and changes no requirements, so the change sets
`skip_specs: true`.

## Impact

- **Code:** `:cabitools-sdk-domain` and `:cabitools-sdk-infrastructure` (all main and test files),
  plus imports in `:cabitools-sdk-presentation` and `:cabitools-sdk-application`. The no-op and the
  sample app don't use these packages.
- **Public API for host apps:** unchanged (`Cabitools`, `HttpLogsConfig`, `Retention`,
  `HttpLogsDsl`), so `checkNoOpApi` is unaffected.
- **Room:** the database class moves, so its exported schema folder moves too. The schema content
  (tables, identity hash, version 1) doesn't change, so existing on-device databases open without
  a migration.
- **Published artifacts:** the layer artifacts' class names change package in the next snapshot.
  Only the SDK's own modules use them.
