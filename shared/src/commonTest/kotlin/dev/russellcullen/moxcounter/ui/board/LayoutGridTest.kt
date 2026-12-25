package dev.russellcullen.moxcounter.ui.board

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LayoutGridTest {
    @Test
    fun `side tiles are centered when taller than wide`() = assertTilesCentered(DpSize(300.dp, 600.dp))

    @Test
    fun `side tiles are centered when wider than tall`() = assertTilesCentered(DpSize(600.dp, 300.dp))

    /** Checks that four side-facing tiles are centered in the four quarters of the board. */
    private fun assertTilesCentered(size: DpSize) =
        runComposeUiTest {
            var board: LayoutCoordinates? = null
            val tiles = mutableMapOf<Int, LayoutCoordinates>()
            setContent {
                LayoutGrid(
                    layout = PlayerLayout.FOUR_SIDES,
                    items = listOf(0, 1, 2, 3),
                    modifier = Modifier.requiredSize(size).onGloballyPositioned { board = it },
                ) { idx ->
                    Box(Modifier.fillMaxSize().onGloballyPositioned { tiles[idx] = it })
                }
            }

            runOnIdle {
                val grid = checkNotNull(board)
                // The grid pads its content, which moves tile centers slightly towards the middle.
                val tolerance = with(density) { 4.dp.toPx() }
                repeat(4) { idx ->
                    val tile = tiles.getValue(idx)
                    val center =
                        grid.localPositionOf(tile, Offset(tile.size.width / 2f, tile.size.height / 2f))
                    val expected =
                        Offset(
                            x = grid.size.width * (if (idx % 2 == 0) 0.25f else 0.75f),
                            y = grid.size.height * (if (idx < 2) 0.25f else 0.75f),
                        )
                    assertTrue(
                        abs(center.x - expected.x) <= tolerance && abs(center.y - expected.y) <= tolerance,
                        "Expected tile $idx centered at $expected, but was $center",
                    )
                }
            }
        }
}
