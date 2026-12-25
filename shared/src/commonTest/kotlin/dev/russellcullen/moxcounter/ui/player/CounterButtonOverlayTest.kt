package dev.russellcullen.moxcounter.ui.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CounterButtonOverlayTest {
    @Test
    fun `tapping changes life by one`() =
        runComposeUiTest {
            val changes = mutableListOf<Int>()
            setContent { CounterButtonOverlay(onValueChange = { changes += it }) }

            press("gain life", millis = 100)
            press("lose life", millis = 100)

            runOnIdle { assertEquals(listOf(1, -1), changes) }
        }

    @Test
    fun `holding repeats steps of five without a tap on release`() =
        runComposeUiTest {
            val changes = mutableListOf<Int>()
            setContent { CounterButtonOverlay(onValueChange = { changes += it }) }

            // The first step comes after 1000 ms and the next ones 300 ms apart.
            press("gain life", millis = 1_750)
            press("lose life", millis = 1_450)

            runOnIdle { assertEquals(listOf(5, 5, 5, -5, -5), changes) }
        }

    @Test
    fun `holding uses the latest callback`() =
        runComposeUiTest {
            var life by mutableIntStateOf(40)
            setContent {
                // Captured here, so a callback kept from an earlier composition would lose steps.
                val currentLife = life
                CounterButtonOverlay(onValueChange = { life = currentLife + it })
            }

            press("gain life", millis = 1_750)

            runOnIdle { assertEquals(55, life) }
        }

    private fun ComposeUiTest.press(
        label: String,
        millis: Long,
    ) {
        onNodeWithContentDescription(label).performTouchInput { down(center) }
        mainClock.advanceTimeBy(millis)
        onNodeWithContentDescription(label).performTouchInput { up() }
    }
}
