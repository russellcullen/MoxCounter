package dev.russellcullen.moxcounter.ui.board

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.russellcullen.moxcounter.robot.board.resetGameDialogRobot
import dev.russellcullen.moxcounter.ui.board.dialog.ResetGameDialog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [ResetGameDialog].
 */
@RunWith(AndroidJUnit4::class)
class ResetGameDialogTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun test_select_life_option() {
        var selectedLife = 0
        val lifeOptions = listOf(10, 20, 30, 100)
        composeTestRule.setContent {
            ResetGameDialog(
                onDismissRequest = { },
                onGameReset = { selectedLife = it },
                lifeOptions = lifeOptions,
            )
        }

        resetGameDialogRobot(composeTestRule) {
            assertIsDisplayed(true)
            val index = 1
            tapLife(index)
            assert(selectedLife == lifeOptions[index])
        }
    }
}
