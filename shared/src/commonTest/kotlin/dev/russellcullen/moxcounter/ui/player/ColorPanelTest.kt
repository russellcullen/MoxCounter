package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import dev.russellcullen.moxcounter.game.Blue
import dev.russellcullen.moxcounter.game.Cyan
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.Green
import dev.russellcullen.moxcounter.game.Magenta
import dev.russellcullen.moxcounter.game.Orange
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.game.Purple
import dev.russellcullen.moxcounter.game.Red
import dev.russellcullen.moxcounter.game.Slate
import dev.russellcullen.moxcounter.game.Yellow
import dev.russellcullen.moxcounter.ui.board.GameBoard
import dev.russellcullen.moxcounter.ui.board.GameState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ColorPanelTest {
    private val colors = listOf(Orange, Blue, Green, Purple, Yellow, Magenta, Cyan, Red, Slate)
    private val names = listOf("orange", "blue", "green", "purple", "yellow", "pink", "cyan", "red", "slate")

    @Test
    fun `picking a color changes the tile and closes the picker`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            openColors(playerId = 0)
            onAllNodesWithContentDescription("orange").assertCountEquals(0)
            onNodeWithContentDescription("cyan").performClick()

            runOnIdle { assertEquals(listOf(Cyan, Blue), state.players.map { it.color }) }
            onAllNodesWithContentDescription("cyan").assertCountEquals(0)
            onAllNodesWithContentDescription("lose life").assertCountEquals(2)
        }

    @Test
    fun `picking another player's color trades with them`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            openColors(playerId = 0)
            onNodeWithContentDescription("blue").performClick()

            runOnIdle { assertEquals(listOf(Blue, Orange), state.players.map { it.color }) }
        }

    @Test
    fun `tapping between the colors keeps the color`() =
        runBoardTest(PlayerLayout.FOUR_ENDS) { state ->
            openColors(playerId = 0)
            onNodeWithContentDescription("keep color").performClick()

            runOnIdle { assertEquals(colors.take(4), state.players.map { it.color }) }
            onAllNodesWithContentDescription("keep color").assertCountEquals(0)
        }

    @Test
    fun `other players can keep playing while one picks a color`() =
        runBoardTest(PlayerLayout.FOUR_ENDS) { state ->
            openColors(playerId = 0)
            onAllNodesWithContentDescription("lose life").assertCountEquals(3).onFirst().performClick()
            onAllNodesWithContentDescription("commander damage").onFirst().performClick()

            runOnIdle { assertEquals(listOf(40, 39, 40, 40), state.players.map { it.totalLife }) }
            onAllNodesWithContentDescription("keep color").assertCountEquals(1)
        }

    @Test
    fun `the palette only shows while the menu is open`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            onAllNodesWithContentDescription("change color").assertCountEquals(2)

            runOnIdle { state.hideInfoRow() }
            onAllNodesWithContentDescription("change color").assertCountEquals(0)

            runOnIdle { state.showInfoRow() }
            onAllNodesWithContentDescription("change color").assertCountEquals(2)
        }

    @Test
    fun `closing the menu closes the picker`() =
        runBoardTest(PlayerLayout.TWO) { state ->
            openColors(playerId = 0)
            runOnIdle { state.hideInfoRow() }

            onAllNodesWithContentDescription("keep color").assertCountEquals(0)
            onAllNodesWithContentDescription("lose life").assertCountEquals(2)
        }

    @Test
    fun `every color is large enough to tap in every seat, even with large text`() {
        PlayerLayout.entries.forEach { layout ->
            repeat(layout.numPlayers) { playerId ->
                runBoardTest(layout, width = 360, height = 592, startingLife = 140, fontScale = 2f) {
                    openColors(playerId)
                    (names - names[playerId]).forEach { name ->
                        val bounds = onNodeWithContentDescription(name).getBoundsInRoot()
                        val size = minOf(bounds.width, bounds.height)
                        assertTrue(size >= 40.dp, "$layout, player $playerId: $name is only $size")
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.openColors(playerId: Int) {
        onAllNodesWithContentDescription("change color")[playerId].performClick()
    }

    /** Runs a test on a board with the menu open and the players colored in the order of [colors]. */
    private fun runBoardTest(
        layout: PlayerLayout,
        width: Int = 390,
        height: Int = 780,
        startingLife: Int = 40,
        fontScale: Float = 1f,
        block: suspend ComposeUiTest.(GameState) -> Unit,
    ) = runComposeUiTest {
        val game = Game.new(layout, startingLife)
        val players = game.players.mapIndexed { i, player -> player.copy(color = colors[i]) }
        val state = GameState(game.copy(players = players), infoRowExpanded = true)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                GameBoard(modifier = Modifier.size(width.dp, height.dp), state = state)
            }
        }
        block(state)
    }
}
