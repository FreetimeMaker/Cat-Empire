package com.freetime.catempire

import kotlin.math.ceil
import kotlin.math.pow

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
