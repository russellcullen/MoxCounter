package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ResetGameDialogTest {
    @Test
    fun `selecting a life total resets the game and closes the dialog`() =
        runComposeUiTest {
            val selected = mutableListOf<Int>()
            var dismissCount = 0
            setContent {
                ResetGameDialog(
                    onDismissRequest = { dismissCount++ },
                    onGameReset = { selected += it },
                    lifeOptions = listOf(10, 20, 30, 100),
                )
            }

            onNodeWithText("20").performClick()

            runOnIdle {
                assertEquals(listOf(20), selected)
                assertEquals(1, dismissCount)
            }
        }
}
