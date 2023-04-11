package dev.russellcullen.moxcounter.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import dev.russellcullen.moxcounter.ui.theme.PlayerColors

@Stable
internal class GridState(
    defaultPlayers: Int,
    defaultLife: Int,
    infoRowExpanded: Boolean,
) {
    private var life = defaultLife

    var tileLayout by mutableStateOf(PlayerLayout(defaultPlayers, false))
        private set

    var players by mutableStateOf(generatePlayers())
        private set

    var dialog by mutableStateOf(null as GridDialog?)
        private set

    var infoRowExpanded by mutableStateOf(infoRowExpanded)
        private set

    fun updatePlayer(playerTile: PlayerTile) {
        players = players.update(playerTile)
    }

    fun reset(life: Int) {
        this.life = life
        players = players.map {
            it.copy(
                life = life,
                counters = emptyList(),
            )
        }
    }

    fun changeLayout(layout: PlayerLayout) {
        tileLayout = layout
        players = generatePlayers()
    }

    fun showInfoRow() {
        infoRowExpanded = true
    }

    fun hideInfoRow() {
        infoRowExpanded = false
    }

    fun openDialog(dialog: GridDialog) {
        this.dialog = dialog
    }

    fun closeDialog() {
        dialog = null
    }

    private fun generatePlayers(): List<PlayerTile> {
        return PlayerColors.shuffled()
            .take(tileLayout.numPlayers)
            .mapIndexed { idx, color ->
                PlayerTile(idx, life, color)
            }
    }
}

@Immutable
internal enum class GridDialog {
    CHANGE_LAYOUT, RESET_GAME, ROLL_DICE
}

internal sealed class LayoutItem {
    object Info : LayoutItem()
    data class SinglePlayer(val flipped: Boolean) : LayoutItem()
    object DoublePlayer : LayoutItem()
}

@Composable
internal fun rememberGridState(
    initNum: Int = 4,
    initLife: Int = 40,
    infoRowExpanded: Boolean = true,
): GridState = remember(initNum, initLife) {
    GridState(
        defaultLife = initLife,
        defaultPlayers = initNum,
        infoRowExpanded = infoRowExpanded,
    )
}

@Composable
internal fun PlayerGrid(
    modifier: Modifier = Modifier,
    state: GridState = rememberGridState(),
) {
    state.dialog?.let { dialog ->
        GridDialogSwitcher(
            dialog = dialog,
            onDialogDismiss = { state.closeDialog() },
            onLayoutChange = { state.changeLayout(it) },
            onGameReset = { state.reset(it) },
        )
    }
    Box(modifier) {
        var infoCenter by remember { mutableStateOf(Offset(0f, 0f)) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            var idx = 0
            state.tileLayout.toLayoutItems().forEach { item ->
                when (item) {
                    is LayoutItem.SinglePlayer -> {
                        PlayerView(
                            modifier = Modifier.weight(1f),
                            rotation = if (item.flipped) Rotation.TOP else Rotation.BOTTOM,
                            player = state.players[idx++],
                            onPlayerChange = { state.updatePlayer(it) },
                        )
                    }
                    is LayoutItem.DoublePlayer -> {
                        Row(Modifier.weight(2f)) {
                            PlayerView(
                                modifier = Modifier.weight(1f),
                                rotation = Rotation.LEFT,
                                player = state.players[idx++],
                                onPlayerChange = { state.updatePlayer(it) },
                            )
                            PlayerView(
                                modifier = Modifier.weight(1f),
                                rotation = Rotation.RIGHT,
                                player = state.players[idx++],
                                onPlayerChange = { state.updatePlayer(it) },
                            )
                        }
                    }
                    is LayoutItem.Info -> {
                        AnimatedVisibility(
                            visible = state.infoRowExpanded,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                val center = coords.boundsInRoot().center
                                if (center != Offset.Zero) {
                                    infoCenter = center
                                }
                            },
                        ) {
                            InfoRow(
                                onRowClose = { state.hideInfoRow() },
                                onGameReset = { state.openDialog(GridDialog.RESET_GAME) },
                                onLayoutChange = { state.openDialog(GridDialog.CHANGE_LAYOUT) },
                                onDiceClick = { state.openDialog(GridDialog.ROLL_DICE) },
                            )
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = !state.infoRowExpanded,
            modifier = Modifier
                .positionAt(infoCenter)
                .background(MaterialTheme.colorScheme.background, CircleShape),
            enter = fadeIn() + expandIn(
                expandFrom = Alignment.Center,
                animationSpec = spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                ),
            ),
            exit = fadeOut() + shrinkOut(
                shrinkTowards = Alignment.Center,
                animationSpec = spring(),
            ),
        ) {
            InfoButton(onClick = { state.showInfoRow() })
        }
    }
}

@Composable
private fun GridDialogSwitcher(
    dialog: GridDialog,
    onDialogDismiss: () -> Unit,
    onGameReset: (Int) -> Unit,
    onLayoutChange: (PlayerLayout) -> Unit,
) = when (dialog) {
    GridDialog.ROLL_DICE -> RollDiceDialog(onDialogDismiss)
    GridDialog.CHANGE_LAYOUT -> ChooseLayoutDialog(
        onDismissRequest = onDialogDismiss,
        onLayoutSelect = onLayoutChange,
    )
    GridDialog.RESET_GAME -> ResetGameDialog(
        onDismissRequest = onDialogDismiss,
        onGameReset = onGameReset,
    )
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
    val pairs = remaining / 2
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

private fun List<PlayerTile>.update(item: PlayerTile) = map { if (item.id == it.id) item else it }

private fun Modifier.positionAt(offset: Offset) = layout { measurable, constraints ->
    val view = measurable.measure(constraints)
    val size = IntOffset(view.width, view.height)
    layout(view.width, view.height) {
        view.placeRelative(offset.round() - size / 2f)
    }
}
