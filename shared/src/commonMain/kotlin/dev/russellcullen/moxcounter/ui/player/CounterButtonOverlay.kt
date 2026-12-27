package dev.russellcullen.moxcounter.ui.player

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.gain_life_label
import dev.russellcullen.moxcounter.shared.generated.resources.lose_life_label
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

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
                        .changeOnTapOrHold(changeOnClick, changeOnHold) { onValueChange(-it) }
                        .labeled(stringResource(Res.string.lose_life_label)),
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.5f)
                    .align(Alignment.CenterEnd)
                    .changeOnTapOrHold(changeOnClick, changeOnHold) { onValueChange(it) }
                    .labeled(stringResource(Res.string.gain_life_label)),
        )
    }
}

/** Names the area for screen readers, since it has no content of its own. */
private fun Modifier.labeled(label: String) = semantics { contentDescription = label }

/** Makes the area a button that reports [onTap] for each tap, and [onHold] repeatedly while held. */
internal fun Modifier.changeOnTapOrHold(
    onTap: Int = 1,
    onHold: Int = 5,
    onChange: (amount: Int) -> Unit,
) = // pulseOnHold must precede clickable: it runs on PointerEventPass.Initial
    // and consumes the up event after a hold, suppressing clickable.
    pulseOnHold { onChange(onHold) }
        .clickable(role = Role.Button) { onChange(onTap) }

private fun Modifier.pulseOnHold(
    holdDelay: Long = 1000,
    pulseDelay: Long = 300,
    onPulse: () -> Unit,
) = this then PulseOnHoldElement(holdDelay, pulseDelay, onPulse)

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
