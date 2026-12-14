package com.freetime.catempire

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
