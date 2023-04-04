package dev.russellcullen.moxcounter.ui.player

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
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
        val sizeModifier = Modifier
            .fillMaxHeight(if (isVertical) 1f else 0.5f)
            .fillMaxWidth(if (isVertical) 0.5f else 1f)

        Box(modifier = sizeModifier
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
        Box(modifier = sizeModifier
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

const val PLAYERS_MIN = 1
const val PLAYERS_MAX = 6

@Preview
@Composable
fun PlayerGrid(
    initNum: Int = 4,
) {
    BoxWithConstraints {
        var num by remember { mutableStateOf(initNum) }
        var infoExpanded by remember { mutableStateOf(true) }
        var rowTop by remember { mutableStateOf(0f) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            val remaining = num - 1
            if (remaining % 2 == 1) {
                PlayerView(modifier = Modifier.weight(1f), rotation = Rotation.TOP)
            }
            repeat(remaining / 2) {
                Row(Modifier.weight(2f)) {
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
            AnimatedVisibility(visible = infoExpanded) {
                InfoRow(
                    totalPlayersSelected = { num = it },
                    onRowClose = { infoExpanded = false },
                )
            }
            PlayerView(modifier = Modifier
                .weight(1f)
                .onGloballyPositioned {
                    rowTop = it.boundsInRoot().top
                })
        }
        AnimatedVisibility(visible = !infoExpanded) {
            FilledIconButton(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val icon = measurable.measure(constraints)
                        layout(icon.width, icon.height) {
                            icon.placeRelative(
                                x = maxWidth.roundToPx() / 2 - icon.width / 2,
                                y = rowTop.toInt() - icon.height / 2,
                            )
                        }
                    },
                onClick = { infoExpanded = true },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            ) {
                Icon(painter = painterResource(id = R.drawable.add), contentDescription = null)
            }
        }
    }
}

@Composable
fun InfoRow(
    totalPlayersSelected: (Int) -> Unit,
    onRowClose: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (PLAYERS_MIN..PLAYERS_MAX).forEach { idx ->
                TextButton(onClick = { totalPlayersSelected(idx) }) {
                    Text(text = idx.toString())
                }
            }
            TextButton(onClick = onRowClose) {
                Text(text = "X")
            }
        }
    }
}
