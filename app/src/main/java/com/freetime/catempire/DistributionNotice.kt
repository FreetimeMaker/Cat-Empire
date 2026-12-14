package com.freetime.catempire

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.freetime.warn.FreetimeWarn
import com.freetime.warn.rememberFreetimeWarnState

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
