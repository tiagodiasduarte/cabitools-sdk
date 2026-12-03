# Tasks

## 1. Domain feature packages

- [x] 1.1 With `git mv`, move the domain main files into `app/{model,repository,usecase}`, `device/{model,repository,usecase,mapper}` and `http/{model,repository}` as listed in proposal.md, and update each file's `package` line
- [x] 1.2 Move the domain tests to match (`ContentTypesTest` → `http/model`, `GetAppInfoUseCaseTest` → `app/usecase`, `GetDeviceInfoUseCaseTest` → `device/usecase`), and update imports in domain main and test files. Verify that `./gradlew :cabitools-sdk-domain:test` passes

## 2. Infrastructure feature packages

- [x] 2.1 With `git mv`, move `AppInfoRepository.kt` to `app/repository/`, and `DeviceInfoRepository.kt` and `DeviceBuildSource.kt` to `device/repository/`, with their tests (`AppInfoRepositoryTest` in `src/test` and `src/androidTest`, `DeviceInfoRepositoryTest`, `AndroidDeviceBuildSourceTest`)
- [x] 2.2 With `git mv`, move the http code: `HttpLogs.kt` to `http/`, `mapper/HttpLogMapper.kt` to `http/mapper/`, `HttpLogsRepository.kt` to `http/repository/`, `http/*` to `http/interceptor/` and `local/*` to `http/local/`, with their tests (`HttpLogsTest`, `HttpLogsRepositoryTest`, `http/*Test` → `http/interceptor/`, `local/*Test` → `http/local/`)
- [x] 2.3 With `git mv`, rename the Room schema folder to `schemas/pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogsDatabase/`, keeping `1.json` unchanged
- [x] 2.4 Update the `package` lines and imports in infrastructure main and test files, including the domain imports from group 1. Verify that `./gradlew :cabitools-sdk-infrastructure:testDebugUnitTest :cabitools-sdk-infrastructure:compileDebugAndroidTestKotlin` passes, and that `schemas/` holds only the new folder, with `1.json` identical to `develop`

## 3. Presentation and application imports

- [x] 3.1 Update the imports in `:cabitools-sdk-presentation` (main and test) and `:cabitools-sdk-application` (`SdkContainer`, the header rules mapping and their tests) to the new packages. Verify that `./gradlew :cabitools-sdk-presentation:testDebugUnitTest :cabitools-sdk-application:testDebugUnitTest` passes

## 4. Docs and checks

- [x] 4.1 Update `CLAUDE.md`: domain and infrastructure are organized by feature (`app`, `device`, `http`; domain sub-packages `model`, `repository`, `usecase`, infrastructure `mapper`, `repository`, plus `http/interceptor` and `http/local`), and mappers live in each feature's `mapper` package (presentation keeps `…presentation.mapper`)
- [x] 4.2 Verify with a script that every domain and infrastructure Kotlin file's `package` line matches its folder, that no file is left in the old packages (`domain/{model,repository,usecase,mapper}`, `infrastructure/{local,mapper}`, the infrastructure root, and `infrastructure/http` apart from `HttpLogs.kt` and its sub-packages), and that `git grep` finds no import of the old packages outside `openspec/changes/archive/`
- [x] 4.3 Run `./gradlew assembleDebug test :cabitools-sdk-application:koverVerify lint detekt checkNoOpApi` and `:cabitools-sdk-infrastructure:connectedDebugAndroidTest` on an emulator, and verify that all pass with the same number of tests as before (148 unit tests, 1 instrumented in infrastructure)

## Workflow follow-up

- Open the PR from `refactor/feature-packages` into `develop`, and archive the change as its last commit.
