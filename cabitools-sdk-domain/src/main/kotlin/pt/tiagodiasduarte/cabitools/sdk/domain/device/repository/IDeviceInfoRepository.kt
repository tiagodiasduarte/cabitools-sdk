package pt.tiagodiasduarte.cabitools.sdk.domain.device.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceInfo

public interface IDeviceInfoRepository {
    public fun getDeviceInfo(): Result<DeviceInfo>
}
