package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class HeroDamageDialogTest {
    @Test
    fun `each row adds damage from its own player`() =
        runComposeUiTest {
            val players = listOf(Color.Red, Color.Blue).mapIndexed { id, color -> PlayerTile(id = id, life = 40, color = color) }
            val changes = mutableListOf<Pair<Int, Int>>()
            setContent {
                HeroDamageDialog(
                    onDismissRequest = {},
                    currentPlayer = players[0],
                    players = players,
                    onDamageChange = { fromId, delta -> changes += fromId to delta },
                )
            }

            val addButtons = onAllNodesWithContentDescription("add damage").assertCountEquals(2)
            addButtons[0].performClick()
            addButtons[1].performClick()

            runOnIdle { assertEquals(listOf(0 to 1, 1 to 1), changes) }
        }
}
