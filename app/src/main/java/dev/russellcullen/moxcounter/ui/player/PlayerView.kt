package dev.russellcullen.moxcounter.ui.player

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.R

data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val counters: List<Int> = List(COUNTER_SIZE) { 0 },
)

private const val COUNTER_SIZE = 5

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    rotation: Rotation = Rotation.BOTTOM,
    player: PlayerTile,
    onPlayerChange: (PlayerTile) -> Unit,
) {
    var combinedIdx by remember { mutableStateOf(0) }
    val combinedList = listOf(player.life) + player.counters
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
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center).rotate(rotation.rotation),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                    ),
                )
                IconButton(
                    onClick = {
                        combinedIdx = (combinedIdx + 1) % combinedList.size
                    },
                ) {
                    Icon(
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
