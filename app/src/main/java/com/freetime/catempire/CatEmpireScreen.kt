package com.freetime.catempire

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.freetime.design.AppTheme
import com.freetime.design.ThemeMode

@Composable
internal fun CatEmpireScreen(
    economy: CatEconomy,
    welcomeTreats: Double,
    onDismissWelcome: () -> Unit,
    onClaimDaily: () -> Unit,
    onPet: () -> Unit,
    onBuy: (Upgrade) -> Unit,
) {
    AppTheme(themeMode = ThemeMode.SYSTEM) {
        DistributionNotice()
        val colors = MaterialTheme.colorScheme
        Scaffold(containerColor = colors.background) { insets ->
            Box(
                modifier = Modifier.fillMaxSize().padding(insets),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier =
                        Modifier.widthIn(max = 560.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        "THE COZY CAT CAFÉ",
                        color = colors.primary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        "Cat Empire",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    MochiCard(economy, onPet)
                    if (welcomeTreats >= 1)
                        OfflineEarningsCard(welcomeTreats, onDismissWelcome)
                    DailyOrderCard(economy, onClaimDaily)
                    UpgradeShop(economy, onBuy)
                    Text(
                        "The café earns treats for up to 8 hours while you're away.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    StoreUpdateCard()
                }
            }
        }
    }
}
