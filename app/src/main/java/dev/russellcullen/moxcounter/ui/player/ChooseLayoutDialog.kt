package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.russellcullen.moxcounter.R

const val PLAYERS_MIN = 2
const val PLAYERS_MAX = 6

@Composable
fun ChooseLayoutDialog(
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    var playersSelected by remember { mutableStateOf(0) }
    if (playersSelected.hasAlternateLayout()) {
        AlternateLayoutSelection(
            numPlayers = playersSelected,
            onDismissRequest = onDismissRequest,
            onLayoutSelect = { layout ->
                onLayoutSelect(layout)
                onDismissRequest()
            },
        )
    } else {
        PlayerCountSelection(
            onDismissRequest = onDismissRequest,
            onCountSelected = { num ->
                if (num.hasAlternateLayout()) {
                    playersSelected = num
                } else {
                    onLayoutSelect(PlayerLayout(num, false))
                    onDismissRequest()
                }
            },
        )
    }
}

@Composable
private fun PlayerCountSelection(
    onDismissRequest: () -> Unit,
    onCountSelected: (Int) -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = "Players", style = MaterialTheme.typography.displaySmall)
                Text(text = "Number of players:", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                (PLAYERS_MIN..PLAYERS_MAX).chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        rowItems.forEach { num ->
                            PlayerCountButton(
                                numPlayers = num,
                                onClick = { onCountSelected(num) },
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
private fun PlayerCountButton(
    numPlayers: Int,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.size(80.dp),
        onClick = onClick,
    ) {
        Box(Modifier.fillMaxSize()) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = numPlayers.toString(),
                style = MaterialTheme.typography.displayMedium,
            )
        }
    }
}

@Composable
private fun AlternateLayoutSelection(
    numPlayers: Int,
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    val options = listOf(
        PlayerLayout(numPlayers = numPlayers, endcapLayout = false),
        PlayerLayout(numPlayers = numPlayers, endcapLayout = true),
    ).takeIf { numPlayers.hasAlternateLayout() }.orEmpty()
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = "Layout", style = MaterialTheme.typography.displaySmall)
                Text(text = "Select a layout:", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    options.forEach { layout ->
                        Icon(
                            modifier = Modifier.clickable { onLayoutSelect(layout) },
                            painter = painterResource(layout.toDrawable()),
                            contentDescription = null,
                        )
                    }
                }
            }
        }
    }
}

private fun Int.hasAlternateLayout(): Boolean = this > 2 && this % 2 == 0

private fun PlayerLayout.toDrawable() = when (numPlayers) {
    4 -> if (endcapLayout) R.drawable.layout_4_endcap else R.drawable.layout_4
    6 -> if (endcapLayout) R.drawable.layout_6_endcap else R.drawable.layout_6
    else -> R.drawable.layout
}
