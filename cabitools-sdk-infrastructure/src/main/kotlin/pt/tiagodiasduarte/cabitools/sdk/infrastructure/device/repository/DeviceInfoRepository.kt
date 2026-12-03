package pt.tiagodiasduarte.cabitools.sdk.infrastructure.device.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.device.repository.IDeviceInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.common.resultOf

public class DeviceInfoRepository internal constructor(
    private val source: DeviceBuildSource,
) : IDeviceInfoRepository {

    /** Reads the running device through `android.os.Build`. */
    public constructor() : this(AndroidDeviceBuildSource)

    override fun getDeviceInfo(): Result<DeviceInfo> = resultOf(DataError::System) {
        DeviceInfo(
            manufacturer = source.manufacturer,
            model = source.model,
            androidRelease = source.release,
            apiLevel = source.sdkInt,
        )
    }
}
