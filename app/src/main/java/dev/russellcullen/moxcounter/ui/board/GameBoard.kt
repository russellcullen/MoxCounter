package dev.russellcullen.moxcounter.ui.board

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
import androidx.compose.ui.unit.round
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.player.PlayerView
import dev.russellcullen.moxcounter.ui.player.Rotation
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.PlayerColors

@Stable
internal class GameState(
    defaultPlayers: Int,
    defaultLife: Int,
    infoRowExpanded: Boolean,
) {
    private var life = defaultLife

    var tileLayout by mutableStateOf(PlayerLayout(defaultPlayers, false))
        private set

    var players by mutableStateOf(generatePlayers())
        private set

    var dialog by mutableStateOf(null as GameDialog?)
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

    fun openDialog(dialog: GameDialog) {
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
internal enum class GameDialog {
    CHANGE_LAYOUT, RESET_GAME, ROLL_DICE
}

internal sealed class LayoutItem {
    object Info : LayoutItem()
    data class SinglePlayer(val flipped: Boolean) : LayoutItem()
    object DoublePlayer : LayoutItem()
}

@Composable
internal fun rememberGameState(
    initNum: Int = 4,
    initLife: Int = 40,
    infoRowExpanded: Boolean = true,
): GameState = remember(initNum, initLife, infoRowExpanded) {
    GameState(
        defaultLife = initLife,
        defaultPlayers = initNum,
        infoRowExpanded = infoRowExpanded,
    )
}

@Composable
internal fun GameBoard(
    modifier: Modifier = Modifier,
    state: GameState = rememberGameState(),
) {
    state.dialog?.let { dialog ->
        GameDialogSwitcher(
            dialog = dialog,
            onDialogDismiss = { state.closeDialog() },
            onLayoutChange = { state.changeLayout(it) },
            onGameReset = { state.reset(it) },
        )
    }
    LayoutGrid(
        modifier = modifier,
        layout = state.tileLayout,
        items = state.players,
        infoRowExpanded = state.infoRowExpanded,
        infoButton = {
            InfoButton(onClick = { state.showInfoRow() })
        },
        infoRow = {
            InfoRow(
                onRowClose = { state.hideInfoRow() },
                onGameReset = { state.openDialog(GameDialog.RESET_GAME) },
                onLayoutChange = { state.openDialog(GameDialog.CHANGE_LAYOUT) },
                onDiceClick = { state.openDialog(GameDialog.ROLL_DICE) },
            )
        },
    ) { player, rotation ->
        PlayerView(
            rotation = rotation,
            player = player,
            onPlayerChange = { state.updatePlayer(it) },
        )
    }
}

@Composable
private fun <T> LayoutGrid(
    layout: PlayerLayout,
    items: List<T>,
    modifier: Modifier = Modifier,
    infoRow: @Composable () -> Unit = {},
    infoButton: @Composable () -> Unit = {},
    infoRowExpanded: Boolean = false,
    itemContent: @Composable (T, Rotation) -> Unit,
) {
    Box(modifier) {
        var infoCenter by remember { mutableStateOf(Offset(0f, 0f)) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(GRID_UNIT / 2),
        ) {
            var idx = 0
            layout.toLayoutItems().forEach { item ->
                when (item) {
                    is LayoutItem.SinglePlayer -> {
                        Box(modifier = Modifier.weight(1f)) {
                            itemContent(
                                items[idx++],
                                if (item.flipped) Rotation.TOP else Rotation.BOTTOM,
                            )
                        }
                    }
                    is LayoutItem.DoublePlayer -> {
                        Row(Modifier.weight(2f)) {
                            Box(modifier = Modifier.weight(1f)) {
                                itemContent(items[idx++], Rotation.LEFT)
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                itemContent(items[idx++], Rotation.RIGHT)
                            }
                        }
                    }
                    is LayoutItem.Info -> {
                        AnimatedVisibility(
                            visible = infoRowExpanded,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                val center = coords.boundsInRoot().center
                                if (center != Offset.Zero) {
                                    infoCenter = center
                                }
                            },
                        ) {
                            infoRow()
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = !infoRowExpanded,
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
            infoButton()
        }
    }
}

@Composable
private fun GameDialogSwitcher(
    dialog: GameDialog,
    onDialogDismiss: () -> Unit,
    onGameReset: (Int) -> Unit,
    onLayoutChange: (PlayerLayout) -> Unit,
) = when (dialog) {
    GameDialog.ROLL_DICE -> RollDiceDialog(onDialogDismiss)
    GameDialog.CHANGE_LAYOUT -> ChooseLayoutDialog(
        onDismissRequest = onDialogDismiss,
        onLayoutSelect = onLayoutChange,
    )
    GameDialog.RESET_GAME -> ResetGameDialog(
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
