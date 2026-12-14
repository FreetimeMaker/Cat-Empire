package com.freetime.catempire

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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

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
