package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.ui.board.dialog.ChooseLayoutDialog
import dev.russellcullen.moxcounter.ui.board.dialog.HeroDamageDialog
import dev.russellcullen.moxcounter.ui.board.dialog.ResetGameDialog
import dev.russellcullen.moxcounter.ui.board.dialog.RollDiceDialog
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.player.PlayerView
import kotlinx.coroutines.launch

@Composable
internal fun GameBoard(
    modifier: Modifier = Modifier,
    state: GameState = rememberGameState(),
) {
    val scope = rememberCoroutineScope()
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
            players = state.players,
            onPlayerUpdate = { state.updatePlayer(it) },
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
                playersById = state.players.associateBy { it.id },
                highlight = state.players.indexOf(player) == state.highlightedIdx,
                onPlayerChange = { state.updatePlayer(it) },
                onAssignHeroDamage = {
                    val idx = state.players.indexOf(player)
                    state.openDialog(GameDialog.HeroDamage(idx))
                },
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
    players: List<PlayerTile>,
    onPlayerUpdate: (PlayerTile) -> Unit,
) = when (dialog) {
    is GameDialog.RollDice -> RollDiceDialog(onDialogDismiss)
    is GameDialog.ChangeLayout ->
        ChooseLayoutDialog(
            onDismissRequest = onDialogDismiss,
            onLayoutSelect = onLayoutChange,
        )
    is GameDialog.ResetGame ->
        ResetGameDialog(
            onDismissRequest = onDialogDismiss,
            onGameReset = onGameReset,
        )
    is GameDialog.HeroDamage ->
        HeroDamageDialog(
            onDismissRequest = onDialogDismiss,
            currentPlayer = players[dialog.playerIdx],
            players = players,
            onPlayerUpdate = onPlayerUpdate,
        )
}
