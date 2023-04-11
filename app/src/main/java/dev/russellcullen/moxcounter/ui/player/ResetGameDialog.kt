package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

private val defaultLifeOptions = listOf(20, 30, 40, 60)

@Composable
fun ResetGameDialog(
    onDismissRequest: () -> Unit,
    onGameReset: (Int) -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = "Reset Game", style = MaterialTheme.typography.displaySmall)
                Text(text = "Starting life total:", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                defaultLifeOptions.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        rowItems.forEach { life ->
                            InitialLifeButton(
                                initialLife = life,
                                onClick = { onGameReset(life); onDismissRequest() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InitialLifeButton(
    initialLife: Int,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.size(96.dp),
        onClick = onClick,
    ) {
        Box(Modifier.fillMaxSize()) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = initialLife.toString(),
                style = MaterialTheme.typography.displayMedium,
            )
        }
    }
}
