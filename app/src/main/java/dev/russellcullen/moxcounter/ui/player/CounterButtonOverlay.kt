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
                        // pulseOnHold must precede clickable in the chain. pulseOnHold
                        // uses PointerEventPass.Initial so it receives the up event
                        // before clickable sees the Main pass. When a hold pulse has
                        // already fired, the up is consumed here and clickable is
                        // suppressed. Reversing the order would break that contract.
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
                    // Same ordering requirement — see comment above.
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

/**
 * [ModifierNodeElement] carrying the configuration for [PulseOnHoldNode].
 */
@SuppressLint("ModifierNodeInspectableProperties")
private data class PulseOnHoldElement(
    val holdDelay: Long,
    val pulseDelay: Long,
    val onPulse: () -> Unit,
) : ModifierNodeElement<PulseOnHoldNode>() {

    override fun create(): PulseOnHoldNode =
        PulseOnHoldNode(
            initialHoldDelay = holdDelay,
            initialPulseDelay = pulseDelay,
            initialOnPulse = onPulse,
        )

    override fun update(node: PulseOnHoldNode) {
        node.onPulse = onPulse
        node.holdDelay = holdDelay
        node.pulseDelay = pulseDelay
    }

}

/**
 * Modifier.Node that fires [onPulse] repeatedly while a pointer is held.
 *
 * Implements [androidx.compose.ui.input.pointer.PointerInputModifierNode] directly to
 * avoid the [androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode]
 * reset-on-state-change lifecycle that was killing the pulse coroutine after the first
 * pulse in the delegating-node approach. See the analysis comment above for full details.
 */
private class PulseOnHoldNode(
    initialHoldDelay: Long,
    initialPulseDelay: Long,
    initialOnPulse: () -> Unit,
) : Modifier.Node(), PointerInputModifierNode {

    var holdDelay: Long = initialHoldDelay
    var pulseDelay: Long = initialPulseDelay
    var onPulse: () -> Unit = initialOnPulse

    // Whether at least one pulse has fired in the current gesture. Reset on each new down.
    private var pulsed = false

    // The running pulse coroutine. Non-null while a finger is held and the hold timer
    // or pulse loop is active. Cancelled on finger lift or gesture cancel.
    private var pulseJob: Job? = null

    // ---------------------------------------------------------------------------
    // PointerInputModifierNode implementation
    // ---------------------------------------------------------------------------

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

        if (changes.all { !it.pressed }) {
            endGesture(changes)
        }
    }

    override fun onCancelPointerInput() {
        cancelGesture()
    }

    private fun startGesture() {
        if (pulseJob != null) return

        pulsed = false

        pulseJob = coroutineScope.launch {
            delay(holdDelay)
            while (true) {
                pulsed = true
                onPulse()
                delay(pulseDelay)
            }
        }
    }

    private fun endGesture(changes: List<PointerInputChange>) {
        pulseJob?.cancel()
        pulseJob = null

        if (pulsed) {
            changes.forEach { it.consume() }
        }

        pulsed = false
    }

    private fun cancelGesture() {
        pulseJob?.cancel()
        pulseJob = null
        pulsed = false
    }
}
