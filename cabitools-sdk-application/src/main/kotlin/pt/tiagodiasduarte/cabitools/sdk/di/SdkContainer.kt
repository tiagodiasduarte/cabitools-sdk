package pt.tiagodiasduarte.cabitools.sdk.di

import android.content.Context
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.AppInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.DeviceInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.HttpLogs
import pt.tiagodiasduarte.cabitools.sdk.presentation.PresentationDependencies
import pt.tiagodiasduarte.cabitools.sdk.domain.repository.IAppInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.repository.IDeviceInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.repository.IHttpLogsRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.usecase.GetAppInfoUseCase
import pt.tiagodiasduarte.cabitools.sdk.domain.usecase.GetDeviceInfoUseCase

/** Manual dependency wiring; no DI framework is imposed on host apps. */
internal class SdkContainer(context: Context) : PresentationDependencies {

    private val appContext: Context = context.applicationContext

    private val appInfoRepository: IAppInfoRepository by lazy { AppInfoRepository(appContext) }
    private val deviceInfoRepository: IDeviceInfoRepository by lazy { DeviceInfoRepository() }

    override val getAppInfo: GetAppInfoUseCase by lazy { GetAppInfoUseCase(appInfoRepository) }
    override val getDeviceInfo: GetDeviceInfoUseCase by lazy { GetDeviceInfoUseCase(deviceInfoRepository) }

    override val httpLogsRepository: IHttpLogsRepository by lazy { HttpLogs.repository(appContext) }
}
