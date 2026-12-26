package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DicePopupTest {
    /** Always rolls the highest number, and counts the rolls. */
    private class HighestRoll : Random() {
        var rolls = 0

        override fun nextBits(bitCount: Int) = error("Not used")

        override fun nextInt(
            from: Int,
            until: Int,
        ): Int {
            rolls++
            return until - 1
        }
    }

    private val random = HighestRoll()

    @Test
    fun `tapping a die rolls it`() =
        runPopupTest {
            listOf(2, 4, 6, 8, 10, 12, 20).forEachIndexed { idx, sides ->
                onNodeWithContentDescription("roll d$sides").performClick().assertIsSelected()

                onNodeWithText("$sides").assertExists()
                assertEquals(idx + 1, random.rolls)
            }
        }

    @Test
    fun `tapping the result rolls the same die again`() =
        runPopupTest {
            onNodeWithContentDescription("roll d6").performClick()

            onNodeWithText("6").performClick()

            waitForIdle()
            onNodeWithText("6").assertExists()
            assertEquals(2, random.rolls)
        }

    @Test
    fun `result stays hidden until the die stops rolling`() =
        runPopupTest {
            onNodeWithContentDescription("roll d6").performClick()
            onNodeWithText("6").assertExists()
            mainClock.autoAdvance = false

            onNodeWithContentDescription("roll d6").performClick()

            repeat(10) {
                mainClock.advanceTimeByFrame()
                onNodeWithText("6").assertDoesNotExist()
            }
            mainClock.advanceTimeBy(1000)
            onNodeWithText("6").assertExists()
        }

    @Test
    fun `a d20 is ready to roll at first`() =
        runPopupTest {
            assertEquals(0, random.rolls)

            onNodeWithText("d20").performClick()

            onNodeWithText("20").assertExists()
        }

    @Test
    fun `every die flickers through its own numbers`() {
        listOf(2, 4, 6, 8, 10, 12, 20).forEach { sides ->
            val shown = List(200) { flickerNumbers(sides, result = sides) }

            assertEquals((1..sides).toSet(), shown.flatten().toSet())
            shown.forEach { numbers ->
                assertTrue((numbers + sides).zipWithNext().all { (a, b) -> a != b }, "d$sides repeats in $numbers")
            }
        }
    }

    @Test
    fun `popup is centered but stays inside the window`() {
        assertEquals(IntOffset(50, 150), position(center = IntOffset(100, 200)))
        assertEquals(IntOffset(0, 0), position(center = IntOffset(10, 10)))
        assertEquals(IntOffset(200, 500), position(center = IntOffset(290, 590)))
    }

    private fun position(center: IntOffset) =
        CenteredAt(center).calculatePosition(
            anchorBounds = IntRect.Zero,
            windowSize = IntSize(300, 600),
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = IntSize(100, 100),
        )

    private fun runPopupTest(test: suspend ComposeUiTest.() -> Unit) =
        runComposeUiTest {
            setContent { DicePopup(center = IntOffset(300, 300), onDismissRequest = {}, random = random) }
            test()
        }
}
