package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.ui.board.dialog.ChooseLayoutDialog
import dev.russellcullen.moxcounter.ui.board.dialog.HeroDamageDialog
import dev.russellcullen.moxcounter.ui.board.dialog.ResetGameDialog
import dev.russellcullen.moxcounter.ui.board.dialog.RollDiceDialog
import dev.russellcullen.moxcounter.ui.player.PlayerView
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
internal fun GameBoard(
    modifier: Modifier = Modifier,
    state: GameState = rememberGameState(),
) {
    var highlightedIdx by remember { mutableIntStateOf(-1) }
    LaunchedEffect(highlightedIdx) {
        if (highlightedIdx != -1) {
            delay(2500)
            highlightedIdx = -1
        }
    }
    state.dialog?.let { dialog ->
        GameDialogSwitcher(
            dialog = dialog,
            onDialogDismiss = { state.closeDialog() },
            onLayoutChange = { state.changeLayout(it) },
            onGameReset = { state.reset(it) },
            gameState = state,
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
                onDiceLongClick = { highlightedIdx = Random.nextInt(state.players.size) },
            )
        },
    ) { player, rotation ->
        PlayerView(
            rotation = rotation,
            player = player,
            highlight = state.players.indexOf(player) == highlightedIdx,
            onPlayerChange = { state.updatePlayer(it) },
            onLongPress = {
                val idx = state.players.indexOf(player)
                state.openDialog(GameDialog.HeroDamage(idx))
            },
        )
    }
}

@Composable
private fun GameDialogSwitcher(
    dialog: GameDialog,
    onDialogDismiss: () -> Unit,
    onGameReset: (Int) -> Unit,
    onLayoutChange: (PlayerLayout) -> Unit,
    gameState: GameState,
) = when (dialog) {
    is GameDialog.RollDice -> RollDiceDialog(onDialogDismiss)
    is GameDialog.ChangeLayout -> ChooseLayoutDialog(
        onDismissRequest = onDialogDismiss,
        onLayoutSelect = onLayoutChange,
    )
    is GameDialog.ResetGame -> ResetGameDialog(
        onDismissRequest = onDialogDismiss,
        onGameReset = onGameReset,
    )
    is GameDialog.HeroDamage -> HeroDamageDialog(
        onDismissRequest = onDialogDismiss,
        currentPlayer = gameState.players[dialog.playerIdx],
        layout = gameState.tileLayout,
        players = gameState.players,
        onPlayerUpdate = { gameState.updatePlayer(it) },
    )
}
