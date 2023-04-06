package dev.russellcullen.moxcounter.ui.player

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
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
        Counter(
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

@Composable
fun Counter(
    rotation: Rotation = Rotation.BOTTOM,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val tint = Color.Black.copy(alpha = 0.25f)
        val sizeModifier = Modifier
            .fillMaxHeight(if (rotation.isVertical) 1f else 0.5f)
            .fillMaxWidth(if (rotation.isVertical) 0.5f else 1f)

        Box(modifier = sizeModifier
            .align(Alignment.TopStart)
            .clickable { if (rotation.isFlipped) onPositiveClicked() else onNegativeClicked() }
        ) {
            Icon(
                modifier = Modifier
                    .align(if (rotation.isVertical) Alignment.CenterStart else Alignment.TopCenter)
                    .rotate(rotation.rotation)
                    .padding(16.dp),
                painter = painterResource(id = if (rotation.isFlipped) R.drawable.add else R.drawable.subtract),
                contentDescription = null,
                tint = tint,
            )
        }
        Box(modifier = sizeModifier
            .align(Alignment.BottomEnd)
            .clickable { if (rotation.isFlipped) onNegativeClicked() else onPositiveClicked() }
        ) {
            Icon(
                modifier = Modifier
                    .align(if (rotation.isVertical) Alignment.CenterEnd else Alignment.BottomCenter)
                    .rotate(rotation.rotation)
                    .padding(16.dp),
                painter = painterResource(id = if (rotation.isFlipped) R.drawable.subtract else R.drawable.add),
                contentDescription = null,
                tint = tint,
            )
        }
    }
}

data class PlayerTile(
    val id: Int,
    val life: Int,
)

sealed class LayoutItem {
    object Info: LayoutItem()
    data class SinglePlayer(val flipped: Boolean): LayoutItem()
    object DoublePlayer: LayoutItem()
}

fun getLayout(
    layout: Layout
): List<LayoutItem> {
    // Use endcap layout for even number of players when enabled, and always for 2 players.
    val shouldEndcap = (layout.endcapLayout && layout.numPlayers % 2 == 0) || layout.numPlayers == 2
    var remaining = layout.numPlayers
    val layout = mutableListOf<LayoutItem>()
    if (shouldEndcap) {
        layout.add(LayoutItem.SinglePlayer(flipped = true))
        remaining--
    }
    val pairs = remaining/2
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

@Preview
@Composable
fun PlayerGrid(
    modifier: Modifier = Modifier,
    initNum: Int = 4,
    initLife: Int = 40,
) {
    var layout by remember { mutableStateOf(Layout(initNum, false)) }
    var players by remember(layout) {
        mutableStateOf(List(layout.numPlayers) { PlayerTile(it, initLife) })
    }
    var showLayoutDialog by remember { mutableStateOf(false) }
    var infoExpanded by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        infoExpanded = false
    }
    if (showLayoutDialog) {
        ChooseLayoutDialog(
            onDismssRequest = { showLayoutDialog = false },
            onLayoutSelect = { layout = it }
        )
    }
    Box(modifier) {
        var infoCenter by remember { mutableStateOf(Offset(0f, 0f)) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            val layoutList = getLayout(layout)
            var idx = 0
            layoutList.forEach { item ->
               when (item) {
                   is LayoutItem.SinglePlayer -> {
                       PlayerView(
                           modifier = Modifier.weight(1f),
                           rotation = if (item.flipped) Rotation.TOP else Rotation.BOTTOM,
                           player = players[idx++],
                           onPlayerChange = { players = players.update(it) },
                       )
                   }
                   is LayoutItem.DoublePlayer -> {
                       Row(Modifier.weight(2f)) {
                           PlayerView(
                               modifier = Modifier.weight(1f),
                               rotation = Rotation.LEFT,
                               player = players[idx++],
                               onPlayerChange = { players = players.update(it) },
                           )
                           PlayerView(
                               modifier = Modifier.weight(1f),
                               rotation = Rotation.RIGHT,
                               player = players[idx++],
                               onPlayerChange = { players = players.update(it) },
                           )
                       }
                   }
                   is LayoutItem.Info -> {
                       AnimatedVisibility(
                           visible = infoExpanded,
                           modifier = Modifier.onGloballyPositioned { coords ->
                               val center = coords.boundsInRoot().center
                               if (center != Offset.Zero) {
                                   infoCenter = center
                               }
                           },
                       ) {
                           InfoRow(
                               onRowClose = { infoExpanded = false },
                               onGameReset = { players = players.map { it.copy(life = initLife) } },
                               onLayoutChange = { showLayoutDialog = true },
                           )
                       }
                   }
               }
            }
        }
        AnimatedVisibility(
            visible = !infoExpanded,
            modifier = Modifier
                .layout { measurable, constraints ->
                    val view = measurable.measure(constraints)
                    val size = IntOffset(view.width, view.height)
                    layout(view.width, view.height) {
                        view.placeRelative(infoCenter.round() - size / 2f)
                    }
                }
                .background(MaterialTheme.colorScheme.background, CircleShape),
            enter  = fadeIn() + expandIn(
                expandFrom = Alignment.Center,
                animationSpec = spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioMediumBouncy
                )
            ),
            exit = fadeOut() + shrinkOut(
                shrinkTowards = Alignment.Center,
                animationSpec = spring()
            ),
        ) {
            FilledIconButton(
                onClick = { infoExpanded = true },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.gem),
                    contentDescription = null,
                )
            }
        }
    }
}

@Composable
fun InfoRow(
    modifier: Modifier = Modifier,
    onRowClose: () -> Unit,
    onGameReset: () -> Unit,
    onLayoutChange: () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onGameReset) {
                Text(text = "R")
            }
            TextButton(onClick = onLayoutChange) {
                Text(text = "N")
            }
            TextButton(onClick = onRowClose) {
                Text(text = "X")
            }
        }
    }
}

fun List<PlayerTile>.update(item: PlayerTile) = map { if (item.id == it.id) item else it }
