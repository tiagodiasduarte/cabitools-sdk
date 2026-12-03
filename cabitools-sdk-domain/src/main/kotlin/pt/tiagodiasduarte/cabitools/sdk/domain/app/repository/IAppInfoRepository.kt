package pt.tiagodiasduarte.cabitools.sdk.domain.app.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo

public interface IAppInfoRepository {
    public fun getAppInfo(): AppInfo
}
