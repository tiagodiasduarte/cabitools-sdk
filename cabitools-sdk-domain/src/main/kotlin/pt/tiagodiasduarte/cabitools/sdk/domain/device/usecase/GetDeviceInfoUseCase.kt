package pt.tiagodiasduarte.cabitools.sdk.domain.device.usecase

import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.common.map
import pt.tiagodiasduarte.cabitools.sdk.domain.device.mapper.toDetails
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceDetails
import pt.tiagodiasduarte.cabitools.sdk.domain.device.repository.IDeviceInfoRepository

public class GetDeviceInfoUseCase(
    private val repository: IDeviceInfoRepository,
) {
    public operator fun invoke(): Result<DeviceDetails> = repository.getDeviceInfo().map { it.toDetails() }
}
