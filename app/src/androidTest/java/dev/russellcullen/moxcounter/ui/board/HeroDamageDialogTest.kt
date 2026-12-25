package dev.russellcullen.moxcounter.ui.board

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.russellcullen.moxcounter.robot.board.heroDamageDialogRobot
import dev.russellcullen.moxcounter.ui.board.dialog.HeroDamageDialog
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [HeroDamageDialog].
 */
@RunWith(AndroidJUnit4::class)
class HeroDamageDialogTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val player0 = PlayerTile(id = 0, life = 40, color = Color.Red)
    private val player1 = PlayerTile(id = 1, life = 40, color = Color.Blue)
    private val players = listOf(player0, player1)

    @Test
    fun test_dialog_is_displayed() {
        composeTestRule.setContent {
            HeroDamageDialog(
                onDismissRequest = {},
                currentPlayer = player0,
                players = players,
                onDamageChange = { _, _ -> },
            )
        }

        heroDamageDialogRobot(composeTestRule) {
            assertIsDisplayed(true)
        }
    }

    @Test
    fun test_increment_first_row_adds_damage_from_player0() = assertIncrement(row = 0, expectedFromId = player0.id)

    @Test
    fun test_increment_second_row_adds_damage_from_player1() = assertIncrement(row = 1, expectedFromId = player1.id)

    private fun assertIncrement(
        row: Int,
        expectedFromId: Int,
    ) {
        val changes = mutableListOf<Pair<Int, Int>>()
        composeTestRule.setContent {
            HeroDamageDialog(
                onDismissRequest = {},
                currentPlayer = player0,
                players = players,
                onDamageChange = { fromId, delta -> changes += fromId to delta },
            )
        }

        heroDamageDialogRobot(composeTestRule) {
            tapButton(row)
        }

        assert(changes == listOf(expectedFromId to 1)) {
            "Expected one point of damage from player $expectedFromId, but was $changes"
        }
    }
}
