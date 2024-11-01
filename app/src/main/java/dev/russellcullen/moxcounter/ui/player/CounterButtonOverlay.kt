package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val FILL_RATIO = 0.40f
private val ICON_SIZE = GRID_UNIT * 3

@Composable
fun CounterButtonOverlay(
    showNegative: Boolean = true,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
    onPositivePulse: () -> Unit = {},
    onNegativePulse: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val tint = LocalContentColor.current.copy(alpha = 0.8f)
        val sizeModifier = Modifier
            .fillMaxHeight(1f)
            .fillMaxWidth(FILL_RATIO)

        if (showNegative) {
            Box(
                modifier = sizeModifier
                    .align(Alignment.TopStart)
                    .pulseOnHold { onNegativePulse() }
                    .clickable { onNegativeClicked() },
            ) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(ITEM_SPACING * 2)
                        .size(ICON_SIZE),
                    painter = painterResource(R.drawable.subtract),
                    contentDescription = stringResource(R.string.counter_negative_label),
                    tint = tint,
                )
            }
        }
        Box(
            modifier = sizeModifier
                .align(Alignment.BottomEnd)
                .pulseOnHold { onPositivePulse() }
                .clickable { onPositiveClicked() },
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(ITEM_SPACING * 2)
                    .size(ICON_SIZE),
                painter = painterResource(id = R.drawable.add),
                contentDescription = stringResource(R.string.counter_positive_label),
                tint = tint,
            )
        }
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

                val job = launch {
                    delay(holdDelay)
                    while (down.pressed) {
                        pulsed = true
                        currentOnPulse()
                        delay(pulseDelay)
                    }
                }

                val up = waitForUpOrCancellation(PointerEventPass.Initial)
                if (pulsed) { up?.consume() }
                job.cancel()
            }
        }
    }
}
