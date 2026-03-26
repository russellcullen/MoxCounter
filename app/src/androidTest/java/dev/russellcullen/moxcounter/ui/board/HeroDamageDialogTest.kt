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
                onPlayerUpdate = {},
            )
        }

        heroDamageDialogRobot(composeTestRule) {
            assertIsDisplayed(true)
        }
    }

    @Test
    fun test_increment_fires_onPlayerUpdate() {
        var updatedPlayer: PlayerTile? = null
        composeTestRule.setContent {
            HeroDamageDialog(
                onDismissRequest = {},
                currentPlayer = player0,
                players = players,
                onPlayerUpdate = { updatedPlayer = it },
            )
        }

        heroDamageDialogRobot(composeTestRule) {
            tapButton(0)
        }

        assert(updatedPlayer != null) { "Expected onPlayerUpdate to be called" }
    }

    @Test
    fun test_increment_increases_damage_from_player0_by_one() {
        var updatedPlayer: PlayerTile? = null
        composeTestRule.setContent {
            HeroDamageDialog(
                onDismissRequest = {},
                currentPlayer = player0,
                players = players,
                onPlayerUpdate = { updatedPlayer = it },
            )
        }

        heroDamageDialogRobot(composeTestRule) {
            tapButton(0)
        }

        assert(updatedPlayer?.heroDamageMap?.get(player0.id) == 1) {
            "Expected hero damage from player0 to be 1, but was ${updatedPlayer?.heroDamageMap}"
        }
    }

    @Test
    fun test_increment_second_row_increases_damage_from_player1() {
        var updatedPlayer: PlayerTile? = null
        composeTestRule.setContent {
            HeroDamageDialog(
                onDismissRequest = {},
                currentPlayer = player0,
                players = players,
                onPlayerUpdate = { updatedPlayer = it },
            )
        }

        heroDamageDialogRobot(composeTestRule) {
            tapButton(1)
        }

        assert(updatedPlayer?.heroDamageMap?.get(player1.id) == 1) {
            "Expected hero damage from player1 to be 1, but was ${updatedPlayer?.heroDamageMap}"
        }
    }
}
