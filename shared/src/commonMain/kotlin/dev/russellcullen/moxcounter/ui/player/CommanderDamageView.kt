package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommanderDamageView(
    modifier: Modifier = Modifier,
    totalPlayers: Int,
    damageByColor: Map<Color, Int> = emptyMap(),
    onAssignCommanderDamage: () -> Unit = {},
) {
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(GRID_UNIT))
                .clickable { onAssignCommanderDamage() },
    ) {
        Column(
            modifier =
                Modifier.padding(
                    vertical = GRID_UNIT / 2,
                    horizontal = GRID_UNIT / 2,
                ),
            verticalArrangement = Arrangement.spacedBy(GRID_UNIT / 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier = Modifier.padding(GRID_UNIT).size(28.dp),
                painter = painterResource(Res.drawable.skullcrown),
                contentDescription = stringResource(Res.string.commander_damage_label),
                tint = LocalContentColor.current,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                maxItemsInEachRow = totalPlayers / 2,
            ) {
                damageByColor.filter { it.value > 0 }.forEach { (color, num) ->
                    Box(
                        modifier =
                            Modifier
                                .border(1.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(GRID_UNIT / 2))
                                .background(color, shape = RoundedCornerShape(GRID_UNIT / 2))
                                .size(22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = num.toString(),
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
            }
        }
    }
}
