package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.game.Player
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.ui.board.dialog.ChooseLayoutDialog
import dev.russellcullen.moxcounter.ui.board.dialog.CommanderDamageDialog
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
            playersById = playersById,
            onCommanderDamageChange = { playerId, fromId, delta -> state.changeCommanderDamage(playerId, fromId, delta) },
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
        // Start each game with fresh tiles, so the recent life change doesn't carry over.
        key(state.gameId) {
            PlayerView(
                player = player,
                playersById = playersById,
                highlight = player.id == state.highlightedPlayerId,
                onLifeChange = { delta -> state.changeLife(player.id, delta) },
                onAssignCommanderDamage = { state.openDialog(GameDialog.CommanderDamage(player.id)) },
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
    playersById: Map<Int, Player>,
    onCommanderDamageChange: (playerId: Int, fromId: Int, delta: Int) -> Unit,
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

    is GameDialog.CommanderDamage -> {
        CommanderDamageDialog(
            onDismissRequest = onDialogDismiss,
            currentPlayer = playersById.getValue(dialog.playerId),
            players = playersById.values.toList(),
            onDamageChange = { fromId, delta -> onCommanderDamageChange(dialog.playerId, fromId, delta) },
        )
    }
}
