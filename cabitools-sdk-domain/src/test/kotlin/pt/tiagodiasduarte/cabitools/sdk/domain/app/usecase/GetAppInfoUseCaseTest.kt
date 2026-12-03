package pt.tiagodiasduarte.cabitools.sdk.domain.app.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.app.repository.IAppInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result

class GetAppInfoUseCaseTest {

    private fun useCase(result: Result<AppInfo>) = GetAppInfoUseCase(
        object : IAppInfoRepository {
            override fun getAppInfo() = result
        },
    )

    private fun useCase(info: AppInfo) = useCase(Result.Success(info))

    private fun Result<AppInfo>.data() = (this as Result.Success).data

    @Test
    fun `given host app info in the repository when the use case runs then it returns that info`() {
        // Given
        val info = AppInfo("com.example.host", "2.3.0", 230L)

        // When
        val result = useCase(info)()

        // Then
        assertEquals(Result.Success(info), result)
    }

    @Test
    fun `given a missing version name when the use case runs then the version name stays null`() {
        // Given
        val info = AppInfo("com.example.host", null, 1L)

        // When
        val result = useCase(info)()

        // Then
        assertNull(result.data().versionName)
    }

    @Test
    fun `given a version code larger than 32 bits when the use case runs then it keeps the full value`() {
        // Given
        val info = AppInfo("com.example.host.debug", "1.0", 3_000_000_000L)

        // When
        val result = useCase(info)()

        // Then
        assertEquals(3_000_000_000L, result.data().versionCode)
    }

    @Test
    fun `given the repository fails when the use case runs then it returns the same failure`() {
        // Given
        val failure = Result.Failure(DataError.System(IllegalStateException("package manager died")))

        // When
        val result = useCase(failure)()

        // Then
        assertSame(failure, result)
    }
}
