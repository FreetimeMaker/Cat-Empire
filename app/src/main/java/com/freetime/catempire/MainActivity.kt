package com.freetime.catempire

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.freetime.design.AppTheme
import com.freetime.design.ThemeMode
import java.text.NumberFormat
import java.util.Calendar
import kotlin.math.floor

class MainActivity : ComponentActivity() {
    private val saves by lazy {
        getSharedPreferences("cat_empire", MODE_PRIVATE)
    }
    private val handler = Handler(Looper.getMainLooper())
    private var economy by mutableStateOf(CatEconomy())
    private var welcomeTreats by mutableStateOf(0.0)
    private var lastTick = 0L
    private val ticker =
        object : Runnable {
            override fun run() {
                settleIncome()
                handler.postDelayed(this, 250)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatEmpireScreen(
                economy = economy,
                welcomeTreats = welcomeTreats,
                onDismissWelcome = { welcomeTreats = 0.0 },
                onClaimDaily = {
                    settleIncome()
                    economy = economy.claimDaily()
                    save()
                },
                onPet = {
                    settleIncome()
                    economy = economy.pet()
                    save()
                },
                onBuy = { upgrade ->
                    settleIncome()
                    economy = economy.buy(upgrade)
                    save()
                },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        val restored =
            CatEconomy(
                treats = Double.fromBits(saves.getLong("treats", 0L)),
                levels =
                    Upgrade.entries.associateWith { saves.getInt(it.name, 0) },
                purrStep = saves.getInt("purr_step", 0),
                daily =
                    DailyProgress(
                            day = saves.getInt("daily_day", 0),
                            pets = saves.getInt("daily_pets", 0),
                            purchases = saves.getInt("daily_purchases", 0),
                            claimed = saves.getBoolean("daily_claimed", false),
                        )
                        .forDay(currentCafeDay()),
            )
        val elapsed =
            offlineElapsed(
                saves.getLong("saved_at", 0L),
                System.currentTimeMillis(),
            )
        val earned = restored.earning(elapsed)
        if (earned >= 1) welcomeTreats = earned
        economy = restored.advance(elapsed)
        lastTick = SystemClock.elapsedRealtime()
        save()
        handler.post(ticker)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        settleIncome()
        save()
        super.onStop()
    }

    private fun settleIncome() {
        val now = SystemClock.elapsedRealtime()
        economy =
            economy.advance(now - lastTick).let {
                val daily = it.daily.forDay(currentCafeDay())
                if (daily == it.daily) it else it.copy(daily = daily)
            }
        lastTick = now
    }

    private fun save() {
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

private fun currentCafeDay(): Int =
    Calendar.getInstance().run {
        get(Calendar.YEAR) * 366 + get(Calendar.DAY_OF_YEAR)
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CatEmpireScreen(
    economy: CatEconomy,
    welcomeTreats: Double,
    onDismissWelcome: () -> Unit,
    onClaimDaily: () -> Unit,
    onPet: () -> Unit,
    onBuy: (Upgrade) -> Unit,
) {
    val inParty = economy.partyPetsLeft > 0
    val petCorner by
        animateDpAsState(
            if (inParty) 32.dp else 62.dp,
            label = "Mochi button shape",
        )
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
                    val heroColor =
                        if (inParty) colors.tertiaryContainer
                        else colors.primaryContainer
                    val heroInk =
                        if (inParty) colors.onTertiaryContainer
                        else colors.onPrimaryContainer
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
                        val partyProgress =
                            if (inParty) {
                                economy.partyPetsLeft.toFloat() /
                                    PURR_PARTY_PETS
                            } else {
                                economy.purrStep.toFloat() / PURR_CHARGE_PETS
                            }
                        Text(
                            if (inParty)
                                "Purr Party! ${economy.partyPetsLeft} triple-treat pets left"
                            else
                                "Purr Party charge · ${economy.purrStep}/$PURR_CHARGE_PETS",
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
                    if (welcomeTreats >= 1) {
                        Card(
                            colors =
                                CardDefaults.cardColors(
                                    containerColor = colors.secondaryContainer,
                                ),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(
                                    "Welcome back!",
                                    style =
                                        MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    "Your cats earned ${formatTreats(welcomeTreats)} treats while you were away.",
                                )
                                OutlinedButton(onClick = onDismissWelcome) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                    DailyOrderCard(economy, onClaimDaily)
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DailyOrderCard(economy: CatEconomy, onClaim: () -> Unit) {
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

private fun formatTreats(amount: Double): String =
    NumberFormat.getIntegerInstance().format(floor(amount))
