package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.getUniqueColor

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
    initialTotal: Int = 40,
    initialColor: Color = getUniqueColor(),
    rotation: Rotation = Rotation.BOTTOM
) {
    val color by remember { mutableStateOf(initialColor) }
    var life by remember { mutableStateOf(initialTotal) }
    Surface(
        modifier = modifier.padding(4.dp),
        color = color,
        shape = RoundedCornerShape(12.dp)
    ) {
        Counter(
            isVertical = rotation.isVertical,
            isReversed = rotation.isFlipped,
            onPositiveClicked = { life++ },
            onNegativeClicked = { life-- },
        )
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                modifier = Modifier
                    .align(Alignment.Center)
                    .rotate(rotation.rotation),
                text = life.toString(),
            )
        }
    }
}
@Composable
fun Counter(
    isVertical: Boolean = false,
    isReversed: Boolean = false,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val tint = Color.Black.copy(alpha = 0.25f)
        Box(modifier = Modifier
            .fillMaxHeight(if (isVertical) 1f else 0.5f)
            .fillMaxWidth(if (isVertical) 0.5f else 1f)
            .align(Alignment.TopStart)
            .clickable { if (isReversed) onPositiveClicked() else onNegativeClicked() }
        ) {
            Icon(
                modifier = Modifier
                    .align(if (isVertical) Alignment.CenterStart else Alignment.TopCenter)
                    .padding(16.dp),
                painter = painterResource(id = if (isReversed) R.drawable.add else R.drawable.subtract),
                contentDescription = null,
                tint = tint,
            )
        }
        Box(modifier = Modifier
            .fillMaxHeight(if (isVertical) 1f else 0.5f)
            .fillMaxWidth(if (isVertical) 0.5f else 1f)
            .align(Alignment.BottomEnd)
            .clickable { if (isReversed) onNegativeClicked() else onPositiveClicked() }
        ) {
            Icon(
                modifier = Modifier
                    .align(if (isVertical) Alignment.CenterEnd else Alignment.BottomCenter)
                    .padding(16.dp),
                painter = painterResource(id = if (isReversed) R.drawable.subtract else R.drawable.add),
                contentDescription = null,
                tint = tint,
            )
        }
    }
}

@Preview
@Composable
fun PlayerGrid(
    initNum: Int = 4,
) {
    var num by remember { mutableStateOf(initNum) }
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(4.dp)) {
        when (num) {
            2 -> PlayerView(
                modifier = Modifier
                    .fillMaxHeight(0.5f),
                rotation = Rotation.TOP,
            )
            3 -> Duo(modifier = Modifier.weight(2f))
            4 -> {
                PlayerView(
                    modifier = Modifier
                        .weight(1f),
                    rotation = Rotation.TOP
                )
                Duo(modifier = Modifier.weight(2f))
            }

            5 -> {
                Duo(modifier = Modifier.weight(2f))
                Duo(modifier = Modifier.weight(2f))
            }

            6 -> {
                PlayerView(
                    modifier = Modifier.weight(1f),
                    rotation = Rotation.TOP,
                )
                Duo(modifier = Modifier.weight(2f))
                InfoRow { num = it }
                Duo(modifier = Modifier.weight(2f))
            }
        }
        if (num != 6) {
            InfoRow { num = it }
        }
        // Always one on bottom
        PlayerView(modifier = Modifier.weight(1f))
    }
}

@Composable
fun InfoRow(
    totalPlayersSelected: (Int) -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (1 .. 6).forEach { idx ->
                TextButton(onClick = { totalPlayersSelected(idx) }) {
                    Text(text = idx.toString())
                }
            }
        }
    }
}

@Composable
fun Duo(modifier: Modifier = Modifier) {
    Row(modifier) {
        PlayerView(
            modifier = Modifier.weight(1f),
            rotation = Rotation.LEFT
        )
        PlayerView(
            modifier = Modifier.weight(1f),
            rotation = Rotation.RIGHT
        )
    }
}
