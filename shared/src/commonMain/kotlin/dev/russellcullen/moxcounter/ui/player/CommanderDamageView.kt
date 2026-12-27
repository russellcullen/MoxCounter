package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.commander_damage_label
import dev.russellcullen.moxcounter.shared.generated.resources.skullcrown
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val MAX_CELL_WIDTH = 18.dp
private val CELL_HEIGHT = 16.dp

// Space for the icon and the color picker's button, which share the top of the tile with the damage.
private val RESERVED_WIDTH = 88.dp

/**
 * Opens the commander damage counters, and shows the damage taken so far in a strip beside its icon.
 * The strip stays on one line, so it takes the same small space on every tile.
 */
@Composable
fun CommanderDamageView(
    tileWidth: Dp,
    modifier: Modifier = Modifier,
    damageByColor: Map<Color, Int> = emptyMap(),
    onAssignCommanderDamage: () -> Unit = {},
) {
    val damageTaken = damageByColor.filterValues { it > 0 }
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(GRID_UNIT))
                .clickable { onAssignCommanderDamage() }
                .padding(GRID_UNIT / 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.padding(start = GRID_UNIT, top = GRID_UNIT, bottom = GRID_UNIT, end = GRID_UNIT / 2).size(28.dp),
            painter = painterResource(Res.drawable.skullcrown),
            contentDescription = stringResource(Res.string.commander_damage_label),
            tint = LocalContentColor.current,
        )
        if (damageTaken.isNotEmpty()) {
            DamageStrip(
                damageByColor = damageTaken,
                cellWidth = minOf((tileWidth - RESERVED_WIDTH) / damageTaken.size, MAX_CELL_WIDTH),
            )
        }
    }
}

/** The damage from each commander, side by side in a single outline. */
@Composable
private fun DamageStrip(
    damageByColor: Map<Color, Int>,
    cellWidth: Dp,
) {
    // The white behind the cells shows as the outline and the lines between them.
    Row(
        modifier = Modifier.background(Color.White, RoundedCornerShape(GRID_UNIT / 2)).padding(1.dp).clip(RoundedCornerShape(3.dp)),
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        damageByColor.forEach { (color, damage) ->
            Box(
                modifier = Modifier.size(width = cellWidth - 1.dp, height = CELL_HEIGHT).background(color),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$damage",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                )
            }
        }
    }
}
