package dev.russellcullen.moxcounter.ui.board

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.russellcullen.moxcounter.robot.board.infoRowRobot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [InfoRowTest].
 */
@RunWith(AndroidJUnit4::class)
class InfoRowTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun test_close() {
        var closeCount = 0
        composeTestRule.setContent {
            InfoRow(
                onRowClose = { closeCount++ },
                onGameReset = {},
                onLayoutChange = {},
                onDiceClick = {},
            )
        }

        infoRowRobot(composeTestRule) {
            assertIsDisplayed(true)
            tapCloseButton()
            assert(closeCount == 1)
        }
    }

    @Test
    fun test_reset() {
        var resetCount = 0
        composeTestRule.setContent {
            InfoRow(
                onRowClose = {},
                onGameReset = { resetCount++ },
                onLayoutChange = {},
                onDiceClick = {},
            )
        }

        infoRowRobot(composeTestRule) {
            assertIsDisplayed(true)
            tapRefreshButton()
            assert(resetCount == 1)
        }
    }

    @Test
    fun test_change_layout() {
        var layoutCount = 0
        composeTestRule.setContent {
            InfoRow(
                onRowClose = {},
                onGameReset = {},
                onLayoutChange = { layoutCount++ },
                onDiceClick = {},
            )
        }

        infoRowRobot(composeTestRule) {
            assertIsDisplayed(true)
            tapLayoutButton()
            assert(layoutCount == 1)
        }
    }

    @Test
    fun test_roll_dice() {
        var diceCount = 0
        composeTestRule.setContent {
            InfoRow(
                onRowClose = {},
                onGameReset = {},
                onLayoutChange = {},
                onDiceClick = { diceCount++ },
            )
        }

        infoRowRobot(composeTestRule) {
            assertIsDisplayed(true)
            tapDiceButton()
            assert(diceCount == 1)
        }
    }
}
