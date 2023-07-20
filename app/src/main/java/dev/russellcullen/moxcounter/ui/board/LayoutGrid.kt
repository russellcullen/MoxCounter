package dev.russellcullen.moxcounter.ui.board

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.round
import dev.russellcullen.moxcounter.ui.player.Rotation
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

@Composable
internal fun <T> LayoutGrid(
    layout: PlayerLayout,
    items: List<T>,
    modifier: Modifier = Modifier,
    infoRow: @Composable () -> Unit = {},
    infoButton: @Composable () -> Unit = {},
    infoRowExpanded: Boolean = false,
    itemContent: @Composable (T, Rotation) -> Unit,
) {
    Box(modifier) {
        var infoCenter by remember { mutableStateOf(Offset(0f, 0f)) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(GRID_UNIT / 2),
        ) {
            var idx = 0
            layout.toLayoutItems().iterator().forEach { item ->
                when (item) {
                    is LayoutItem.SinglePlayer -> {
                        Box(modifier = Modifier.weight(1f)) {
                            itemContent(
                                items[idx++],
                                if (item.flipped) Rotation.TOP else Rotation.BOTTOM,
                            )
                        }
                    }

                    is LayoutItem.DoublePlayer -> {
                        Row(Modifier.weight(2f)) {
                            Box(modifier = Modifier.weight(1f)) {
                                itemContent(items[idx++], Rotation.LEFT)
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                itemContent(items[idx++], Rotation.RIGHT)
                            }
                        }
                    }

                    is LayoutItem.Info -> {
                        AnimatedVisibility(
                            visible = infoRowExpanded,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                val center = coords.boundsInRoot().center
                                if (center != Offset.Zero) {
                                    infoCenter = center
                                }
                            },
                        ) {
                            infoRow()
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = !infoRowExpanded,
            modifier = Modifier
                .positionAt(infoCenter)
                .background(MaterialTheme.colorScheme.background, CircleShape),
            enter = fadeIn() + expandIn(
                expandFrom = Alignment.Center,
                animationSpec = spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                ),
            ),
            exit = fadeOut() + shrinkOut(
                shrinkTowards = Alignment.Center,
                animationSpec = spring(),
            ),
        ) {
            infoButton()
        }
    }
}

private fun PlayerLayout.toLayoutItems(): List<LayoutItem> {
    // Use endcap layout for even number of players when requested, and always for 2 players.
    val shouldEndcap = (endcapLayout && numPlayers % 2 == 0) || numPlayers == 2
    var remaining = numPlayers
    val layout = mutableListOf<LayoutItem>()
    if (shouldEndcap) {
        layout.add(LayoutItem.SinglePlayer(flipped = true))
        remaining--
    }
    val pairs = remaining / 2
    repeat(pairs) {
        layout.add(LayoutItem.DoublePlayer)
        remaining -= 2
    }
    if (remaining == 1) {
        layout.add(LayoutItem.SinglePlayer(flipped = false))
    }

    // Insert info row in the center of layout
    layout.add((layout.size + 1) / 2, LayoutItem.Info)

    return layout
}

private fun Modifier.positionAt(offset: Offset) = layout { measurable, constraints ->
    val view = measurable.measure(constraints)
    val size = IntOffset(view.width, view.height)
    layout(view.width, view.height) {
        view.placeRelative(offset.round() - size / 2f)
    }
}
