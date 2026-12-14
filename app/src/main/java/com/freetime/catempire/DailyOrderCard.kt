package com.freetime.catempire

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DailyOrderCard(economy: CatEconomy, onClaim: () -> Unit) {
    val daily = economy.daily
    val order = daily.order
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors =
            CardDefaults.cardColors(containerColor = colors.secondaryContainer),
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "TODAY'S CAFÉ ORDER",
                style = MaterialTheme.typography.labelLarge,
            )
            Text(order.title, style = MaterialTheme.typography.headlineSmall)
            Text("Pet Mochi · ${daily.pets}/${order.pets}")
            if (order.purchases > 0)
                Text("Buy upgrades · ${daily.purchases}/${order.purchases}")
            LinearWavyProgressIndicator(
                progress = { daily.fraction },
                modifier = Modifier.fillMaxWidth(),
                color = colors.onSecondaryContainer,
                trackColor = colors.onSecondaryContainer.copy(alpha = 0.24f),
            )
            when {
                daily.claimed ->
                    Text("Reward collected! A new order arrives tomorrow.")
                daily.complete ->
                    Button(onClick = onClaim) {
                        Text(
                            "Claim ${formatTreats(economy.dailyReward)} treats",
                        )
                    }
                else ->
                    Text("Reward: ${formatTreats(economy.dailyReward)} treats")
            }
        }
    }
}
