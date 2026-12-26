package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

@Stable
sealed class GameDialog {
    @Immutable
    data object NewGame : GameDialog()

    @Immutable
    data object RollDice : GameDialog()

    @Immutable
    data class CommanderDamage(
        val playerId: Int,
    ) : GameDialog()
}
