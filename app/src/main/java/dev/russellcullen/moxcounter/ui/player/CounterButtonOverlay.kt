package dev.russellcullen.moxcounter.ui.player

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Job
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
                        // pulseOnHold must precede clickable: it runs on PointerEventPass.Initial
                        // and consumes the up event after a hold, suppressing clickable.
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
) = this then PulseOnHoldElement(holdDelay, pulseDelay, onPulse)

@SuppressLint("ModifierNodeInspectableProperties")
private data class PulseOnHoldElement(
    val holdDelay: Long,
    val pulseDelay: Long,
    val onPulse: () -> Unit,
) : ModifierNodeElement<PulseOnHoldNode>() {
    override fun create() = PulseOnHoldNode(holdDelay, pulseDelay, onPulse)

    override fun update(node: PulseOnHoldNode) {
        node.holdDelay = holdDelay
        node.pulseDelay = pulseDelay
        node.onPulse = onPulse
    }
}

private class PulseOnHoldNode(
    var holdDelay: Long,
    var pulseDelay: Long,
    var onPulse: () -> Unit,
) : Modifier.Node(),
    PointerInputModifierNode {
    private var hasPulsed = false
    private var pulseJob: Job? = null

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (pass != PointerEventPass.Initial) return

        val changes = pointerEvent.changes

        if (changes.any { it.changedToDown() }) {
            startGesture()
            return
        }

        val allPointersLifted = changes.all { !it.pressed }
        if (allPointersLifted) endGesture(changes)
    }

    override fun onCancelPointerInput() = cancelGesture()

    private fun startGesture() {
        if (pulseJob != null) return // already tracking a gesture

        hasPulsed = false
        pulseJob =
            coroutineScope.launch {
                delay(holdDelay)
                while (true) { // cancelled with endGesture
                    hasPulsed = true
                    onPulse()
                    delay(pulseDelay)
                }
            }
    }

    private fun endGesture(changes: List<PointerInputChange>) {
        pulseJob?.cancel()
        pulseJob = null
        if (hasPulsed) changes.forEach { it.consume() }
        hasPulsed = false
    }

    private fun cancelGesture() {
        pulseJob?.cancel()
        pulseJob = null
        hasPulsed = false
    }
}
