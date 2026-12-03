package pt.tiagodiasduarte.cabitools.sdk.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.app.repository.IAppInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.app.usecase.GetAppInfoUseCase
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.device.repository.IDeviceInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.device.usecase.GetDeviceInfoUseCase
import pt.tiagodiasduarte.cabitools.sdk.presentation.R
import pt.tiagodiasduarte.cabitools.sdk.presentation.model.CabitoolsRoute
import pt.tiagodiasduarte.cabitools.sdk.presentation.model.InfoRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.model.MessageRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.model.NavigationRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.model.UiText

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        app: AppInfo = AppInfo("com.example.host", "2.3.0", 230L),
        device: DeviceInfo = DeviceInfo("samsung", "SM-S918B", "15", 35),
    ) = viewModel(Result.Success(app), Result.Success(device))

    private fun viewModel(app: Result<AppInfo>, device: Result<DeviceInfo>) = SettingsViewModel(
        getAppInfo = GetAppInfoUseCase(object : IAppInfoRepository {
            override fun getAppInfo() = app
        }),
        getDeviceInfo = GetDeviceInfoUseCase(object : IDeviceInfoRepository {
            override fun getDeviceInfo() = device
        }),
        dispatcher = dispatcher,
    )

    private val failure = Result.Failure(DataError.System(IllegalStateException("unavailable")))

    @Test
    fun `given loading has not run when the view model is created then it has no sections`() {
        // Given
        val app = AppInfo("com.example.host", "2.3.0", 230L)

        // When
        val vm = viewModel(app = app)

        // Then
        assertTrue(vm.uiState.value.sections.isEmpty())
    }

    @Test
    fun `given app and device info when loading finishes then sections are Application, Device then Logs`() =
        runTest(dispatcher) {
            // Given
            val app = AppInfo("com.example.host", "2.3.0", 230L)

            // When
            val vm = viewModel(app = app).also { advanceUntilIdle() }

            // Then
            assertEquals(
                listOf(
                    R.string.cabitools_section_application,
                    R.string.cabitools_section_device,
                    R.string.cabitools_section_logs,
                ),
                vm.uiState.value.sections.map { it.titleRes },
            )
        }

    @Test
    fun `given loading finishes when the logs section is read then it has an Open Logs row to the logs screen`() =
        runTest(dispatcher) {
            // Given
            val app = AppInfo("com.example.host", "2.3.0", 230L)

            // When
            val vm = viewModel(app = app).also { advanceUntilIdle() }

            // Then
            assertEquals(
                listOf(NavigationRowUi(R.string.cabitools_label_open_logs, CabitoolsRoute.Logs)),
                vm.uiState.value.sections[2].rows,
            )
        }

    @Test
    fun `given host app info when loading finishes then the application section shows its values`() =
        runTest(dispatcher) {
            // Given
            val app = AppInfo("com.example.host", "2.3.0", 230L)

            // When
            val vm = viewModel(app = app).also { advanceUntilIdle() }

            // Then
            assertEquals(
                listOf(
                    InfoRowUi(R.string.cabitools_label_version_name, UiText.Plain("2.3.0")),
                    InfoRowUi(R.string.cabitools_label_version_code, UiText.Plain("230")),
                    InfoRowUi(R.string.cabitools_label_app_id, UiText.Plain("com.example.host")),
                ),
                vm.uiState.value.sections[0].rows,
            )
        }

    @Test
    fun `given a missing version name when loading finishes then it shows the unknown placeholder`() =
        runTest(dispatcher) {
            // Given
            val app = AppInfo("com.example.host", null, 1L)

            // When
            val vm = viewModel(app = app).also { advanceUntilIdle() }

            // Then
            assertEquals(
                UiText.Resource(R.string.cabitools_value_unknown),
                (vm.uiState.value.sections[0].rows[0] as InfoRowUi).value,
            )
        }

    @Test
    fun `given a version code larger than 32 bits when loading finishes then it is shown in full`() =
        runTest(dispatcher) {
            // Given
            val app = AppInfo("com.example.host", "1.0", 3_000_000_000L)

            // When
            val vm = viewModel(app = app).also { advanceUntilIdle() }

            // Then
            assertEquals(UiText.Plain("3000000000"), (vm.uiState.value.sections[0].rows[1] as InfoRowUi).value)
        }

    @Test
    fun `given device info when loading finishes then the device section shows model and android version`() =
        runTest(dispatcher) {
            // Given
            val device = DeviceInfo("samsung", "SM-S918B", "15", 35)

            // When
            val vm = viewModel(device = device).also { advanceUntilIdle() }

            // Then
            assertEquals(
                listOf(
                    InfoRowUi(R.string.cabitools_label_model, UiText.Plain("Samsung SM-S918B")),
                    InfoRowUi(R.string.cabitools_label_android_version, UiText.Plain("15 (API 35)")),
                ),
                vm.uiState.value.sections[1].rows,
            )
        }

    @Test
    fun `given failed app info when loading finishes then the application section shows the unavailable row`() =
        runTest(dispatcher) {
            // Given
            val device = Result.Success(DeviceInfo("samsung", "SM-S918B", "15", 35))

            // When
            val vm = viewModel(app = failure, device = device).also { advanceUntilIdle() }

            // Then
            val sections = vm.uiState.value.sections
            assertEquals(R.string.cabitools_section_application, sections[0].titleRes)
            assertEquals(listOf(MessageRowUi(R.string.cabitools_section_unavailable)), sections[0].rows)
            assertEquals(R.string.cabitools_section_device, sections[1].titleRes)
            assertTrue(sections[1].rows.all { it is InfoRowUi })
            assertEquals(R.string.cabitools_section_logs, sections[2].titleRes)
        }

    @Test
    fun `given failed device info when loading finishes then the device section shows the unavailable row`() =
        runTest(dispatcher) {
            // Given
            val app = Result.Success(AppInfo("com.example.host", "2.3.0", 230L))

            // When
            val vm = viewModel(app = app, device = failure).also { advanceUntilIdle() }

            // Then
            val sections = vm.uiState.value.sections
            assertTrue(sections[0].rows.all { it is InfoRowUi })
            assertEquals(R.string.cabitools_section_device, sections[1].titleRes)
            assertEquals(listOf(MessageRowUi(R.string.cabitools_section_unavailable)), sections[1].rows)
            assertEquals(R.string.cabitools_section_logs, sections[2].titleRes)
        }
}
