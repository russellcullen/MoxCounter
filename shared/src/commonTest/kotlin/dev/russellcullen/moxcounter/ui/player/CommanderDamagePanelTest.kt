package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.ui.board.GameBoard
import dev.russellcullen.moxcounter.ui.board.GameState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CommanderDamagePanelTest {
    @Test
    fun `each block adds damage from its own player, with your own last`() =
        runBoardTest(PlayerLayout.THREE) { state ->
            openDamage(playerId = 0)

            val blocks = onAllNodesWithContentDescription("add damage").assertCountEquals(3)
            blocks[0].performClick()
            repeat(2) { blocks[1].performClick() }
            repeat(3) { blocks[2].performClick() }

            runOnIdle { assertEquals(mapOf(1 to 1, 2 to 2, 0 to 3), state.players[0].commanderDamage) }
        }

    @Test
    fun `holding a block adds five at a time`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            openDamage(playerId = 0)

            val block = onAllNodesWithContentDescription("add damage").onFirst()
            block.performTouchInput { down(center) }
            // The first step comes after 1000 ms and the next one 300 ms later.
            mainClock.advanceTimeBy(1_450)
            block.performTouchInput { up() }

            runOnIdle { assertEquals(mapOf(1 to 10), state.players[0].commanderDamage) }
        }

    @Test
    fun `the minus button switches the blocks to removing and back`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            runOnIdle { state.changeCommanderDamage(playerId = 0, fromId = 1, delta = 5) }
            openDamage(playerId = 0)

            onNodeWithContentDescription("remove instead of add").performClick()
            onAllNodesWithContentDescription("add damage").assertCountEquals(0)
            repeat(2) { onAllNodesWithContentDescription("remove damage").onFirst().performClick() }
            runOnIdle { assertEquals(37, state.players[0].totalLife) }

            onNodeWithContentDescription("remove instead of add").performClick()
            onAllNodesWithContentDescription("add damage").onFirst().performClick()
            runOnIdle { assertEquals(36, state.players[0].totalLife) }
        }

    @Test
    fun `other players can keep playing while one assigns damage`() =
        runBoardTest(PlayerLayout.FOUR_ENDS) { state ->
            openDamage(playerId = 0)

            onAllNodesWithContentDescription("lose life").assertCountEquals(3).onFirst().performClick()
            runOnIdle { assertEquals(listOf(40, 39, 40, 40), state.players.map { it.totalLife }) }

            openDamage(playerId = 0) // The first tile still showing its life is now player 1's.
            onAllNodesWithText("Done").assertCountEquals(2)
        }

    @Test
    fun `done brings the life total back`() =
        runBoardTest(PlayerLayout.TWO) {
            openDamage(playerId = 0)
            onNodeWithText("Done").performClick()

            onAllNodesWithContentDescription("lose life").assertCountEquals(2)
            onAllNodesWithContentDescription("add damage").assertCountEquals(0)
        }

    @Test
    fun `a new game closes the damage counters`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            openDamage(playerId = 0)
            runOnIdle { state.startNewGame(startingLife = 40) }

            onAllNodesWithText("Done").assertCountEquals(0)
        }

    @Test
    fun `a player at zero life can still correct damage`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            runOnIdle { state.changeCommanderDamage(playerId = 0, fromId = 1, delta = 40) }
            openDamage(playerId = 0)
            onNodeWithContentDescription("remove instead of add").performClick()
            onAllNodesWithContentDescription("remove damage").onFirst().performClick()

            runOnIdle { assertEquals(1, state.players[0].totalLife) }
        }

    @Test
    fun `every block is large enough to tap in every seat, even with large text`() {
        PlayerLayout.entries.forEach { layout ->
            repeat(layout.numPlayers) { playerId ->
                runBoardTest(layout, startingLife = 140, fontScale = 2f) {
                    openDamage(playerId)
                    val blocks = onAllNodesWithContentDescription("add damage").assertCountEquals(layout.numPlayers)
                    repeat(layout.numPlayers) { i ->
                        val bounds = blocks[i].getBoundsInRoot()
                        val size = minOf(bounds.width, bounds.height)
                        assertTrue(size >= 48.dp, "$layout, player $playerId: block $i is only $size")
                    }
                }
            }
        }
    }

    @Test
    fun `blocks keep a usable size on a narrow phone`() {
        PlayerLayout.entries.forEach { layout ->
            repeat(layout.numPlayers) { playerId ->
                runBoardTest(layout, width = 320, height = 640) {
                    openDamage(playerId)
                    onNodeWithContentDescription("remove instead of add").assertIsDisplayed()
                    onNodeWithText("Done").assertIsDisplayed()
                    val blocks = onAllNodesWithContentDescription("add damage")
                    repeat(layout.numPlayers) { i ->
                        val bounds = blocks[i].getBoundsInRoot()
                        val size = minOf(bounds.width, bounds.height)
                        assertTrue(size >= 32.dp, "$layout, player $playerId: block $i is only $size")
                    }
                }
            }
        }
    }

    @Test
    fun `the controls fit on a small screen with the menu open`() =
        runBoardTest(PlayerLayout.SIX_ENDS, width = 360, height = 592, infoRowExpanded = true) { state ->
            openDamage(playerId = 0)
            onNodeWithContentDescription("remove instead of add").assertIsDisplayed()
            onNodeWithText("Done").assertIsDisplayed()

            onAllNodesWithContentDescription("add damage").onLast().performClick()
            runOnIdle { assertEquals(mapOf(0 to 1), state.players[0].commanderDamage) }
            onNodeWithText("Done").performClick()
            onAllNodesWithText("Done").assertCountEquals(0)
        }

    /** Opens the damage counters of [playerId], if no tile before theirs is already open. */
    private fun ComposeUiTest.openDamage(playerId: Int) {
        onAllNodesWithContentDescription("commander damage")[playerId].performClick()
    }

    private fun runBoardTest(
        layout: PlayerLayout,
        width: Int = 390,
        height: Int = 780,
        infoRowExpanded: Boolean = false,
        startingLife: Int = 40,
        fontScale: Float = 1f,
        block: suspend ComposeUiTest.(GameState) -> Unit,
    ) = runComposeUiTest {
        val state = GameState(Game.new(layout, startingLife), infoRowExpanded)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                GameBoard(modifier = Modifier.size(width.dp, height.dp), state = state)
            }
        }
        block(state)
    }
}
