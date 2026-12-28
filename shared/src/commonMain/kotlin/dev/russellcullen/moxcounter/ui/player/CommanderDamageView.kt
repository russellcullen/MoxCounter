package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.commander_damage_label
import dev.russellcullen.moxcounter.shared.generated.resources.skullcrown
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val CELLS_PER_ROW = 3
private val CELL_WIDTH = 17.dp
private val CELL_HEIGHT = 16.dp

/**
 * Opens the commander damage counters, and shows the damage taken so far in a strip beside its icon.
 * The strip wraps instead of growing towards the life total, so it stays in the corner of every tile.
 */
@Composable
fun CommanderDamageView(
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
            DamageStrip(damageTaken)
        }
    }
}

/** The damage from each commander in a single outline. A shorter second row stretches to fill it. */
@Composable
private fun DamageStrip(damageByColor: Map<Color, Int>) {
    val rows = damageByColor.toList().let { it.chunked(if (it.size == 4) 2 else CELLS_PER_ROW) }
    // The white behind the cells shows as the outline and the lines between them.
    Column(
        modifier =
            Modifier
                .background(Color.White, RoundedCornerShape(GRID_UNIT / 2))
                .padding(1.dp)
                .clip(RoundedCornerShape(3.dp))
                .width((CELL_WIDTH + 1.dp) * rows.first().size - 1.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                row.forEach { (color, damage) -> DamageCell(color, damage, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DamageCell(
    color: Color,
    damage: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.height(CELL_HEIGHT).background(color),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$damage",
            fontWeight = FontWeight.Bold,
            // Three digits only fit when smaller. Cut off, 120 would read as 12.
            fontSize = if (damage < 100) 11.sp else 8.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
        )
    }
}
