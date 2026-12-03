package pt.tiagodiasduarte.cabitools.sdk.presentation.mapper

import org.junit.Assert.assertEquals
import org.junit.Test
import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceDetails
import pt.tiagodiasduarte.cabitools.sdk.presentation.R
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.MessageRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.SectionUi

class SettingsSectionMapperTest {

    private val failure = Result.Failure(DataError.System(IllegalStateException("unavailable")))

    @Test
    fun `given app info when it is mapped then it is the same section as the plain info`() {
        // Given
        val info = AppInfo("com.example.host", "2.3.0", 230L)

        // When
        val section = Result.Success(info).toSection()

        // Then
        assertEquals(info.toSection(), section)
    }

    @Test
    fun `given failed app info when it is mapped then the application section has only the unavailable row`() {
        // Given
        val result: Result<AppInfo> = failure

        // When
        val section = result.toSection()

        // Then
        assertEquals(unavailable(R.string.cabitools_section_application), section)
    }

    @Test
    fun `given device details when they are mapped then it is the same section as the plain details`() {
        // Given
        val details = DeviceDetails("Samsung SM-S918B", "15 (API 35)")

        // When
        val section = Result.Success(details).toSection()

        // Then
        assertEquals(details.toSection(), section)
    }

    @Test
    fun `given failed device details when they are mapped then the device section has only the unavailable row`() {
        // Given
        val result: Result<DeviceDetails> = failure

        // When
        val section = result.toSection()

        // Then
        assertEquals(unavailable(R.string.cabitools_section_device), section)
    }

    private fun unavailable(titleRes: Int) =
        SectionUi(titleRes, listOf(MessageRowUi(R.string.cabitools_section_unavailable)))
}
