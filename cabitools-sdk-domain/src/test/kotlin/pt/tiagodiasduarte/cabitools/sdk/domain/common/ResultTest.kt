package pt.tiagodiasduarte.cabitools.sdk.domain.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ResultTest {

    @Test
    fun `given a success when it is mapped then the data is transformed`() {
        // Given
        val result: Result<Int> = Result.Success(2)

        // When
        val mapped = result.map { it * 10 }

        // Then
        assertEquals(Result.Success(20), mapped)
    }

    @Test
    fun `given a failure when it is mapped then the same failure is returned without transforming`() {
        // Given
        val failure = Result.Failure(DataError.Local(IllegalStateException("closed")))
        val result: Result<Int> = failure

        // When
        val mapped = result.map<Int, Int> { error("must not be called") }

        // Then
        assertSame(failure, mapped)
    }
}
