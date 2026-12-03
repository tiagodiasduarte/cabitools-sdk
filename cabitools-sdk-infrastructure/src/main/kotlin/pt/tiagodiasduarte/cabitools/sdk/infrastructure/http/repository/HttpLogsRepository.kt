package pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogDetail
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogItem
import pt.tiagodiasduarte.cabitools.sdk.domain.http.repository.IHttpLogsRepository
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.common.asResult
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.common.resultOf
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogsStore
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.mapper.toDetail
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.mapper.toItem

internal class HttpLogsRepository(private val store: HttpLogsStore) : IHttpLogsRepository {

    override fun observeLogs(): Flow<Result<List<HttpLogItem>>> =
        store.observeSummaries()
            .map { summaries -> summaries.map { it.toItem() } }
            .asResult(DataError::Local)

    override suspend fun getLog(id: Long): Result<HttpLogDetail?> =
        resultOf(DataError::Local) { store.get(id)?.toDetail() }

    override suspend fun clearLogs(): Result<Unit> = resultOf(DataError::Local) { store.clear() }
}
