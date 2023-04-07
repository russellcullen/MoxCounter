package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.ui.theme.getUniqueColor

data class PlayerTile(
    val id: Int,
    val life: Int,
)

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    initialColor: Color = getUniqueColor(),
    rotation: Rotation = Rotation.BOTTOM,
    player: PlayerTile,
    onPlayerChange: (PlayerTile) -> Unit,
) {
    val color by remember { mutableStateOf(initialColor) }
    Surface(
        modifier = modifier.padding(4.dp),
        color = color,
        shape = RoundedCornerShape(12.dp)
    ) {
        CounterButtonOverlay(
            rotation = rotation,
            onPositiveClicked = { onPlayerChange(player.copy(life = player.life + 1)) },
            onNegativeClicked = { onPlayerChange(player.copy(life = player.life - 1)) },
        )
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                modifier = Modifier
                    .align(Alignment.Center)
                    .rotate(rotation.rotation),
                text = player.life.toString(),
                style = MaterialTheme.typography.displayLarge,
            )
        }
    }
}
