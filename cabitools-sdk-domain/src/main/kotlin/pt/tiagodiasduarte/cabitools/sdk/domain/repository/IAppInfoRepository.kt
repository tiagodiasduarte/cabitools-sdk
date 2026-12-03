package pt.tiagodiasduarte.cabitools.sdk.domain.repository

import pt.tiagodiasduarte.cabitools.sdk.domain.model.AppInfo

public interface IAppInfoRepository {
    public fun getAppInfo(): AppInfo
}
