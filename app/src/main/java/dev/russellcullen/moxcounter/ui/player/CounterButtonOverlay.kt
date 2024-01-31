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
import androidx.compose.ui.draw.rotate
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
    rotation: Rotation = Rotation.BOTTOM,
    showNegative: Boolean = true,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
    onPositivePulse: () -> Unit = {},
    onNegativePulse: () -> Unit = {},
) {
    val positiveString: @Composable (Boolean) -> String = { isPositive ->
        if (isPositive) stringResource(R.string.counter_positive_label) else stringResource(R.string.counter_negative_label)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        val tint = LocalContentColor.current.copy(alpha = 0.8f)
        val sizeModifier = Modifier
            .fillMaxHeight(if (rotation.isVertical) 1f else FILL_RATIO)
            .fillMaxWidth(if (rotation.isVertical) FILL_RATIO else 1f)

        if (rotation.isFlipped || showNegative) {
            Box(
                modifier = sizeModifier
                    .align(Alignment.TopStart)
                    .pulseOnHold { if (rotation.isFlipped) onPositivePulse() else onNegativePulse() }
                    .clickable { if (rotation.isFlipped) onPositiveClicked() else onNegativeClicked() },
            ) {
                Icon(
                    modifier = Modifier
                        .align(if (rotation.isVertical) Alignment.CenterStart else Alignment.TopCenter)
                        .rotate(rotation.rotation)
                        .padding(ITEM_SPACING * 2)
                        .size(ICON_SIZE),
                    painter = painterResource(id = if (rotation.isFlipped) R.drawable.add else R.drawable.subtract),
                    contentDescription = positiveString(rotation.isFlipped),
                    tint = tint,
                )
            }
        }
        if (!rotation.isFlipped || showNegative) {
            Box(
                modifier = sizeModifier
                    .align(Alignment.BottomEnd)
                    .pulseOnHold { if (rotation.isFlipped) onNegativePulse() else onPositivePulse() }
                    .clickable { if (rotation.isFlipped) onNegativeClicked() else onPositiveClicked() },
            ) {
                Icon(
                    modifier = Modifier
                        .align(if (rotation.isVertical) Alignment.CenterEnd else Alignment.BottomCenter)
                        .rotate(rotation.rotation)
                        .padding(ITEM_SPACING * 2)
                        .size(ICON_SIZE),
                    painter = painterResource(id = if (rotation.isFlipped) R.drawable.subtract else R.drawable.add),
                    contentDescription = positiveString(!rotation.isFlipped),
                    tint = tint,
                )
            }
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
