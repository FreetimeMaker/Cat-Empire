package com.freetime.catempire

import androidx.compose.foundation.layout.size
import java.util.Calendar

internal enum class DailyOrder(
    val title: String,
    val pets: Int,
    val purchases: Int,
) {
    MOCHI_TIME("Mochi's Spa Day", 25, 0),
    CAFE_PREP("Café Makeover", 12, 1),
    FEAST("Biscuit Festival", 35, 1),
}

internal data class DailyProgress(
    val day: Int = 0,
    val pets: Int = 0,
    val purchases: Int = 0,
    val claimed: Boolean = false,
) {
    val order: DailyOrder
        get() = DailyOrder.entries[day % DailyOrder.entries.size]

    val complete: Boolean
        get() = pets >= order.pets && purchases >= order.purchases

    val fraction: Float
        get() =
            (pets.coerceAtMost(order.pets) +
                    purchases.coerceAtMost(order.purchases))
                .toFloat() / (order.pets + order.purchases)

    fun forDay(today: Int): DailyProgress =
        if (today > day) DailyProgress(day = today) else this
}

internal fun currentCafeDay(): Int =
    Calendar.getInstance().run {
        get(Calendar.YEAR) * 366 + get(Calendar.DAY_OF_YEAR)
    }
