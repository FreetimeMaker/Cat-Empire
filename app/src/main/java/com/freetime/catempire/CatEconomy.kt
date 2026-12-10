package com.freetime.catempire

import kotlin.math.ceil
import kotlin.math.pow

internal const val MAX_OFFLINE_MILLIS = 8 * 60 * 60 * 1000L

internal enum class Upgrade(
    val title: String,
    val description: String,
    val baseCost: Int,
    val treatsPerSecond: Int = 0,
) {
    SCRATCHER("Velvet Scratcher", "+1 treat per pet", 10),
    BISCUIT_MAKER("Biscuit Maker", "+1 treat / sec", 15, 1),
    CAFE_CAT("Cat Café Barista", "+5 treats / sec", 90, 5),
    NAP_CREW("Nap Club Captain", "+24 treats / sec", 450, 24),
    ROYAL_CAT("Royal Maine Coon", "+110 treats / sec", 2600, 110);

    fun cost(owned: Int): Double = ceil(baseCost * 1.18.pow(owned))
}

internal const val PURR_CHARGE_PETS = 20
internal const val PURR_PARTY_PETS = 10
internal const val PURR_MULTIPLIER = 3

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

internal data class CatEconomy(
    val treats: Double = 0.0,
    val levels: Map<Upgrade, Int> = emptyMap(),
    val purrStep: Int = 0,
    val daily: DailyProgress = DailyProgress(),
) {
    fun owned(upgrade: Upgrade): Int = levels[upgrade] ?: 0

    val treatsPerPet: Int
        get() = 1 + owned(Upgrade.SCRATCHER)

    val treatsPerSecond: Int
        get() = Upgrade.entries.sumOf { it.treatsPerSecond * owned(it) }

    val partyPetsLeft: Int
        get() =
            if (purrStep < PURR_CHARGE_PETS) 0
            else PURR_CHARGE_PETS + PURR_PARTY_PETS - purrStep

    val currentPetReward: Int
        get() = treatsPerPet * if (partyPetsLeft > 0) PURR_MULTIPLIER else 1

    val dailyReward: Double
        get() = 40.0 + treatsPerPet * 10.0 + treatsPerSecond * 60.0

    fun pet(): CatEconomy =
        copy(
            treats = treats + currentPetReward,
            purrStep = (purrStep + 1) % (PURR_CHARGE_PETS + PURR_PARTY_PETS),
            daily =
                daily.copy(
                    pets = (daily.pets + 1).coerceAtMost(daily.order.pets),
                ),
        )

    fun claimDaily(): CatEconomy =
        if (!daily.complete || daily.claimed) this
        else
            copy(
                treats = treats + dailyReward,
                daily = daily.copy(claimed = true),
            )

    fun earning(elapsedMillis: Long): Double =
        treatsPerSecond * (elapsedMillis.coerceAtLeast(0) / 1000.0)

    fun advance(elapsedMillis: Long): CatEconomy =
        copy(treats = treats + earning(elapsedMillis))

    fun buy(upgrade: Upgrade): CatEconomy {
        val level = owned(upgrade)
        val price = upgrade.cost(level)
        if (!price.isFinite() || treats < price) return this
        return copy(
            treats = treats - price,
            levels = levels + (upgrade to level + 1),
            daily =
                daily.copy(
                    purchases =
                        (daily.purchases + 1).coerceAtMost(
                            daily.order.purchases,
                        ),
                ),
        )
    }
}

internal fun offlineElapsed(savedAt: Long, now: Long): Long =
    if (savedAt > 0 && now > savedAt)
        (now - savedAt).coerceAtMost(MAX_OFFLINE_MILLIS)
    else 0
