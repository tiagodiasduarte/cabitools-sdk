package pt.tiagodiasduarte.cabitools.sdk.domain.usecase

import pt.tiagodiasduarte.cabitools.sdk.domain.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.repository.IAppInfoRepository

public class GetAppInfoUseCase(
    private val repository: IAppInfoRepository,
) {
    public operator fun invoke(): AppInfo = repository.getAppInfo()
}
