package pt.tiagodiasduarte.cabitools.sdk.presentation

import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.app.repository.IAppInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.app.usecase.GetAppInfoUseCase
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.device.repository.IDeviceInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.device.usecase.GetDeviceInfoUseCase
import pt.tiagodiasduarte.cabitools.sdk.domain.http.repository.IHttpLogsRepository
import pt.tiagodiasduarte.cabitools.sdk.presentation.ui.logs.FakeHttpLogsRepository

/** Screens' dependencies backed by fixed values, for tests that render the whole navigation. */
internal class FakePresentationDependencies(
    override val httpLogsRepository: IHttpLogsRepository = FakeHttpLogsRepository(),
) : PresentationDependencies {

    override val getAppInfo = GetAppInfoUseCase(
        object : IAppInfoRepository {
            override fun getAppInfo() = Result.Success(AppInfo("com.example.host", "2.3.0", 230L))
        },
    )

    override val getDeviceInfo = GetDeviceInfoUseCase(
        object : IDeviceInfoRepository {
            override fun getDeviceInfo() = Result.Success(DeviceInfo("samsung", "SM-S918B", "15", 35))
        },
    )
}
