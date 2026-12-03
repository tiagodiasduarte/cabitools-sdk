# Proposal

## Why

Nothing in the SDK reports failures today. The repositories return plain values or throw, so an
error reading package info or the HTTP logs database would crash the tools screen or leave it
blank. A shared `Result` type makes failure part of every repository and use case signature, and
the screens show a message instead of crashing.

## What Changes

- New domain types in `…sdk.domain.common`, shared by every feature:
  - `Result<out T>`, a sealed class with `Success<T>(val data: T)` and
    `Failure(val error: DataError)`, plus a `map` helper.
  - `DataError`, a sealed interface whose cases say where the failure came from (the device's
    system services, the local logs database) and carry the cause.
- **BREAKING (internal to the SDK):** every repository and use case returns `Result`.

  | Declaration | Now | After |
  |---|---|---|
  | `IAppInfoRepository.getAppInfo()` | `AppInfo` | `Result<AppInfo>` |
  | `GetAppInfoUseCase()` | `AppInfo` | `Result<AppInfo>` |
  | `IDeviceInfoRepository.getDeviceInfo()` | `DeviceInfo` | `Result<DeviceInfo>` |
  | `GetDeviceInfoUseCase()` | `DeviceDetails` | `Result<DeviceDetails>` |
  | `IHttpLogsRepository.observeLogs()` | `Flow<List<HttpLogItem>>` | `Flow<Result<List<HttpLogItem>>>` |
  | `IHttpLogsRepository.getLog(id)` | `HttpLogDetail?` | `Result<HttpLogDetail?>` (null still means "no such log") |
  | `IHttpLogsRepository.clearLogs()` | `Unit` | `Result<Unit>` |

- The infrastructure repositories catch the failures they can get and return `Failure` with the
  matching `DataError`. Coroutine cancellation is never turned into a failure.
- The screens handle `Failure`:
  - On the tools screen, an Application or Device section that can't be read keeps its title
    and place, and shows a "couldn't read" row instead of its values. The other sections are
    unaffected.
  - The logs list shows an error message when the logs can't be loaded.
  - Clearing the logs shows a short message when it fails, and the list stays as it was.
  - A log's detail screen shows an error message when the log can't be loaded. That's different
    from the existing "no longer available" message for a log that was deleted.
- Before adding requirements, the HTTP logs specs that `add-http-logs` never synced (`http-logs`,
  and its `settings-screen` delta) are synced into `openspec/specs/`, so this change builds on the
  real baseline.
- Out of scope: the HTTP logs interceptor's own writes (recording a call is not a repository
  call), and the host app API (`Cabitools`, `HttpLogsConfig`), which doesn't change.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `app-info-section`: the Application section shows an error row when the host app's
  information can't be read.
- `device-info-section`: the Device section shows an error row when the device information
  can't be read.
- `http-logs`: the logs list, clearing the logs and the log detail report failures to read or
  change the stored logs. The main spec for this capability is created from the archived
  `add-http-logs` delta as the first step of this change.

## Impact

- **Code:** `:cabitools-sdk-domain` (new `common` package, repository interfaces, use cases),
  `:cabitools-sdk-infrastructure` (the three repositories), `:cabitools-sdk-presentation` (the three
  ViewModels, UI states, screens and new strings) and their tests. `SdkContainer` doesn't change,
  because it only wires repositories.
- **Public API for host apps:** unchanged, so `checkNoOpApi` is unaffected. The new and changed
  declarations are public only between SDK modules.
- **Specs:** `openspec/specs/http-logs/` is created, and `openspec/specs/settings-screen/` gets the
  Logs section requirements from `add-http-logs`.
- **Coverage:** the new failure branches need tests to keep Kover at 90%.
