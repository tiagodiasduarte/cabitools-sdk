package pt.tiagodiasduarte.cabitools.sdk.domain.http.repository

import kotlinx.coroutines.flow.Flow
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogDetail
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogItem

public interface IHttpLogsRepository {
    /**
     * Logs within the retention period, newest first, updated as calls finish. A read failure is
     * emitted once as a [Result.Failure], and the flow then completes.
     */
    public fun observeLogs(): Flow<Result<List<HttpLogItem>>>

    /** The log with [id], or a success holding null when it no longer exists (cleared or expired). */
    public suspend fun getLog(id: Long): Result<HttpLogDetail?>

    public suspend fun clearLogs(): Result<Unit>
}
