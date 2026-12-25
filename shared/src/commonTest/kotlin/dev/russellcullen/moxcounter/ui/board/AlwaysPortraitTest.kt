package dev.russellcullen.moxcounter.ui.board

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AlwaysPortraitTest {
    @Test
    fun `portrait content is not turned`() = assertTopLeftAt(Offset(0f, 0f), DpSize(300.dp, 600.dp), rotation = -90f)

    @Test
    fun `landscape content is turned counterclockwise`() = assertTopLeftAt(Offset(0f, 300f), DpSize(600.dp, 300.dp), rotation = -90f)

    @Test
    fun `landscape content is turned clockwise`() = assertTopLeftAt(Offset(600f, 0f), DpSize(600.dp, 300.dp), rotation = 90f)

    @Test
    fun `side players face the long edges in landscape`() =
        runComposeUiTest {
            val state = GameState(Game.new(PlayerLayout.FOUR_SIDES, startingLife = 40), infoRowExpanded = false)
            setContent { GameBoard(modifier = Modifier.requiredSize(900.dp, 600.dp), state = state) }

            // Side players face the long edges, so their two buttons are next to each other along it.
            val loseLife = onAllNodesWithContentDescription("lose life")
            val gainLife = onAllNodesWithContentDescription("gain life")
            repeat(4) { idx ->
                assertEquals(loseLife[idx].getBoundsInRoot().top, gainLife[idx].getBoundsInRoot().top, "Tile $idx")
            }
        }

    /** Checks that the content is always 300 by 600, and where in the window its top-left corner ends up. */
    private fun assertTopLeftAt(
        expected: Offset,
        window: DpSize,
        rotation: Float,
    ) = runComposeUiTest {
        var outer: LayoutCoordinates? = null
        var content: LayoutCoordinates? = null
        setContent {
            Box(Modifier.requiredSize(window).onGloballyPositioned { outer = it }) {
                Box(Modifier.alwaysPortrait(rotation).fillMaxSize().onGloballyPositioned { content = it })
            }
        }

        runOnIdle {
            val placed = checkNotNull(content)
            val topLeft = checkNotNull(outer).localPositionOf(placed, Offset.Zero)
            assertEquals(IntSize(300, 600), placed.size)
            assertTrue((topLeft - expected).getDistance() < 1f, "Expected $expected, but was $topLeft")
        }
    }
}
