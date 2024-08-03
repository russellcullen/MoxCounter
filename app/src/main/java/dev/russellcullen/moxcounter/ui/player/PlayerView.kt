package dev.russellcullen.moxcounter.ui.player

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import kotlinx.coroutines.delay

@Immutable
data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val counters: List<Counter> = emptyList(),
    val heroDamageMap: Map<Int, Int> = emptyMap(),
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

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    rotation: Rotation = Rotation.BOTTOM,
    highlight: Boolean = false,
    player: PlayerTile,
    onPlayerChange: (PlayerTile) -> Unit,
    onLongPress: () -> Unit = {},
) {
    val combinedList = player.combinedCounters
    var combinedIdx by remember(combinedList.size) { mutableIntStateOf(combinedList.lastIndex) }
    var showIconSelector by remember(player) { mutableStateOf(false) }
    var lastLife by remember { mutableIntStateOf(player.life) }
    val diff = player.life - lastLife
    LaunchedEffect(player.life) {
        delay(2500)
        lastLife = player.life
    }

    val count = combinedList[combinedIdx].count
    val totalHeroDamage = player.heroDamageMap.values.sum()
    val isDead = (player.life - totalHeroDamage) <= 0
    val value = count - if (combinedIdx == 0) totalHeroDamage else 0

    val bgColor = when {
        isDead -> Color.Transparent
        highlight -> {
            MaterialTheme.colorScheme
                .inverseSurface
                .copy(alpha = 0.5f)
                .compositeOver(player.color)
        }
        else -> player.color
    }
    Surface(
        modifier = modifier.padding(GRID_UNIT / 2),
        color = bgColor,
        shape = RoundedCornerShape(GRID_UNIT * 1.5f),
        border = BorderStroke(GRID_UNIT / 2, player.color).takeIf { isDead },
    ) {
        if (isDead) {
            Box(modifier = Modifier.fillMaxSize()) {
                Icon(
                    modifier = Modifier.fillMaxSize().rotate(rotation.rotation),
                    tint = Color.White.copy(alpha = 0.1f),
                    painter = painterResource(R.drawable.skull),
                    contentDescription = null,
                )
            }
        }
        CounterButtonOverlay(
            rotation = rotation,
            showNegative = value > 0,
            onPositiveClicked = { onPlayerChange(player.updateCombined(combinedIdx, count + 1)) },
            onNegativeClicked = { onPlayerChange(player.updateCombined(combinedIdx, count - 1)) },
            onPositivePulse = { onPlayerChange(player.updateCombined(combinedIdx, count + 5)) },
            onNegativePulse = { onPlayerChange(player.updateCombined(combinedIdx, (count - 5).coerceAtLeast(0))) },
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                Modifier.fillMaxWidth().rotate(rotation.rotation).border(2.dp, Color.Black),
                horizontalArrangement = Arrangement.spacedBy(ITEM_SPACING * 2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = diff.formatAsDiff().takeIf { diff < 0 }.orEmpty(),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Visible,
                )
                CenterContent(
                    text = value.toString(),
                    iconRes = combinedList[combinedIdx].icon,
                    onIconLongClick = {
                        showIconSelector = true
                    },
                    onIconClick = {
                        combinedIdx = (combinedIdx + 1) % combinedList.size
                    },
                    onTextLongClick = onLongPress,
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = diff.formatAsDiff().takeIf { diff > 0 }.orEmpty(),
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Visible,
                )
            }
            if (showIconSelector) {
                IconSelector(
                    modifier = Modifier.rotate(rotation.rotation),
                    currentIcons = combinedList.map { it.icon },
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CenterContent(
    text: String,
    @DrawableRes iconRes: Int,
    onIconClick: () -> Unit,
    onIconLongClick: () -> Unit,
    onTextLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            fontSize = if (text.length <= 2) 48.sp else 40.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            style = MaterialTheme.typography.displayLarge.copy(
                shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(GRID_UNIT))
                .combinedClickable(
                    onLongClick = onTextLongClick,
                    onClick = {},
                ).padding(horizontal = GRID_UNIT),
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .combinedClickable(
                    onLongClick = onIconLongClick,
                    onClick = onIconClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier.padding(GRID_UNIT * 3 / 4f),
                painter = painterResource(iconRes),
                contentDescription = stringResource(R.string.counter_icon_label),
            )
        }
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

private fun Int.formatAsDiff(): String? = when {
    this == 0 -> null
    this > 0 -> "+$this"
    else -> this.toString()
}
