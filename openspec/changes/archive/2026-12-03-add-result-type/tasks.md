# Tasks

## 1. Spec baseline

- [x] 1.1 Sync the archived `add-http-logs` delta specs into `openspec/specs/`: create `http-logs/spec.md` from its `http-logs` delta (Purpose and all ADDED requirements), and apply its `settings-screen` delta (the MODIFIED section order requirement and the two ADDED requirements). Verify that `openspec validate --specs` passes

## 2. Domain

- [x] 2.1 Add `Result` (`Success`, `Failure`) and the `map` helper in `…sdk.domain.common.Result.kt`, and `DataError` (`System`, `Local`, each with `cause`) in `…sdk.domain.common.DataError.kt`, all `public`, with unit tests for `map` on both cases
- [x] 2.2 Change `IAppInfoRepository`, `IDeviceInfoRepository` and `IHttpLogsRepository` to the signatures in proposal.md, and `GetAppInfoUseCase` and `GetDeviceInfoUseCase` to return `Result` (the device use case maps `DeviceInfo` with `map`). Update the use case tests to cover `Success` and `Failure`. Verify that `./gradlew :cabitools-sdk-domain:test` passes

## 3. Infrastructure

- [x] 3.1 Add the internal `resultOf` helper in `…sdk.infrastructure.common`. It catches `Exception`, maps it with the given `DataError` factory and rethrows `CancellationException`. Add a `Flow.asResult` helper with the same rules for flows. Add unit tests for success, failure and cancellation for both
- [x] 3.2 Make `AppInfoRepository` and `DeviceInfoRepository` return `Result`, with failures as `DataError.System`. Test the failures with Robolectric's `ShadowPackageManager.removePackage` and a throwing fake `DeviceBuildSource`, and update the instrumented `AppInfoRepositoryTest`
- [x] 3.3 Make `HttpLogsRepository` return `Result`, with failures as `DataError.Local`: `observeLogs` uses `asResult`, and `getLog` and `clearLogs` use `resultOf`. Test each failure by dropping the logs tables (a closed database makes Room cancel suspend calls instead of failing them). Verify that `./gradlew :cabitools-sdk-infrastructure:testDebugUnitTest :cabitools-sdk-infrastructure:compileDebugAndroidTestKotlin` passes

## 4. Presentation

- [x] 4.1 Add `MessageRowUi`, change the section mappers to `Result<AppInfo>.toSection()` and `Result<DeviceDetails>.toSection()`, render the message row in `SettingsScreen`, and add `cabitools_section_unavailable`. Test the mapper and `SettingsViewModel` with a failing use case, and add a Compose test that the Application section shows its title and the message while Device and Logs still show
- [x] 4.2 Handle `Result` in `LogsViewModel`: `loadFailed` from a `Failure` emission, and `clearFailed` with `onClearFailedShown()`. Show the load error message and the clear snackbar in `LogsScreen`, and add `cabitools_logs_load_failed` and `cabitools_logs_clear_failed`. Make `FakeHttpLogsRepository` able to fail, and test the ViewModel and screen for both failures
- [x] 4.3 Handle `Result` in `LogDetailViewModel` (`loadFailed`), show `cabitools_detail_load_failed` in `LogDetailScreen`, separate from the not-found message, and test the ViewModel and screen for failure and not-found. Verify that `./gradlew :cabitools-sdk-presentation:testDebugUnitTest :cabitools-sdk-application:testDebugUnitTest` passes

## 5. Docs and checks

- [x] 5.1 Update `CLAUDE.md`: domain has a `common` package for types shared by features, repositories and use cases return `Result`/`DataError`, and infrastructure repositories map failures with `resultOf` without catching cancellation
- [x] 5.2 Run `./gradlew assembleDebug test :cabitools-sdk-application:koverVerify lint detekt checkNoOpApi` and the instrumented tests on an emulator (`connectedDebugAndroidTest` for infrastructure and application), and verify that all pass, with Kover at 90% or more
- [x] 5.3 Check on the emulator with the sample app that the tools screen, the logs list, clearing and a log's detail still work as before when nothing fails

## Workflow follow-up

- Open the PR from `feature/result-type` into `develop`, and archive the change as its last commit, syncing its specs.
