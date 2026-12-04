package pt.tiagodiasduarte.cabitools.sdk.presentation.ui.logs

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogDetail
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogItem
import pt.tiagodiasduarte.cabitools.sdk.domain.http.repository.IHttpLogsRepository

/** Logs held in memory. Each `*Error` makes that call fail with it instead. */
internal class FakeHttpLogsRepository(
    items: List<HttpLogItem> = emptyList(),
    private val details: Map<Long, HttpLogDetail> = emptyMap(),
    private val loadError: DataError? = null,
    private val readError: DataError? = null,
    private val clearError: DataError? = null,
) : IHttpLogsRepository {

    val logs = MutableStateFlow(items)
    var clears = 0

    override fun observeLogs(): Flow<Result<List<HttpLogItem>>> =
        if (loadError != null) flowOf(Result.Failure(loadError)) else logs.map { Result.Success(it) }

    override suspend fun getLog(id: Long): Result<HttpLogDetail?> =
        if (readError != null) Result.Failure(readError) else Result.Success(details[id])

    override suspend fun clearLogs(): Result<Unit> {
        clears++
        if (clearError != null) return Result.Failure(clearError)
        logs.value = emptyList()
        return Result.Success(Unit)
    }

    companion object {
        val localError = DataError.Local(IllegalStateException("database unavailable"))
    }
}
