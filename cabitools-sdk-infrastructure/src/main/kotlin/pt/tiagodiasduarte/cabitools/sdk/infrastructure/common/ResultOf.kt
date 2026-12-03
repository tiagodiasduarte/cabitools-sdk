package pt.tiagodiasduarte.cabitools.sdk.infrastructure.common

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result

/**
 * Runs [block] and wraps its value in [Result.Success], or turns an [Exception] it throws into a
 * [Result.Failure] with the [DataError] built by [error]. A [CancellationException] is rethrown so
 * coroutine cancellation keeps working, and an [Error] (such as running out of memory) propagates.
 */
@Suppress("TooGenericExceptionCaught") // Repositories map any failure of their source to a DataError.
internal inline fun <T> resultOf(error: (Exception) -> DataError, block: () -> T): Result<T> =
    try {
        Result.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Failure(error(e))
    }

/**
 * Wraps each value in [Result.Success]. An [Exception] from upstream is emitted once as a
 * [Result.Failure] with the [DataError] built by [error], and the flow then completes. A
 * [CancellationException] or an [Error] is rethrown.
 */
internal fun <T> Flow<T>.asResult(error: (Exception) -> DataError): Flow<Result<T>> =
    map<T, Result<T>> { Result.Success(it) }
        .catch { e ->
            if (e is CancellationException || e !is Exception) throw e
            emit(Result.Failure(error(e)))
        }
