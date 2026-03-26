package dev.russellcullen.moxcounter.ui.player

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [CounterButtonOverlay].
 */
@RunWith(AndroidJUnit4::class)
class CounterButtonOverlayTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun hold_pulsesRepeatedly_acrossRecompositions() {
        var value by mutableIntStateOf(0)

        composeTestRule.setContent {
            CounterButtonOverlay(
                showNegative = false,
                changeOnClick = 0,
                changeOnHold = 1,
                onValueChange = { change -> value += change },
            )
        }

        composeTestRule.onRoot().performTouchInput {
            down(center)
            advanceEventTime(1_900)
            up()
        }

        assert(value >= 3) {
            "Expected value to increment at least 3 times during hold, but got $value. " +
                "This usually means onPulse is stale and firing the same captured state repeatedly."
        }
    }

    @Test
    fun hold_freshLambda_accumulatesValue_doesNotReset() {
        var life by mutableIntStateOf(40)

        composeTestRule.setContent {
            val staleLife = life
            CounterButtonOverlay(
                showNegative = false,
                changeOnClick = 0,
                changeOnHold = 5,
                onValueChange = { change ->
                    life = staleLife + change
                },
            )
        }

        composeTestRule.onRoot().performTouchInput {
            down(center)
            advanceEventTime(2_000) // holdDelay (1000ms) + 3 pulse intervals (300ms each)
            up()
        }

        assert(life >= 55) {
            "Expected life >= 55 after 3 pulses from 40, but got $life. "
        }
    }

    @Test
    fun shortTap_firesClickOnce_noPulse() {
        var clickCount = 0
        var pulseCount = 0

        composeTestRule.setContent {
            CounterButtonOverlay(
                showNegative = false,
                changeOnClick = 1,
                changeOnHold = 5,
                onValueChange = { change ->
                    if (change == 1) clickCount++ else pulseCount++
                },
            )
        }

        composeTestRule.onRoot().performTouchInput {
            down(center)
            advanceEventTime(100) // well under holdDelay of 1000ms
            up()
        }

        assert(clickCount == 1) { "Expected 1 click, got $clickCount" }
        assert(pulseCount == 0) { "Expected 0 pulses on short tap, got $pulseCount" }
    }

    @Test
    fun holdThenRelease_doesNotFireClick() {
        var clickCount = 0
        var pulseCount = 0

        composeTestRule.setContent {
            CounterButtonOverlay(
                showNegative = false,
                changeOnClick = 1,
                changeOnHold = 5,
                onValueChange = { change ->
                    if (change == 1) clickCount++ else pulseCount++
                },
            )
        }

        composeTestRule.onRoot().performTouchInput {
            down(center)
            advanceEventTime(2_500) // past holdDelay, at least a few pulse fires
            up()
        }

        assert(pulseCount >= 3) { "Expected at least 3 pulse, got $pulseCount" }
        assert(clickCount == 0) {
            "Expected click to be suppressed after hold, but clickable fired $clickCount time(s)"
        }
    }

    @Test
    fun shortTap_negativeHalf_decrementsValue() {
        var value by mutableIntStateOf(10)

        composeTestRule.setContent {
            CounterButtonOverlay(
                showNegative = true,
                changeOnClick = 1,
                changeOnHold = 5,
                onValueChange = { change -> value += change },
            )
        }

        // Tap the left (negative) half
        composeTestRule.onRoot().performTouchInput {
            val leftCenter = centerLeft
            down(leftCenter)
            advanceEventTime(100)
            up()
        }

        assert(value == 9) { "Expected value to decrement to 9, got $value" }
    }
}
