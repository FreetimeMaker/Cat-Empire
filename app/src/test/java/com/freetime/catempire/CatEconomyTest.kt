package com.freetime.catempire

import org.junit.Assert.assertEquals
import org.junit.Test

class CatEconomyTest {
    @Test
    fun pettingAndScratcherUpgradesEarnTreats() {
        val starter = CatEconomy().pet()
        assertEquals(1.0, starter.treats, 0.0)
        assertEquals(starter, starter.buy(Upgrade.SCRATCHER))

        val upgraded = CatEconomy(treats = 10.0).buy(Upgrade.SCRATCHER)
        assertEquals(0.0, upgraded.treats, 0.0)
        assertEquals(2.0, upgraded.pet().treats, 0.0)
        assertEquals(12.0, Upgrade.SCRATCHER.cost(1), 0.0)
    }

    @Test
    fun recruitedCatsStackAndKeepFractionalEarnings() {
        val cafe =
            CatEconomy(treats = 105.0)
                .buy(Upgrade.BISCUIT_MAKER)
                .buy(Upgrade.CAFE_CAT)
        assertEquals(6, cafe.treatsPerSecond)
        assertEquals(1.5, cafe.advance(250).treats, 0.0)
        assertEquals(0.0, cafe.advance(-250).treats, 0.0)
    }

    @Test
    fun purrPartyStartsAfterChargingAndBoostsExactlyTenPets() {
        var cafe = CatEconomy()
        repeat(PURR_CHARGE_PETS) { cafe = cafe.pet() }
        assertEquals(PURR_CHARGE_PETS.toDouble(), cafe.treats, 0.0)
        assertEquals(PURR_PARTY_PETS, cafe.partyPetsLeft)
        repeat(PURR_PARTY_PETS) { cafe = cafe.pet() }
        assertEquals(
            (PURR_CHARGE_PETS + PURR_PARTY_PETS * PURR_MULTIPLIER).toDouble(),
            cafe.treats,
            0.0,
        )
        assertEquals(0, cafe.purrStep)
        assertEquals(1, cafe.currentPetReward)
    }

    @Test
    fun dailyOrderRequiresBothGoalsAndCanOnlyBeClaimedOnce() {
        val progress = DailyProgress(day = 1, pets = DailyOrder.CAFE_PREP.pets)
        val cafe = CatEconomy(treats = 15.0, daily = progress)
        assertEquals(cafe, cafe.claimDaily())
        val ready = cafe.buy(Upgrade.BISCUIT_MAKER)
        assertEquals(1f, ready.daily.fraction, 0f)
        val claimed = ready.claimDaily()
        assertEquals(110.0, claimed.treats, 0.0)
        assertEquals(claimed, claimed.claimDaily())
        assertEquals(claimed.daily, claimed.daily.forDay(1))
        assertEquals(DailyProgress(day = 2), claimed.daily.forDay(2))
    }

    @Test
    fun offlineTimeIsCappedAndIgnoresMissingOrFutureSaves() {
        assertEquals(0L, offlineElapsed(0, 5_000))
        assertEquals(0L, offlineElapsed(5_000, 1_000))
        assertEquals(4_000L, offlineElapsed(1_000, 5_000))
        assertEquals(
            MAX_OFFLINE_MILLIS,
            offlineElapsed(1_000, MAX_OFFLINE_MILLIS * 2),
        )
    }
}
