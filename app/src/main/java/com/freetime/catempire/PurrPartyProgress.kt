package com.freetime.catempire

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PurrPartyProgress(economy: CatEconomy, heroInk: Color) {
    val inParty = economy.partyPetsLeft > 0
    val partyProgress =
        if (inParty) {
            economy.partyPetsLeft.toFloat() / PURR_PARTY_PETS
        } else {
            economy.purrStep.toFloat() / PURR_CHARGE_PETS
        }
    Text(
        if (inParty)
            "Purr Party! ${economy.partyPetsLeft} triple-treat pets left"
        else "Purr Party charge · ${economy.purrStep}/$PURR_CHARGE_PETS",
        style = MaterialTheme.typography.labelLarge,
        color = heroInk,
    )
    LinearWavyProgressIndicator(
        progress = { partyProgress },
        modifier = Modifier.fillMaxWidth(),
        color = heroInk,
        trackColor = heroInk.copy(alpha = 0.24f),
    )
}
