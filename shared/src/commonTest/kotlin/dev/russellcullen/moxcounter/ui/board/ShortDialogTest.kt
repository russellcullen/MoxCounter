package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ShortDialogTest {
    @Test
    fun `every player's commander damage can be reached in a short window`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.SIX_SIDES, startingLife = 40), infoRowExpanded = false)
            state.openDialog(GameDialog.CommanderDamage(playerId = 0))
            setContent {
                // Doubling the density halves the space available, to 384 dp high.
                CompositionLocalProvider(LocalDensity provides Density(2f)) { GameBoard(state = state) }
            }

            onAllNodesWithContentDescription("add damage").onLast().performScrollTo().performClick()

            runOnIdle { assertEquals(mapOf(5 to 1), state.players[0].commanderDamage) }
        }
}
