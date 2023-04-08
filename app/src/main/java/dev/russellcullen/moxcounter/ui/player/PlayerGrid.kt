package dev.russellcullen.moxcounter.ui.player

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round

private sealed class LayoutItem {
    object Info: LayoutItem()
    data class SinglePlayer(val flipped: Boolean): LayoutItem()
    object DoublePlayer: LayoutItem()
}

@Preview
@Composable
fun PlayerGrid(
    modifier: Modifier = Modifier,
    initNum: Int = 4,
    initLife: Int = 40,
) {
    var layout by remember { mutableStateOf(PlayerLayout(initNum, false)) }
    var life by remember { mutableStateOf(initLife) }
    var players by remember(layout, life) {
        mutableStateOf(List(layout.numPlayers) { PlayerTile(it, life) })
    }
    var showLayoutDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDiceDialog by remember { mutableStateOf(false) }
    var infoExpanded by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        infoExpanded = false
    }
    if (showLayoutDialog) {
        ChooseLayoutDialog(
            onDismissRequest = { showLayoutDialog = false },
            onLayoutSelect = { layout = it }
        )
    }
    if (showResetDialog) {
        ResetGameDialog(
            onDismissRequest = { showResetDialog = false },
            onGameReset = { life = it },
        )
    }
    if (showDiceDialog) {
        RollDiceDialog { showDiceDialog = false }
    }
    Box(modifier) {
        var infoCenter by remember { mutableStateOf(Offset(0f, 0f)) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            var idx = 0
            layout.toLayoutItems().forEach { item ->
                when (item) {
                    is LayoutItem.SinglePlayer -> {
                        PlayerView(
                            modifier = Modifier.weight(1f),
                            rotation = if (item.flipped) Rotation.TOP else Rotation.BOTTOM,
                            player = players[idx++],
                            onPlayerChange = { players = players.update(it) },
                        )
                    }
                    is LayoutItem.DoublePlayer -> {
                        Row(Modifier.weight(2f)) {
                            PlayerView(
                                modifier = Modifier.weight(1f),
                                rotation = Rotation.LEFT,
                                player = players[idx++],
                                onPlayerChange = { players = players.update(it) },
                            )
                            PlayerView(
                                modifier = Modifier.weight(1f),
                                rotation = Rotation.RIGHT,
                                player = players[idx++],
                                onPlayerChange = { players = players.update(it) },
                            )
                        }
                    }
                    is LayoutItem.Info -> {
                        AnimatedVisibility(
                            visible = infoExpanded,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                val center = coords.boundsInRoot().center
                                if (center != Offset.Zero) {
                                    infoCenter = center
                                }
                            },
                        ) {
                            InfoRow(
                                onRowClose = { infoExpanded = false },
                                onGameReset = { showResetDialog = true },
                                onLayoutChange = { showLayoutDialog = true },
                                onDiceClick = { showDiceDialog = true },
                            )
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = !infoExpanded,
            modifier = Modifier
                .positionAt(infoCenter)
                .background(MaterialTheme.colorScheme.background, CircleShape),
            enter  = fadeIn() + expandIn(
                expandFrom = Alignment.Center,
                animationSpec = spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioMediumBouncy
                )
            ),
            exit = fadeOut() + shrinkOut(
                shrinkTowards = Alignment.Center,
                animationSpec = spring()
            ),
        ) {
            InfoButton(onClick = { infoExpanded = true })
        }
    }
}

private fun PlayerLayout.toLayoutItems(): List<LayoutItem> {
    // Use endcap layout for even number of players when requested, and always for 2 players.
    val shouldEndcap = (endcapLayout && numPlayers % 2 == 0) || numPlayers == 2
    var remaining = numPlayers
    val layout = mutableListOf<LayoutItem>()
    if (shouldEndcap) {
        layout.add(LayoutItem.SinglePlayer(flipped = true))
        remaining--
    }
    val pairs = remaining/2
    repeat(pairs) {
        layout.add(LayoutItem.DoublePlayer)
        remaining -= 2
    }
    if (remaining == 1) {
        layout.add(LayoutItem.SinglePlayer(flipped = false))
    }

    // Insert info row in the center of layout
    layout.add((layout.size + 1) / 2, LayoutItem.Info)

    return layout
}

fun List<PlayerTile>.update(item: PlayerTile) = map { if (item.id == it.id) item else it }

fun Modifier.positionAt(offset: Offset) = layout { measurable, constraints ->
    val view = measurable.measure(constraints)
    val size = IntOffset(view.width, view.height)
    layout(view.width, view.height) {
        view.placeRelative(offset.round() - size / 2f)
    }
}
