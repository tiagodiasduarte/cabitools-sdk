package pt.tiagodiasduarte.cabitools.sdk.domain.app.usecase

import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.app.repository.IAppInfoRepository

public class GetAppInfoUseCase(
    private val repository: IAppInfoRepository,
) {
    public operator fun invoke(): AppInfo = repository.getAppInfo()
}
