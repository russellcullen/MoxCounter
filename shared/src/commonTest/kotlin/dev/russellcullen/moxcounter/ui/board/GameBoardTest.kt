package dev.russellcullen.moxcounter.ui.board

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GameBoardTest {
    @Test
    fun `resetting the game does not show a life change`() =
        runComposeUiTest {
            val state = GameState(defaultLayout = PlayerLayout.FOUR_ENDS, defaultLife = 40, infoRowExpanded = false)
            setContent { GameBoard(state = state) }

            runOnIdle { state.updatePlayer(state.players.first().copy(life = 20)) }
            onAllNodesWithText("-20").assertCountEquals(1)
            // Let the recent change settle, so 20 becomes the baseline.
            mainClock.advanceTimeBy(3000)
            onAllNodesWithText("-20").assertCountEquals(0)

            runOnIdle { state.reset(life = 40) }

            onAllNodesWithText("+20").assertCountEquals(0)
            onAllNodesWithText("40").assertCountEquals(4)
        }
}
