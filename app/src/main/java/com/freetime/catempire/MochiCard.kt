package com.freetime.catempire

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun MochiCard(economy: CatEconomy, onPet: () -> Unit) {
    val inParty = economy.partyPetsLeft > 0
    val petCorner by
        animateDpAsState(
            if (inParty) 32.dp else 62.dp,
            label = "Mochi button shape",
        )
    val colors = MaterialTheme.colorScheme
    val heroColor =
        if (inParty) colors.tertiaryContainer else colors.primaryContainer
    val heroInk =
        if (inParty) colors.onTertiaryContainer else colors.onPrimaryContainer
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .background(
                    heroColor,
                    RoundedCornerShape(36.dp),
                )
                .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            formatTreats(economy.treats),
            style = MaterialTheme.typography.displayMedium,
            color = heroInk,
        )
        Text(
            "TREATS IN THE JAR",
            style = MaterialTheme.typography.labelLarge,
            color = heroInk,
        )
        Button(
            onClick = onPet,
            shape = RoundedCornerShape(petCorner),
            modifier = Modifier.size(124.dp),
        ) {
            Text("Pet Mochi", textAlign = TextAlign.Center)
        }
        Text(
            "Pet Mochi · +${economy.currentPetReward} per pet",
            color = heroInk,
        )
        Text(
            "${economy.treatsPerSecond} treats / sec",
            color = heroInk,
        )
        PurrPartyProgress(economy, heroInk)
    }
}
