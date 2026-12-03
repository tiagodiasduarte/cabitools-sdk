package pt.tiagodiasduarte.cabitools.sdk.domain.app.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result

public interface IAppInfoRepository {
    public fun getAppInfo(): Result<AppInfo>
}
