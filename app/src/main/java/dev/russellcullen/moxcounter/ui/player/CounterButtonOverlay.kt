package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CounterButtonOverlay(
    showNegative: Boolean = true,
    changeOnClick: Int = 1,
    changeOnHold: Int = 5,
    onValueChange: (diff: Int) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (showNegative) {
            Box(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.5f)
                        .align(Alignment.CenterStart)
                        .pulseOnHold { onValueChange(-changeOnHold) }
                        .clickable { onValueChange(-changeOnClick) },
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.5f)
                    .align(Alignment.CenterEnd)
                    .pulseOnHold { onValueChange(changeOnHold) }
                    .clickable { onValueChange(changeOnClick) },
        )
    }
}

private fun Modifier.pulseOnHold(
    holdDelay: Long = 1000,
    pulseDelay: Long = 300,
    onPulse: () -> Unit,
) = this.composed {
    val currentOnPulse by rememberUpdatedState(onPulse)
    pointerInput(Unit) {
        coroutineScope {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var pulsed = false

                val job =
                    launch {
                        delay(holdDelay)
                        while (down.pressed) {
                            pulsed = true
                            currentOnPulse()
                            delay(pulseDelay)
                        }
                    }

                val up = waitForUpOrCancellation(PointerEventPass.Initial)
                if (pulsed) {
                    up?.consume()
                }
                job.cancel()
            }
        }
    }
}
