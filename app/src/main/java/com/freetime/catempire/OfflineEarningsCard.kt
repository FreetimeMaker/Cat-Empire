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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun OfflineEarningsCard(
    welcomeTreats: Double,
    onDismissWelcome: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = colors.secondaryContainer,
            ),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                "Welcome back!",
                style = MaterialTheme.typography.titleMedium,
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
