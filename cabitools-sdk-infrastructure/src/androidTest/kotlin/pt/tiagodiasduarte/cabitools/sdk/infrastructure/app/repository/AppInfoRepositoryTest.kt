package pt.tiagodiasduarte.cabitools.sdk.infrastructure.app.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result

@RunWith(AndroidJUnit4::class)
class AppInfoRepositoryTest {

    @Test
    fun givenTheRunningPackage_whenAppInfoIsRead_thenItReturnsItsIdAndVersionCode() {
        // Given
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // When
        val result = AppInfoRepository(context).getAppInfo()

        // Then
        val info = (result as Result.Success).data
        assertEquals(context.packageName, info.applicationId)
        assertTrue("version code should be non-negative", info.versionCode >= 0)
    }
}
