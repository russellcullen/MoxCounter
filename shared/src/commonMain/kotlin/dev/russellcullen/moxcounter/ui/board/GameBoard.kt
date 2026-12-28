package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.ui.board.dialog.DicePopup
import dev.russellcullen.moxcounter.ui.board.dialog.NewGameSheet
import dev.russellcullen.moxcounter.ui.player.PlayerView
import kotlinx.coroutines.launch

@Composable
internal fun GameBoard(
    modifier: Modifier = Modifier,
    state: GameState = rememberGameState(),
) {
    val scope = rememberCoroutineScope()
    val playersById = remember(state.players) { state.players.associateBy { it.id } }
    var middle by remember { mutableStateOf(IntOffset.Zero) }
    state.dialog?.let { dialog ->
        GameDialogSwitcher(
            dialog = dialog,
            onDialogDismiss = { state.closeDialog() },
            middle = middle,
            layout = state.tileLayout,
            startingLife = state.game.startingLife,
            onGameStart = { layout, startingLife ->
                state.startNewGame(layout, startingLife)
                scope.launch { state.animatePlayerHighlight() }
            },
        )
    }
    // Seats are places around the table, so they don't mirror in right-to-left languages.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        LayoutGrid(
            modifier = modifier.alwaysPortrait(landscapeRotation()),
            layout = state.tileLayout,
            items = state.players,
            infoRowExpanded = state.infoRowExpanded,
            onInfoCenterChange = { middle = it },
            infoButton = {
                InfoButton(onClick = { state.showInfoRow() })
            },
            infoRow = {
                InfoRow(
                    onRowClose = { state.hideInfoRow() },
                    onNewGame = { state.openDialog(GameDialog.NewGame) },
                    onDiceClick = { state.openDialog(GameDialog.RollDice) },
                )
            },
        ) { player ->
            // Start each game with fresh tiles, so the recent life change and open damage counters don't carry over.
            key(state.gameId) {
                PlayerView(
                    player = player,
                    playersById = playersById,
                    highlight = player.id == state.highlightedPlayerId,
                    canChangeColor = state.infoRowExpanded,
                    onLifeChange = { delta -> state.changeLife(player.id, delta) },
                    onCommanderDamageChange = { fromId, delta -> state.changeCommanderDamage(player.id, fromId, delta) },
                    onColorChange = { color -> state.changeColor(player.id, color) },
                )
            }
        }
    }
}

@Composable
private fun GameDialogSwitcher(
    dialog: GameDialog,
    onDialogDismiss: () -> Unit,
    middle: IntOffset,
    layout: PlayerLayout,
    startingLife: Int,
    onGameStart: (PlayerLayout, Int) -> Unit,
) = when (dialog) {
    is GameDialog.RollDice -> {
        DicePopup(center = middle, onDismissRequest = onDialogDismiss)
    }

    is GameDialog.NewGame -> {
        NewGameSheet(
            layout = layout,
            startingLife = startingLife,
            onDismissRequest = onDialogDismiss,
            onGameStart = onGameStart,
        )
    }
}
