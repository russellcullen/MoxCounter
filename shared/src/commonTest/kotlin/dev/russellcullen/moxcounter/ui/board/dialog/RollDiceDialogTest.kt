package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RollDiceDialogTest {
    @Test
    fun `every die can be chosen`() =
        runDialogTest {
            listOf(2, 4, 6, 8, 10, 12, 20).forEach { onNodeWithText("$it").assertIsDisplayed() }
        }

    @Test
    fun `rolling needs a die`() =
        runDialogTest {
            onNodeWithText("Roll").assertIsNotEnabled()

            onNodeWithText("20").performClick()

            onNodeWithText("Roll").assertIsEnabled()
        }

    @Test
    fun `rolling shows the result in a second dialog`() =
        runDialogTest {
            onAllNodes(isDialog()).assertCountEquals(1)

            onNodeWithText("6").performClick()
            onNodeWithText("Roll").performClick()

            onAllNodes(isDialog()).assertCountEquals(2)
        }

    private fun runDialogTest(test: suspend ComposeUiTest.() -> Unit) =
        runComposeUiTest {
            setContent { RollDiceDialog(onDismissRequest = {}) }
            test()
        }
}
