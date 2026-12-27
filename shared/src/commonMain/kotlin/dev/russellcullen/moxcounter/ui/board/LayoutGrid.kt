package dev.russellcullen.moxcounter.ui.board

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.toOffset
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.game.SeatRow
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

@Composable
internal fun <T> LayoutGrid(
    layout: PlayerLayout,
    items: List<T>,
    modifier: Modifier = Modifier,
    infoRow: @Composable () -> Unit = {},
    infoButton: @Composable () -> Unit = {},
    infoRowExpanded: Boolean = false,
    /** Called with the center of the info row, in the window, when it moves. */
    onInfoCenterChange: (IntOffset) -> Unit = {},
    itemContent: @Composable (T) -> Unit,
) {
    Box(modifier) {
        var infoCenter by remember { mutableStateOf<Offset?>(null) }
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(GRID_UNIT / 2),
        ) {
            val rows = layout.rows
            // The info row sits in the center of the layout.
            val infoRowIdx = (rows.size + 1) / 2
            rows.forEachIndexed { rowIdx, row ->
                if (rowIdx == infoRowIdx) {
                    // The box is placed even while the row is hidden, so the button can find its center.
                    Box(
                        Modifier.fillMaxWidth().onGloballyPositioned { coords ->
                            infoCenter = coords.positionInParent() + coords.size.center.toOffset()
                            onInfoCenterChange(coords.localToWindow(coords.size.center.toOffset()).round())
                        },
                    ) {
                        // Named in full, as the enclosing column's version doesn't apply inside the box.
                        androidx.compose.animation.AnimatedVisibility(
                            visible = infoRowExpanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            infoRow()
                        }
                    }
                }

                val firstSeat = rows.take(rowIdx).sumOf { it.seats }
                when (row) {
                    SeatRow.TOP_END -> {
                        Box(Modifier.orient(PlayerOrientation.UP).weight(1f)) {
                            itemContent(items[firstSeat])
                        }
                    }

                    SeatRow.SIDES -> {
                        Row(Modifier.weight(2f)) {
                            Box(Modifier.orient(PlayerOrientation.LEFT).weight(1f)) {
                                itemContent(items[firstSeat])
                            }
                            Box(Modifier.orient(PlayerOrientation.RIGHT).weight(1f)) {
                                itemContent(items[firstSeat + 1])
                            }
                        }
                    }

                    SeatRow.BOTTOM_END -> {
                        Box(Modifier.orient(PlayerOrientation.DOWN).weight(1f)) {
                            itemContent(items[firstSeat])
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = !infoRowExpanded && infoCenter != null,
            modifier =
                Modifier
                    .padding(GRID_UNIT / 2)
                    .positionAt(infoCenter ?: Offset.Zero)
                    .background(MaterialTheme.colorScheme.background, CircleShape),
            enter =
                fadeIn() +
                    expandIn(
                        expandFrom = Alignment.Center,
                        animationSpec =
                            spring(
                                stiffness = Spring.StiffnessMediumLow,
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                            ),
                    ),
            exit =
                fadeOut() +
                    shrinkOut(
                        shrinkTowards = Alignment.Center,
                        animationSpec = spring(),
                    ),
        ) {
            infoButton()
        }
    }
}

private fun Modifier.positionAt(offset: Offset) =
    layout { measurable, constraints ->
        val view = measurable.measure(constraints)
        val size = IntOffset(view.width, view.height)
        layout(view.width, view.height) {
            view.placeRelative(offset.round() - size / 2f)
        }
    }

@Immutable
private enum class PlayerOrientation {
    LEFT,
    RIGHT,
    UP,
    DOWN,
    ;

    val isFacingSide: Boolean
        get() = this == LEFT || this == RIGHT

    val rotation: Float
        get() =
            when (this) {
                DOWN -> 0f
                LEFT -> 90f
                UP -> 180f
                RIGHT -> 270f
            }
}

private fun Modifier.orient(orientation: PlayerOrientation) =
    layout { measurable, constraints ->
        val const =
            if (orientation.isFacingSide) {
                constraints.copy(
                    minWidth = constraints.minHeight,
                    maxWidth = constraints.maxHeight,
                    minHeight = constraints.minWidth,
                    maxHeight = constraints.maxWidth,
                )
            } else {
                constraints
            }
        val placeable = measurable.measure(const)
        layout(constraints.maxWidth, constraints.maxHeight) {
            // The layer rotates around the placeable's center, so centering the unrotated
            // placeable makes the rotated one line up with these bounds.
            val x = (constraints.maxWidth - placeable.width) / 2
            val y = (constraints.maxHeight - placeable.height) / 2
            placeable.placeWithLayer(x, y) {
                rotationZ = orientation.rotation
            }
        }
    }
