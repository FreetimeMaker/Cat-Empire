package com.freetime.catempire

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

internal fun String.isHttpsLink(): Boolean =
    Uri.parse(this).let {
        it.scheme.equals("https", ignoreCase = true) && !it.host.isNullOrBlank()
    }

internal fun Context.openHttps(url: String): Boolean {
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
