package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.russellcullen.moxcounter.ui.player.PlayerTile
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
                heroDamageMap = emptyMap(),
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

    private fun List<PlayerTile>.update(item: PlayerTile) = map { if (item.id == it.id) item else it }
}

@Immutable
internal sealed class GameDialog {
    object ChangeLayout : GameDialog()
    object ResetGame : GameDialog()
    object RollDice : GameDialog()
    data class HeroDamage(
        val playerIdx: Int,
    ) : GameDialog()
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
