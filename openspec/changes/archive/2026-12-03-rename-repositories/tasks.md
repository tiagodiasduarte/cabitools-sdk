# Tasks

## 1. Domain interfaces

- [x] 1.1 With `git mv`, rename `AppInfoRepository.kt`, `DeviceInfoRepository.kt` and `HttpLogsRepository.kt` in `cabitools-sdk-domain/…/domain/repository/` to `IAppInfoRepository.kt`, `IDeviceInfoRepository.kt` and `IHttpLogsRepository.kt`, and rename the interfaces inside them
- [x] 1.2 Update the interface's users in domain: `GetAppInfoUseCase`, `GetDeviceInfoUseCase`, their tests, and the `HttpLogsRepository` comment in `cabitools-sdk-domain/build.gradle.kts`. Verify that `./gradlew :cabitools-sdk-domain:test` passes

## 2. Infrastructure implementations

- [x] 2.1 With `git mv`, rename `AppInfoRepositoryImpl.kt`, `DeviceInfoRepositoryImpl.kt` and `HttpLogsRepositoryImpl.kt` in `cabitools-sdk-infrastructure/…/infrastructure/` to `AppInfoRepository.kt`, `DeviceInfoRepository.kt` and `HttpLogsRepository.kt`, rename the classes, and make them implement the `I` interfaces. Keep their visibility (the first two `public`, `HttpLogsRepository` `internal`)
- [x] 2.2 Update `HttpLogs` (it returns `IHttpLogsRepository` and builds `HttpLogsRepository`)
- [x] 2.3 With `git mv`, rename the tests to `AppInfoRepositoryTest` (both `src/test` and `src/androidTest`), `DeviceInfoRepositoryTest` and `HttpLogsRepositoryTest`, and update the class names inside them. Verify that `./gradlew :cabitools-sdk-infrastructure:testDebugUnitTest` passes

## 3. Presentation and application

- [x] 3.1 Update presentation to `IHttpLogsRepository`, `IAppInfoRepository` and `IDeviceInfoRepository`: `PresentationDependencies`, `LogsViewModel`, `LogDetailViewModel`, `FakePresentationDependencies`, `FakeHttpLogsRepository` (keeps its name) and `SettingsViewModelTest`. Verify that `./gradlew :cabitools-sdk-presentation:testDebugUnitTest` passes
- [x] 3.2 Update `SdkContainer`: its properties are typed with the `I` interfaces and it builds `AppInfoRepository` and `DeviceInfoRepository` from infrastructure. Verify that `./gradlew :cabitools-sdk-application:testDebugUnitTest` passes

## 4. Docs and checks

- [x] 4.1 Update `CLAUDE.md`: infrastructure's public surface is `AppInfoRepository`, `DeviceInfoRepository`, `HeaderRules` and `HttpLogs`, and the dependency rules paragraph states the convention (domain interfaces are `IXRepository`, infrastructure implementations are `XRepository`)
- [x] 4.2 Verify that `git grep -nE "RepositoryImpl|domain\.repository\.(AppInfo|DeviceInfo|HttpLogs)Repository"`, excluding `openspec/changes/archive/`, finds nothing
- [x] 4.3 Run `./gradlew assembleDebug test :cabitools-sdk-application:koverVerify lint detekt checkNoOpApi` and the infrastructure instrumented tests on an emulator (`:cabitools-sdk-infrastructure:connectedDebugAndroidTest`), and verify that all pass, with the same number of tests as before the change

## Workflow follow-up

- Open the PR from `refactor/repository-naming` into `develop`, and archive the change as its last commit.
