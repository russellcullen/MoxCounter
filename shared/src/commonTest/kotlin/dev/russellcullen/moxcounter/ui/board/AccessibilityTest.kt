package dev.russellcullen.moxcounter.ui.board

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AccessibilityTest {
    @Test
    fun `life buttons can be used by their labels`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.TWO, startingLife = 40), infoRowExpanded = false)
            setContent { GameBoard(state = state) }

            onAllNodesWithContentDescription("gain life").assertCountEquals(2).onFirst().performClick()
            runOnIdle { assertEquals(listOf(41, 40), state.players.map { it.life }) }

            onAllNodesWithContentDescription("lose life").assertCountEquals(2).onFirst().performClick()
            runOnIdle { assertEquals(listOf(40, 40), state.players.map { it.life }) }

            onAllNodesWithText("+").assertCountEquals(0)
        }

    @Test
    fun `commander damage buttons can be used by their labels`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.TWO, startingLife = 40), infoRowExpanded = false)
            setContent { GameBoard(state = state) }
            onAllNodesWithContentDescription("commander damage").onFirst().performClick()

            onAllNodesWithContentDescription("add damage").assertCountEquals(2).onFirst().performClick()
            runOnIdle { assertEquals(39, state.players[0].totalLife) }

            onNodeWithContentDescription("remove instead of add").performClick()
            onAllNodesWithContentDescription("remove damage").assertCountEquals(2).onFirst().performClick()
            runOnIdle { assertEquals(40, state.players[0].totalLife) }
        }

    @Test
    fun `layouts can be told apart by their labels`() {
        listOf(4 to PlayerLayout.FOUR_SIDES, 6 to PlayerLayout.SIX_SIDES).forEach { (count, expected) ->
            runComposeUiTest {
                val state = GameState(Game.new(PlayerLayout.TWO, startingLife = 40), infoRowExpanded = false)
                setContent { GameBoard(state = state) }
                runOnIdle { state.openDialog(GameDialog.ChangeLayout) }

                onNodeWithText("$count").performClick()
                onNodeWithContentDescription("one player at each end").assertExists()
                onNodeWithContentDescription("everyone along the sides").performClick()

                runOnIdle { assertEquals(expected, state.tileLayout) }
            }
        }
    }

    @Test
    fun `everything that can be tapped has a name`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_ENDS, startingLife = 40), infoRowExpanded = true)
            setContent { GameBoard(state = state) }
            onAllNodesWithContentDescription("commander damage").onFirst().performClick()

            val named = hasContentDescription("", substring = true) or hasText("", substring = true)
            onAllNodes(hasClickAction() and !named).assertCountEquals(0)
        }
}
