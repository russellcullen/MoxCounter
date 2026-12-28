package dev.russellcullen.moxcounter.ui.board

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GameBoardTest {
    @Test
    fun `resetting the game does not show a life change`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_ENDS, startingLife = 40), infoRowExpanded = false)
            setContent { GameBoard(state = state) }

            runOnIdle { state.changeLife(playerId = 0, delta = -20) }
            onAllNodesWithText("−20").assertCountEquals(1)
            // Let the recent change settle, so 20 becomes the baseline.
            mainClock.advanceTimeBy(3000)
            onAllNodesWithText("−20").assertCountEquals(0)

            runOnIdle { state.startNewGame(startingLife = 40) }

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

    @Test
    fun `players keep their seats in right-to-left languages`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_SIDES, startingLife = 40), infoRowExpanded = false)
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    GameBoard(modifier = Modifier.size(390.dp, 740.dp), state = state)
                }
            }

            // Tells the players apart by life, as nodes are found in the order they appear on screen.
            runOnIdle {
                state.changeLife(playerId = 0, delta = -10)
                state.changeLife(playerId = 1, delta = -20)
            }

            val first = onNodeWithText("30").getBoundsInRoot()
            val second = onNodeWithText("20").getBoundsInRoot()
            assertTrue(first.right <= second.left, "Player 0 is at $first, player 1 at $second")
        }

    @Test
    fun `dice float over the middle of the board`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.SIX_ENDS, startingLife = 40), infoRowExpanded = true)
            setContent { GameBoard(modifier = Modifier.fillMaxSize(), state = state) }
            val button = onNodeWithContentDescription("roll dice")
            val bar = button.getBoundsInRoot()

            button.performClick()

            val popup = onNode(isPopup()).getBoundsInRoot()
            val offsetY = (popup.top + popup.bottom - bar.top - bar.bottom).value / 2
            assertTrue(abs(offsetY) <= 1f, "Dice are $offsetY from the middle")
        }

    @Test
    fun `new game sheet changes the board and closes`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_ENDS, startingLife = 40), infoRowExpanded = true)
            setContent { GameBoard(modifier = Modifier.fillMaxSize(), state = state) }

            onNodeWithContentDescription("new game").performClick()
            onNodeWithText("3").performClick()
            onNodeWithText("Start new game").performScrollTo().performClick()

            waitUntil { state.dialog == null }
            assertEquals(PlayerLayout.THREE, state.tileLayout)
            onAllNodesWithText("40").assertCountEquals(3)
        }
}
