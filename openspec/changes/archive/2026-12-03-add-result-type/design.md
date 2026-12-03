# Design

## Context

See proposal.md for the motivation and the signature table. The repositories have no error
handling today:
- `AppInfoRepository` calls `PackageManager.getPackageInfo`, which throws `NameNotFoundException`
  (or a `RuntimeException` if the system service dies).
- `DeviceInfoRepository` reads `Build` fields through `DeviceBuildSource`.
- `HttpLogsRepository` wraps `HttpLogsStore` (Room), whose calls can throw `SQLiteException` or
  `IllegalStateException` (for example on a closed database).

The ViewModels call the use cases or repositories directly, and the screens have no error state.
The logs list's "empty" message and the detail's "no longer available" message are the only
non-content states.

Test tooling: JUnit, `kotlinx-coroutines-test`, Robolectric and Compose UI tests, with no mocking
library. `HttpLogsStore` is a concrete class over an in-memory Room database in tests.

## Goals / Non-Goals

**Goals:**
- One `Result`/`DataError` pair, in domain, used by every repository and use case.
- No crash from a repository failure. Each screen shows a message where the data would be.
- Keep coroutine cancellation working.

**Non-Goals:**
- Retry actions, error logging, or reporting the cause to the user. The cause is kept in
  `DataError` for debugging, and the UI shows generic messages.
- Errors in the interceptor's own recording path, or in the host app API.
- Result helpers beyond what this change uses (`map`).

## Decisions

- **`Result` exactly as requested, in `…sdk.domain.common`, with `public` modifiers for
  `explicitApi()`.**

  ```kotlin
  public sealed class Result<out T> {
      public data class Success<T>(val data: T) : Result<T>()
      public data class Failure(val error: DataError) : Result<Nothing>()
  }
  public inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R>
  ```

  `map` is the only helper, used by `GetDeviceInfoUseCase` to turn `DeviceInfo` into
  `DeviceDetails`. The name clashes with `kotlin.Result`, but nothing in the SDK uses
  `kotlin.Result` (no `runCatching`), so the explicit import is enough. Alternatives: `kotlin.Result`
  can't carry a typed error, and a third-party `Either` would add a dependency to a pure Kotlin
  module.
- **`DataError` is a sealed interface with one case per failure source, each carrying its
  `cause: Throwable`:**
  - `System`: Android system services (package manager, `Build`).
  - `Local`: the local logs database.

  New cases are added when a feature needs them. There's no `Unknown` case: each repository knows
  its source, so every failure it catches maps to that source. An enum was rejected because it
  can't keep the cause.
- **Each infrastructure repository catches `Exception`, not `Throwable`, and maps it to its
  source.** A shared internal helper in `…sdk.infrastructure.common`, roughly
  `inline fun <T> resultOf(error: (Exception) -> DataError, block: () -> T): Result<T>`, rethrows
  `CancellationException`, so a cancelled `viewModelScope` still cancels. `Error`s such as
  out-of-memory still propagate.
  - For `observeLogs()`, a second helper, `Flow<T>.asResult(error)`, maps each value to `Success`
    and uses `catch` to emit one `Failure`, also rethrowing `CancellationException`. The flow then completes, because a failed
    Room query doesn't recover, and reopening the screen subscribes again.
- **`getLog` keeps `null` for "no such log" inside `Success`.** Not-found is a normal outcome
  (the log was cleared or expired) with its own existing message, and only a read failure is a
  `Failure`. Alternative: a `DataError.NotFound` case, which would treat a normal outcome as an
  error.
- **Presentation states:**
  - Settings: a `Failure` section keeps its title and gets one `MessageRowUi`, a new `RowUi`
    holding a string resource, rendered as plain secondary text ("Couldn't read this
    information"). The mapper becomes `Result<AppInfo>.toSection()` and
    `Result<DeviceDetails>.toSection()`, so the section order stays where it is now.
  - Logs list: `LogsUiState` gets `loadFailed: Boolean`. When true, the screen shows "Couldn't load
    the logs" in place of the list and the empty message.
  - Clear: `LogsUiState` gets `clearFailed: Boolean`. The screen shows a snackbar ("Couldn't clear
    the logs") and calls `onClearFailedShown()`, which resets the flag. This follows the usual
    state-based one-off event pattern, and the list keeps observing the store, so it still shows
    what's stored.
  - Detail: `LogDetailUiState` gets `loadFailed: Boolean`, shown as "Couldn't load this log",
    separate from the existing not-found message.
  - New strings use the `cabitools_` prefix: `cabitools_section_unavailable`,
    `cabitools_logs_load_failed`, `cabitools_logs_clear_failed`, `cabitools_detail_load_failed`.
- **Failures in tests are triggered for real, not mocked:**
  - dropping the logs tables before the call, for the `HttpLogsRepository` failure paths, so every
    query fails with "no such table". A closed database doesn't work for this: Room cancels the
    suspend call instead of throwing, which `resultOf` correctly rethrows
  - Robolectric's `ShadowPackageManager.removePackage` so `getPackageInfo` throws, for
    `AppInfoRepository`
  - a throwing fake `DeviceBuildSource`
  - fake repositories returning `Failure`, for the ViewModels and screens

  This adds no test dependency.
- **Sync the archived `add-http-logs` specs first.** Its `http-logs` delta (all ADDED) and
  `settings-screen` delta (one MODIFIED, two ADDED) go into `openspec/specs/`. This change's
  `http-logs` delta then adds to a real main spec, and archiving it merges cleanly.

## Risks / Trade-offs

- [The `Result` name shadows `kotlin.Result` wherever both are imported] → No SDK file uses
  `kotlin.Result`, and the compiler flags any ambiguity. Code that needs both would need an import
  alias.
- [Catching `Exception` in a coroutine swallows cancellation] → `resultOf` and `asResult` rethrow
  `CancellationException`, and their unit tests check it with a cancelled block and a cancelled
  flow.
- [Generic messages hide the actual cause from testers] → Accepted for now. `DataError.cause`
  keeps it for debugging, and showing it in the UI can be added later.
- [Coverage drops with new branches] → Every `Failure` branch gets a unit test (repositories,
  ViewModels, mappers) and a Compose test for each new message, to keep Kover at 90%.
