package com.freetime.catempire

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun UpgradeShop(economy: CatEconomy, onBuy: (Upgrade) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        "Grow your café",
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        "Spoil Mochi or recruit cats to earn treats, even while you're away.",
        color = colors.onSurfaceVariant,
    )
    Upgrade.entries.forEach { upgrade ->
        UpgradeCard(upgrade, economy, onBuy)
    }
}

@Composable
private fun UpgradeCard(
    upgrade: Upgrade,
    economy: CatEconomy,
    onBuy: (Upgrade) -> Unit,
) {
    val owned = economy.owned(upgrade)
    val cost = upgrade.cost(owned)
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(upgrade.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${upgrade.description} · Owned: $owned",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(
                onClick = { onBuy(upgrade) },
                enabled = cost.isFinite() && economy.treats >= cost,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    if (cost.isFinite()) "Buy · ${formatTreats(cost)} treats"
                    else "Max level",
                )
            }
        }
    }
}
