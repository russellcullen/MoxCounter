package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PlayerViewTest {
    // The seats of a six-player board on a small phone, with the menu open.
    private val smallestSide = 176 to 176
    private val smallestEnd = 352 to 88

    @Test
    fun `damage from every commander fits the smallest tiles, even with large text`() {
        listOf(smallestSide, smallestEnd).forEach { (width, height) ->
            runComposeUiTest {
                val damage = 11..15
                val game =
                    damage.foldIndexed(Game.new(PlayerLayout.SIX_SIDES, startingLife = 105)) { i, game, amount ->
                        game.changeCommanderDamage(playerId = 0, fromId = i + 1, delta = amount)
                    }
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
                        PlayerView(
                            modifier = Modifier.size(width.dp, height.dp),
                            player = game.players.first(),
                            playersById = game.players.associateBy { it.id },
                            onLifeChange = {},
                        )
                    }
                }

                val life = onNodeWithText("40", useUnmergedTree = true).getBoundsInRoot()
                assertTrue(life.fits(width, height), "life at $life")
                damage.forEach {
                    val badge = onNodeWithText("$it", useUnmergedTree = true).getBoundsInRoot()
                    assertTrue(badge.fits(width, height), "$it at $badge")
                    assertFalse(badge.overlaps(life), "$it at $badge covers the life total at $life")
                }
                onNodeWithContentDescription("commander damage", useUnmergedTree = true).assertExists()
            }
        }
    }

    private fun DpRect.fits(
        width: Int,
        height: Int,
    ) = left >= 0.dp && top >= 0.dp && right <= width.dp && bottom <= height.dp

    private fun DpRect.overlaps(other: DpRect) = left < other.right && other.left < right && top < other.bottom && other.top < bottom
}
