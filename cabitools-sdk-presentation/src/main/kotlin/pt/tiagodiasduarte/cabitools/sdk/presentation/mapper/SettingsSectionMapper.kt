package pt.tiagodiasduarte.cabitools.sdk.presentation.mapper

import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.device.model.DeviceDetails
import pt.tiagodiasduarte.cabitools.sdk.presentation.R
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.InfoRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.MessageRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.NavigationRowUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.SectionUi
import pt.tiagodiasduarte.cabitools.sdk.presentation.common.UiText
import pt.tiagodiasduarte.cabitools.sdk.presentation.navigation.CabitoolsRoute

/** Maps the app and device info to the settings screen's sections. */
internal fun AppInfo.toSection() = SectionUi(
    titleRes = R.string.cabitools_section_application,
    rows = listOf(
        InfoRowUi(
            R.string.cabitools_label_version_name,
            versionName?.let { UiText.Plain(it) } ?: UiText.Resource(R.string.cabitools_value_unknown),
        ),
        InfoRowUi(R.string.cabitools_label_version_code, UiText.Plain(versionCode.toString())),
        InfoRowUi(R.string.cabitools_label_app_id, UiText.Plain(applicationId)),
    ),
)

internal fun DeviceDetails.toSection() = SectionUi(
    titleRes = R.string.cabitools_section_device,
    rows = listOf(
        InfoRowUi(R.string.cabitools_label_model, UiText.Plain(model)),
        InfoRowUi(R.string.cabitools_label_android_version, UiText.Plain(androidVersion)),
    ),
)

/** The Application section, or the section with a "couldn't read" row when the info failed. */
@JvmName("appInfoResultToSection")
internal fun Result<AppInfo>.toSection(): SectionUi = when (this) {
    is Result.Success -> data.toSection()
    is Result.Failure -> unavailableSection(R.string.cabitools_section_application)
}

/** The Device section, or the section with a "couldn't read" row when the info failed. */
@JvmName("deviceDetailsResultToSection")
internal fun Result<DeviceDetails>.toSection(): SectionUi = when (this) {
    is Result.Success -> data.toSection()
    is Result.Failure -> unavailableSection(R.string.cabitools_section_device)
}

private fun unavailableSection(titleRes: Int) = SectionUi(
    titleRes = titleRes,
    rows = listOf(MessageRowUi(R.string.cabitools_section_unavailable)),
)

internal fun logsSection() = SectionUi(
    titleRes = R.string.cabitools_section_logs,
    rows = listOf(NavigationRowUi(R.string.cabitools_label_open_logs, CabitoolsRoute.Logs)),
)
