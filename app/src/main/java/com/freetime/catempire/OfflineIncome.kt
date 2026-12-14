package com.freetime.catempire

internal const val MAX_OFFLINE_MILLIS = 8 * 60 * 60 * 1000L

internal fun offlineElapsed(savedAt: Long, now: Long): Long =
    if (savedAt > 0 && now > savedAt)
        (now - savedAt).coerceAtMost(MAX_OFFLINE_MILLIS)
    else 0
