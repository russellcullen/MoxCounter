package dev.russellcullen.moxcounter.ui.player

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.common.Grid
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

@Immutable
data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val counters: List<Counter> = emptyList(),
) {
    internal val combinedCounters = listOf(Counter(life, R.drawable.heart)) + counters
}

data class Counter(
    val count: Int,
    @DrawableRes val icon: Int,
)

@Immutable
enum class Rotation {
    LEFT, RIGHT, TOP, BOTTOM;

    val isVertical: Boolean
        get() = this == TOP || this == BOTTOM

    val isFlipped: Boolean
        get() = this == TOP || this == RIGHT

    val rotation: Float
        get() = when (this) {
            BOTTOM -> 0f
            LEFT -> 90f
            TOP -> 180f
            RIGHT -> 270f
        }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    rotation: Rotation = Rotation.BOTTOM,
    player: PlayerTile,
    onPlayerChange: (PlayerTile) -> Unit,
) {
    val combinedList = player.combinedCounters
    var combinedIdx by remember(combinedList.size) { mutableStateOf(combinedList.lastIndex) }
    var showIconSelector by remember(player) { mutableStateOf(false) }
    Surface(
        modifier = modifier.padding(GRID_UNIT / 2),
        color = player.color,
        shape = RoundedCornerShape(GRID_UNIT * 1.5f),
    ) {
        val count = combinedList[combinedIdx].count
        CounterButtonOverlay(
            rotation = rotation,
            onPositiveClicked = { onPlayerChange(player.updateCombined(combinedIdx, count + 1)) },
            onNegativeClicked = { onPlayerChange(player.updateCombined(combinedIdx, count - 1)) },
            onPositivePulse = { onPlayerChange(player.updateCombined(combinedIdx, count + 5)) },
            onNegativePulse = { onPlayerChange(player.updateCombined(combinedIdx, count - 5)) },
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.rotate(rotation.rotation),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 48.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                    ),
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .combinedClickable(
                            onLongClick = {
                                if (player.counters.size < COUNTER_LIST_SIZE) {
                                    showIconSelector = true
                                }
                            },
                            onClick = {
                                combinedIdx = (combinedIdx + 1) % combinedList.size
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        modifier = Modifier.padding(GRID_UNIT * 3 / 4f),
                        painter = painterResource(combinedList[combinedIdx].icon),
                        contentDescription = null,
                    )
                }
            }
            if (showIconSelector) {
                IconSelector(
                    modifier = Modifier.rotate(rotation.rotation),
                    currentCounters = combinedList,
                    onIconSelected = { iconRes ->
                        onPlayerChange(
                            player.copy(
                                counters = player.counters + Counter(0, iconRes),
                            ),
                        )
                    },
                    onDismissRequest = { showIconSelector = false },
                )
            }
        }
    }
}

@Composable
private fun IconSelector(
    currentCounters: List<Counter>,
    onIconSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismissRequest,
            ),
    )
    ElevatedCard(modifier = modifier) {
        val items = COUNTER_LIST.filter { icon ->
            currentCounters.any { it.icon == icon }.not()
        }
        Grid(
            modifier = Modifier.padding(8.dp),
            items = items,
            rowLength = if (items.size > 3) (items.size + 1) / 2 else items.size,
        ) { iconRes ->
            IconButton(onClick = { onIconSelected(iconRes); onDismissRequest() }) {
                Icon(
                    painterResource(iconRes),
                    contentDescription = null,
                )
            }
        }
    }
}

private const val COUNTER_LIST_SIZE = 6
private val COUNTER_LIST = List(COUNTER_LIST_SIZE) {
    when (it) {
        0 -> R.drawable.skull
        1 -> R.drawable.fire
        2 -> R.drawable.bolt
        3 -> R.drawable.tree
        4 -> R.drawable.sun
        5 -> R.drawable.drop
        else -> R.drawable.gem
    }
}

private fun PlayerTile.updateCombined(selectedIndex: Int, count: Int): PlayerTile {
    return if (selectedIndex == 0) {
        copy(life = count)
    } else {
        copy(
            counters = counters.mapIndexed { idx, counter ->
                if (idx == selectedIndex - 1) counter.copy(count = count) else counter
            },
        )
    }
}
