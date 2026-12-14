package com.freetime.catempire

import android.content.SharedPreferences

internal class GameSaveStore(private val saves: SharedPreferences) {
    val savedAt: Long
        get() = saves.getLong("saved_at", 0L)

    fun load(): CatEconomy =
        CatEconomy(
            treats = Double.fromBits(saves.getLong("treats", 0L)),
            levels = Upgrade.entries.associateWith { saves.getInt(it.name, 0) },
            purrStep = saves.getInt("purr_step", 0),
            daily =
                DailyProgress(
                    day = saves.getInt("daily_day", 0),
                    pets = saves.getInt("daily_pets", 0),
                    purchases = saves.getInt("daily_purchases", 0),
                    claimed = saves.getBoolean("daily_claimed", false),
                ),
        )

    fun save(economy: CatEconomy) {
        val editor =
            saves
                .edit()
                .putLong("treats", economy.treats.toBits())
                .putLong("saved_at", System.currentTimeMillis())
                .putInt("purr_step", economy.purrStep)
                .putInt("daily_day", economy.daily.day)
                .putInt("daily_pets", economy.daily.pets)
                .putInt("daily_purchases", economy.daily.purchases)
                .putBoolean("daily_claimed", economy.daily.claimed)
        Upgrade.entries.forEach { editor.putInt(it.name, economy.owned(it)) }
        editor.apply()
    }
}
