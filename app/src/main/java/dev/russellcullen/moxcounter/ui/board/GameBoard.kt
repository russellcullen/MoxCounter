package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.ui.board.dialog.ChooseLayoutDialog
import dev.russellcullen.moxcounter.ui.board.dialog.ResetGameDialog
import dev.russellcullen.moxcounter.ui.board.dialog.RollDiceDialog
import dev.russellcullen.moxcounter.ui.player.PlayerView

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
