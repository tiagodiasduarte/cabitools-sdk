package pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpHeader
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogDetail
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpLogItem
import pt.tiagodiasduarte.cabitools.sdk.domain.http.model.HttpMessage
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogEntity
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogsDatabase
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogsStore

@RunWith(AndroidJUnit4::class)
class HttpLogsRepositoryTest {

    private val testScope = TestScope()
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        HttpLogsDatabase::class.java,
    ).allowMainThreadQueries().build()
    private val store = HttpLogsStore(db.httpLogsDao(), testScope.backgroundScope, clock = { NOW })
    private val repository = HttpLogsRepository(store)

    @After
    fun tearDown() = db.close()

    @Test
    fun `given a stored call when the list is observed then it is mapped to a list item`() = testScope.runTest {
        // Given
        store.saveAsync(entity, "{\"q\":1}", "{\"ok\":true}").join()

        // When
        val items = repository.observeLogs().first().data()

        // Then
        assertEquals(
            listOf(HttpLogItem(items.single().id, "POST", URL, NOW, 340L, 201, null, 11L)),
            items,
        )
    }

    @Test
    fun `given a stored call when its detail is read then request and response carry headers and bodies`() =
        testScope.runTest {
            // Given
            store.saveAsync(entity, "{\"q\":1}", "{\"ok\":true}").join()
            val id = repository.observeLogs().first().data().single().id

            // When
            val detail = repository.getLog(id).data()

            // Then
            assertEquals(
                HttpLogDetail(
                    id = id, method = "POST", url = URL, startedAt = NOW, durationMs = 340L, protocol = "h2",
                    statusCode = 201, statusMessage = "Created", error = null,
                    request = HttpMessage(
                        listOf(HttpHeader("Authorization", "****")), "application/json", "{\"q\":1}", 7L, false,
                    ),
                    response = HttpMessage(emptyList(), "application/json", "{\"ok\":true}", 11L, false),
                ),
                detail,
            )
        }

    @Test
    fun `given stored calls when the logs are cleared then the list is empty and the detail is gone`() =
        testScope.runTest {
            // Given
            store.saveAsync(entity, null, null).join()
            val id = repository.observeLogs().first().data().single().id

            // When
            val result = repository.clearLogs()

            // Then
            assertEquals(Result.Success(Unit), result)
            assertEquals(emptyList<HttpLogItem>(), repository.observeLogs().first().data())
            assertNull(repository.getLog(id).data())
        }

    @Test
    fun `given missing logs tables when the list is observed then it emits a local failure`() = testScope.runTest {
        // Given
        dropTables()

        // When
        val result = repository.observeLogs().first()

        // Then
        assertTrue((result as Result.Failure).error is DataError.Local)
    }

    @Test
    fun `given missing logs tables when a detail is read then it returns a local failure`() = testScope.runTest {
        // Given
        dropTables()

        // When
        val result = repository.getLog(1L)

        // Then
        assertTrue((result as Result.Failure).error is DataError.Local)
    }

    @Test
    fun `given missing logs tables when the logs are cleared then it returns a local failure`() = testScope.runTest {
        // Given
        dropTables()

        // When
        val result = repository.clearLogs()

        // Then
        assertTrue((result as Result.Failure).error is DataError.Local)
    }

    /** A real database failure: every query on these tables then throws "no such table". */
    private fun dropTables() = with(db.openHelper.writableDatabase) {
        execSQL("DROP TABLE http_log_bodies")
        execSQL("DROP TABLE http_logs")
    }

    private fun <T> Result<T>.data(): T = (this as Result.Success).data

    private companion object {
        const val NOW = 1_000_000L
        const val URL = "https://api.example.com/orders"
        val entity = HttpLogEntity(
            method = "POST", url = URL, requestedAt = NOW, durationMs = 340L, protocol = "h2",
            responseCode = 201, responseMessage = "Created", error = null,
            requestHeaders = listOf(HttpHeader("Authorization", "****")), requestContentType = "application/json",
            requestBodySize = 7L, requestBodyTruncated = false, responseHeaders = emptyList(),
            responseContentType = "application/json", responseBodySize = 11L, responseBodyTruncated = false,
        )
    }
}
