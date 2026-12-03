package pt.tiagodiasduarte.cabitools.sdk.infrastructure.common

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result

class ResultOfTest {

    @Test
    fun `given a block that returns when it runs then the value is a success`() {
        // Given
        val block = { 42 }

        // When
        val result = resultOf(DataError::Local, block)

        // Then
        assertEquals(Result.Success(42), result)
    }

    @Test
    fun `given a block that throws when it runs then the exception becomes a failure with that cause`() {
        // Given
        val cause = IllegalStateException("database closed")

        // When
        val result = resultOf(DataError::Local) { throw cause }

        // Then
        assertEquals(Result.Failure(DataError.Local(cause)), result)
    }

    @Test(expected = CancellationException::class)
    fun `given a block that is cancelled when it runs then the cancellation is rethrown`() {
        // Given
        val cancellation = CancellationException("scope cancelled")

        // When
        resultOf(DataError::Local) { throw cancellation }

        // Then the cancellation propagates (expected exception)
    }

    @Test
    fun `given a block that throws an error when it runs then the error propagates`() {
        // Given
        val error = AssertionError("not an exception")

        // When
        val thrown = runCatching { resultOf(DataError::Local) { throw error } }.exceptionOrNull()

        // Then
        assertSame(error, thrown)
    }

    @Test
    fun `given a flow of values when it is wrapped then each value is a success`() = runTest {
        // Given
        val upstream = flowOf(1, 2)

        // When
        val results = upstream.asResult(DataError::Local).toList()

        // Then
        assertEquals(listOf(Result.Success(1), Result.Success(2)), results)
    }

    @Test
    fun `given a flow that fails after a value when it is wrapped then it emits one failure and completes`() = runTest {
        // Given
        val cause = IllegalStateException("database closed")
        val upstream = flow {
            emit(1)
            throw cause
        }

        // When
        val results = upstream.asResult(DataError::Local).toList()

        // Then
        assertEquals(listOf(Result.Success(1), Result.Failure(DataError.Local(cause))), results)
    }

    @Test
    fun `given a flow that is cancelled when it is wrapped then the cancellation is rethrown, not emitted`() = runTest {
        // Given
        val cancellation = CancellationException("collector cancelled")
        val upstream = flow<Int> { throw cancellation }

        // When
        val thrown = runCatching { upstream.asResult(DataError::Local).toList() }.exceptionOrNull()

        // Then
        assertSame(cancellation, thrown)
    }
}
