package dev.russellcullen.moxcounter.ui.board

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GameBoardTest {
    @Test
    fun `resetting the game does not show a life change`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_ENDS, startingLife = 40), infoRowExpanded = false)
            setContent { GameBoard(state = state) }

            runOnIdle { state.changeLife(playerId = 0, delta = -20) }
            onAllNodesWithText("-20").assertCountEquals(1)
            // Let the recent change settle, so 20 becomes the baseline.
            mainClock.advanceTimeBy(3000)
            onAllNodesWithText("-20").assertCountEquals(0)

            runOnIdle { state.reset(startingLife = 40) }

            onAllNodesWithText("+20").assertCountEquals(0)
            onAllNodesWithText("40").assertCountEquals(4)
        }

    @Test
    fun `menu button is centered when the board starts with the menu closed`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_SIDES, startingLife = 40), infoRowExpanded = false)
            setContent { GameBoard(modifier = Modifier.fillMaxSize(), state = state) }

            val board = onRoot().getBoundsInRoot()
            val button = onNodeWithContentDescription("show settings").getBoundsInRoot()
            val offsetX = (button.left + button.right - board.left - board.right).value / 2
            val offsetY = (button.top + button.bottom - board.top - board.bottom).value / 2
            assertTrue(abs(offsetX) <= 1f && abs(offsetY) <= 1f, "Button is $offsetX, $offsetY from the center")
        }
}
