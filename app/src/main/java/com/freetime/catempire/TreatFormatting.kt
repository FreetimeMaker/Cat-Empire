package com.freetime.catempire

import java.text.NumberFormat
import kotlin.math.floor

internal fun formatTreats(amount: Double): String =
    NumberFormat.getIntegerInstance().format(floor(amount))
