package pt.tiagodiasduarte.cabitools.sdk.infrastructure.app.repository

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import pt.tiagodiasduarte.cabitools.sdk.domain.app.model.AppInfo
import pt.tiagodiasduarte.cabitools.sdk.domain.app.repository.IAppInfoRepository
import pt.tiagodiasduarte.cabitools.sdk.domain.common.DataError
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.infrastructure.common.resultOf

/**
 * Reads the **host** app's package info. `context.packageName` is the host's application id
 * (including any variant suffix), not the SDK's namespace.
 */
public class AppInfoRepository(
    private val context: Context,
) : IAppInfoRepository {

    override fun getAppInfo(): Result<AppInfo> = resultOf(DataError::System) {
        val packageName = context.packageName
        val packageInfo = context.packageManager.packageInfoOf(packageName)
        AppInfo(
            applicationId = packageName,
            versionName = packageInfo.versionName,
            versionCode = PackageInfoCompat.getLongVersionCode(packageInfo),
        )
    }

    private fun PackageManager.packageInfoOf(packageName: String): PackageInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            getPackageInfo(packageName, 0)
        }
}
