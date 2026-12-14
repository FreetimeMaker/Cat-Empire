package com.freetime.catempire

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private val saves by lazy {
        GameSaveStore(getSharedPreferences("cat_empire", MODE_PRIVATE))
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
            saves.load().let {
                it.copy(daily = it.daily.forDay(currentCafeDay()))
            }
        val elapsed = offlineElapsed(saves.savedAt, System.currentTimeMillis())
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

    private fun save() = saves.save(economy)
}
