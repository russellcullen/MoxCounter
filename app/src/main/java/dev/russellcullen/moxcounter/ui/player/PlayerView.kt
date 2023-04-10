package dev.russellcullen.moxcounter.ui.player

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val counters: List<Int> = emptyList(),
)

private const val COUNTER_MAX_SIZE = 6

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    rotation: Rotation = Rotation.BOTTOM,
    player: PlayerTile,
    onPlayerChange: (PlayerTile) -> Unit,
) {
    val combinedList = listOf(player.life) + player.counters
    var combinedIdx by remember(combinedList.size) { mutableStateOf(combinedList.lastIndex) }
    val count = combinedList[combinedIdx]
    Surface(
        modifier = modifier.padding(4.dp),
        color = player.color,
        shape = RoundedCornerShape(12.dp)
    ) {
        CounterButtonOverlay(
            rotation = rotation,
            onPositiveClicked = { onPlayerChange(player.updateCombined(combinedIdx, count+1)) },
            onNegativeClicked = { onPlayerChange(player.updateCombined(combinedIdx, count-1)) },
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.rotate(rotation.rotation),
                horizontalAlignment = Alignment.CenterHorizontally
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
                                if (player.counters.size < COUNTER_MAX_SIZE) {
                                    onPlayerChange(player.copy(counters = player.counters + 0))
                                }
                            },
                            onClick = {
                                combinedIdx = (combinedIdx + 1) % combinedList.size
                            },
                        )
                    ,
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        modifier = Modifier.padding(12.dp),
                        painter = painterResource(combinedIdx.iconForIndex()),
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

@DrawableRes
private fun Int.iconForIndex() = when (this) {
    0 -> R.drawable.heart
    1 -> R.drawable.skull
    2 -> R.drawable.fire
    3 -> R.drawable.bolt
    4 -> R.drawable.tree
    5 -> R.drawable.sun
    6 -> R.drawable.drop
    else -> R.drawable.gem
}

private fun PlayerTile.updateCombined(selectedIndex: Int, count: Int): PlayerTile {
    return if (selectedIndex == 0) {
        copy(life = count)
    } else {
        copy(
            counters = counters.mapIndexed { idx, num ->
                if (idx == selectedIndex - 1) count else num
            }
        )
    }
}
