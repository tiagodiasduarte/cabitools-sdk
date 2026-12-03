package pt.tiagodiasduarte.cabitools.sdk.domain.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.model.DeviceInfo

public interface IDeviceInfoRepository {
    public fun getDeviceInfo(): DeviceInfo
}
