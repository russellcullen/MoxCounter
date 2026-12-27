package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.game.Blue
import dev.russellcullen.moxcounter.game.Cyan
import dev.russellcullen.moxcounter.game.Green
import dev.russellcullen.moxcounter.game.Magenta
import dev.russellcullen.moxcounter.game.Orange
import dev.russellcullen.moxcounter.game.Player
import dev.russellcullen.moxcounter.game.PlayerColors
import dev.russellcullen.moxcounter.game.Purple
import dev.russellcullen.moxcounter.game.Yellow
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.color_blue
import dev.russellcullen.moxcounter.shared.generated.resources.color_cyan
import dev.russellcullen.moxcounter.shared.generated.resources.color_green
import dev.russellcullen.moxcounter.shared.generated.resources.color_orange
import dev.russellcullen.moxcounter.shared.generated.resources.color_pink
import dev.russellcullen.moxcounter.shared.generated.resources.color_purple
import dev.russellcullen.moxcounter.shared.generated.resources.color_yellow
import dev.russellcullen.moxcounter.shared.generated.resources.keep_color_label
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import org.jetbrains.compose.resources.stringResource

private const val COLORS_PER_SIDE = 3
private val SWATCH_SIZE = 48.dp

// The most that fit in a row on each side of a three-digit life total, on a 360 dp wide screen.
private val ROW_SWATCH_SIZE = 44.dp

private val colorNames =
    mapOf(
        Orange to Res.string.color_orange,
        Yellow to Res.string.color_yellow,
        Green to Res.string.color_green,
        Cyan to Res.string.color_cyan,
        Blue to Res.string.color_blue,
        Purple to Res.string.color_purple,
        Magenta to Res.string.color_pink,
    )

/**
 * Fills a player's tile with the colors they can change to, on both sides of their life total.
 * Tapping anywhere else keeps their color.
 */
@Composable
internal fun ColorPanel(
    player: Player,
    onColorPick: (Color) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keepLabel = stringResource(Res.string.keep_color_label)
    val sides = (PlayerColors - player.color).chunked(COLORS_PER_SIDE)
    // The colors have to fit beside the life total, so it doesn't grow with the system's font size.
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density)) {
        BoxWithConstraints(
            modifier
                .fillMaxSize()
                .clickable(role = Role.Button, onClick = onCancel)
                .semantics { contentDescription = keepLabel },
        ) {
            val stacked = maxHeight >= SWATCH_SIZE * COLORS_PER_SIDE
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Swatches(sides.first(), stacked, onColorPick, Modifier.weight(1f))
                LifeTotal(player.totalLife.toString())
                Swatches(sides.last(), stacked, onColorPick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Swatches(
    colors: List<Color>,
    stacked: Boolean,
    onColorPick: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (stacked) {
            Column { colors.forEach { Swatch(it, SWATCH_SIZE, onClick = { onColorPick(it) }) } }
        } else {
            Row(horizontalArrangement = Arrangement.Center) {
                colors.forEach { Swatch(it, ROW_SWATCH_SIZE, onClick = { onColorPick(it) }) }
            }
        }
    }
}

@Composable
private fun Swatch(
    color: Color,
    size: Dp,
    onClick: () -> Unit,
) {
    val name = colorNames[color]?.let { stringResource(it) }.orEmpty()
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = name }
            .padding(GRID_UNIT / 4)
            .background(color, CircleShape)
            .border(3.dp, Color.White, CircleShape),
    )
}
