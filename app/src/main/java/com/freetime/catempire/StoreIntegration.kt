package com.freetime.catempire

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.freetime.store.LumaStoreClient
import com.freetime.updater.LumaUpdater
import com.freetime.updater.UpdateCheck
import com.freetime.updater.checkInstalledApp
import com.freetime.warn.FreetimeWarn
import com.freetime.warn.rememberFreetimeWarnState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun DistributionNotice() {
    val context = LocalContext.current
    val warning =
        rememberFreetimeWarnState(
            context = context,
            appName = stringResource(R.string.app_name),
            versionCode = BuildConfig.VERSION_CODE.toLong(),
        )
    FreetimeWarn(
        state = warning,
        onLearnMore = {
            context.openHttps("")
        },
    )
}

@Composable
internal fun StoreUpdateCard() {
    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<StoreUpdateStatus?>(null) }
    var openFailed by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Luma Store", style = MaterialTheme.typography.titleMedium)
            Text(
                "Checking for updates needs internet. Your café and save work offline.",
            )
            OutlinedButton(
                enabled = !checking,
                onClick = {
                    checking = true
                    status = null
                    openFailed = false
                    scope.launch {
                        try {
                            status = checkStoreUpdate(context, appName)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            status =
                                StoreUpdateStatus(
                                    "Couldn't check for updates. Check your connection and try again.",
                                )
                        } finally {
                            checking = false
                        }
                    }
                },
            ) {
                Text(
                    if (checking) "Checking for updates…"
                    else "Check for updates",
                )
            }
            status?.let { result ->
                Text(result.message)
                result.downloadUrl?.let { url ->
                    OutlinedButton(
                        onClick = { openFailed = !context.openHttps(url) },
                    ) {
                        Text("Open update in browser")
                    }
                }
            }
            if (openFailed) Text("Couldn't open the update link.")
        }
    }
}

private data class StoreUpdateStatus(
    val message: String,
    val downloadUrl: String? = null,
)

private suspend fun checkStoreUpdate(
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

private fun String.isHttpsLink(): Boolean =
    Uri.parse(this).let {
        it.scheme.equals("https", ignoreCase = true) && !it.host.isNullOrBlank()
    }

private fun Context.openHttps(url: String): Boolean {
    if (!url.isHttpsLink()) return false
    return try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
