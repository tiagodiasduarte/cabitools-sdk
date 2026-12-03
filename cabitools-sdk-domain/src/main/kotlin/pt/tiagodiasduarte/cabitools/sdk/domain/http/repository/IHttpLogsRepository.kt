package pt.tiagodiasduarte.cabitools.sdk.domain.http.repository

import kotlinx.coroutines.flow.Flow
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogDetail
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogItem

public interface IHttpLogsRepository {
    /** Logs within the retention period, newest first, updated as calls finish. */
    public fun observeLogs(): Flow<List<HttpLogItem>>

    public suspend fun getLog(id: Long): HttpLogDetail?

    public suspend fun clearLogs()
}
