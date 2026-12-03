package pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogsStore
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogDetail
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogItem
import pt.tiagodiasduarte.cabitools.sdk.domain.http.repository.IHttpLogsRepository
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.mapper.toDetail
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.mapper.toItem

internal class HttpLogsRepository(private val store: HttpLogsStore) : IHttpLogsRepository {

    override fun observeLogs(): Flow<List<HttpLogItem>> =
        store.observeSummaries().map { summaries -> summaries.map { it.toItem() } }

    override suspend fun getLog(id: Long): HttpLogDetail? = store.get(id)?.toDetail()

    override suspend fun clearLogs() = store.clear()
}
