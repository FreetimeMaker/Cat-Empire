package com.freetime.catempire

import android.content.Context
import com.freetime.store.LumaStoreClient
import com.freetime.updater.LumaUpdater
import com.freetime.updater.UpdateCheck
import com.freetime.updater.checkInstalledApp

internal data class StoreUpdateStatus(
    val message: String,
    val downloadUrl: String? = null,
)

internal suspend fun checkStoreUpdate(
    context: Context,
    appName: String,
): StoreUpdateStatus {
    val matches =
        LumaStoreClient()
            .listApps(platform = "android", search = appName)
            .filter { it.packageName == context.packageName }
    val app =
        matches.singleOrNull()
            ?: return StoreUpdateStatus(
                if (matches.isEmpty())
                    "Cat Empire isn't listed in Luma Store yet."
                else "More than one Luma Store listing matches this app.",
            )
    return when (
        val result = LumaUpdater().checkInstalledApp(context, app.id)
    ) {
        is UpdateCheck.Available ->
            StoreUpdateStatus(
                "Update available: ${result.versionName ?: result.versionCode}",
                result.downloadUrl?.takeIf { it.isHttpsLink() },
            )
        is UpdateCheck.UpToDate -> StoreUpdateStatus("You're up to date.")
        UpdateCheck.MissingVersionCode ->
            StoreUpdateStatus(
                "The store listing doesn't provide a version code.",
            )
        UpdateCheck.PackageMismatch ->
            StoreUpdateStatus("The store listing doesn't match this app.")
    }
}
