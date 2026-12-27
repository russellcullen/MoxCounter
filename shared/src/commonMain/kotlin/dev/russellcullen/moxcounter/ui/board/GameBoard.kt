package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.ui.board.dialog.ChooseLayoutDialog
import dev.russellcullen.moxcounter.ui.board.dialog.ResetGameDialog
import dev.russellcullen.moxcounter.ui.board.dialog.RollDiceDialog
import dev.russellcullen.moxcounter.ui.player.PlayerView
import kotlinx.coroutines.launch

@Composable
internal fun GameBoard(
    modifier: Modifier = Modifier,
    state: GameState = rememberGameState(),
) {
    val scope = rememberCoroutineScope()
    val playersById = remember(state.players) { state.players.associateBy { it.id } }
    state.dialog?.let { dialog ->
        GameDialogSwitcher(
            dialog = dialog,
            onDialogDismiss = { state.closeDialog() },
            onLayoutChange = {
                state.changeLayout(it)
                scope.launch { state.animatePlayerHighlight() }
            },
            onGameReset = {
                state.reset(it)
                scope.launch { state.animatePlayerHighlight() }
            },
        )
    }
    LayoutGrid(
        modifier = modifier.alwaysPortrait(landscapeRotation()),
        layout = state.tileLayout,
        items = state.players,
        infoRowExpanded = state.infoRowExpanded,
        infoButton = {
            InfoButton(onClick = { state.showInfoRow() })
        },
        infoRow = {
            InfoRow(
                onRowClose = { state.hideInfoRow() },
                onGameReset = { state.openDialog(GameDialog.ResetGame) },
                onLayoutChange = { state.openDialog(GameDialog.ChangeLayout) },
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

@Composable
private fun GameDialogSwitcher(
    dialog: GameDialog,
    onDialogDismiss: () -> Unit,
    onGameReset: (Int) -> Unit,
    onLayoutChange: (PlayerLayout) -> Unit,
) = when (dialog) {
    is GameDialog.RollDice -> {
        RollDiceDialog(onDialogDismiss)
    }

    is GameDialog.ChangeLayout -> {
        ChooseLayoutDialog(
            onDismissRequest = onDialogDismiss,
            onLayoutSelect = onLayoutChange,
        )
    }

    is GameDialog.ResetGame -> {
        ResetGameDialog(
            onDismissRequest = onDialogDismiss,
            onGameReset = onGameReset,
        )
    }
}
