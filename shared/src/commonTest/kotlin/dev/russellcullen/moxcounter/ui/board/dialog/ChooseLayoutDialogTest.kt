package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.ui.board.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ChooseLayoutDialogTest {
    @Test
    fun `every player count is shown`() =
        runComposeUiTest {
            setContent { ChooseLayoutDialog(onDismissRequest = {}, onLayoutSelect = {}) }

            PlayerLayout.playerCounts.forEach { onNodeWithText("$it").assertIsDisplayed() }
        }

    @Test
    fun `player counts with one layout are selected right away`() {
        listOf(2 to PlayerLayout.TWO, 3 to PlayerLayout.THREE, 5 to PlayerLayout.FIVE).forEach { (count, layout) ->
            assertSelection(expected = layout, count = count, option = null)
        }
    }

    @Test
    fun `player counts with two layouts ask which one to use`() {
        assertSelection(expected = PlayerLayout.FOUR_SIDES, count = 4, option = 0)
        assertSelection(expected = PlayerLayout.FOUR_ENDS, count = 4, option = 1)
        assertSelection(expected = PlayerLayout.SIX_SIDES, count = 6, option = 0)
        assertSelection(expected = PlayerLayout.SIX_ENDS, count = 6, option = 1)
    }

    /** Taps a player [count], then a layout [option] if there should be a choice, and checks the result. */
    private fun assertSelection(
        expected: PlayerLayout,
        count: Int,
        option: Int?,
    ) = runComposeUiTest {
        val selected = mutableListOf<PlayerLayout>()
        var dismissCount = 0
        setContent {
            ChooseLayoutDialog(
                onDismissRequest = { dismissCount++ },
                onLayoutSelect = { selected += it },
            )
        }

        onNodeWithText("$count").performClick()
        if (option != null) {
            runOnIdle { assertEquals(emptyList(), selected) }
            onNodeWithText("Layout").assertIsDisplayed()
            onAllNodes(hasClickAction() and hasContentDescription("", substring = true))[option].performClick()
        }

        runOnIdle {
            assertEquals(listOf(expected), selected)
            assertEquals(1, dismissCount)
        }
    }
}
