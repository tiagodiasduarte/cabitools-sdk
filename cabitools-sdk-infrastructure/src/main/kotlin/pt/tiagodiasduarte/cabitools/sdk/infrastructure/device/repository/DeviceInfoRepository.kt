package pt.tiagodiasduarte.cabitools.sdk.infrastructure.device.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.device.repository.IDeviceInfoRepository

public class DeviceInfoRepository internal constructor(
    private val source: DeviceBuildSource,
) : IDeviceInfoRepository {

    /** Reads the running device through `android.os.Build`. */
    public constructor() : this(AndroidDeviceBuildSource)

    override fun getDeviceInfo(): DeviceInfo = DeviceInfo(
        manufacturer = source.manufacturer,
        model = source.model,
        androidRelease = source.release,
        apiLevel = source.sdkInt,
    )
}
