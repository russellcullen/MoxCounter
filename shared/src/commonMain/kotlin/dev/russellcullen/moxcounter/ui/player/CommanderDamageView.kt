package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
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

private const val BADGES_BESIDE_ICON = 3

/**
 * Opens the commander damage counters, and shows the damage taken so far below its icon.
 *
 * @param compact Puts the first badges beside the icon instead, to keep them all clear of the life total on small tiles.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommanderDamageView(
    modifier: Modifier = Modifier,
    totalPlayers: Int,
    damageByColor: Map<Color, Int> = emptyMap(),
    compact: Boolean = false,
    onAssignCommanderDamage: () -> Unit = {},
) {
    val badges = damageByColor.filter { it.value > 0 }.toList()
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(GRID_UNIT))
                .clickable { onAssignCommanderDamage() }
                .padding(GRID_UNIT / 2),
        verticalArrangement = Arrangement.spacedBy(GRID_UNIT / 2),
        horizontalAlignment = if (compact) Alignment.Start else Alignment.CenterHorizontally,
    ) {
        if (compact) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                CommanderDamageIcon()
                badges.take(BADGES_BESIDE_ICON).forEach { (color, damage) ->
                    DamageBadge(color, damage, Modifier.padding(top = GRID_UNIT))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                badges.drop(BADGES_BESIDE_ICON).forEach { (color, damage) -> DamageBadge(color, damage) }
            }
        } else {
            CommanderDamageIcon()
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                maxItemsInEachRow = totalPlayers / 2,
            ) {
                badges.forEach { (color, damage) -> DamageBadge(color, damage) }
            }
        }
    }
}

@Composable
private fun CommanderDamageIcon() {
    Icon(
        modifier = Modifier.padding(GRID_UNIT).size(28.dp),
        painter = painterResource(Res.drawable.skullcrown),
        contentDescription = stringResource(Res.string.commander_damage_label),
        tint = LocalContentColor.current,
    )
}

@Composable
private fun DamageBadge(
    color: Color,
    damage: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .border(1.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(GRID_UNIT / 2))
                .background(color, shape = RoundedCornerShape(GRID_UNIT / 2))
                .size(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = damage.toString(),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            style =
                LocalTextStyle.current.copy(
                    shadow = Shadow(offset = Offset(1f, 1f), blurRadius = 1f),
                ),
        )
    }
}
