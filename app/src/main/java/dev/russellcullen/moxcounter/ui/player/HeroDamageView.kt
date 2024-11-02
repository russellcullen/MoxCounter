package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

@Composable
fun HeroDamageView(
    modifier: Modifier = Modifier,
    heroDamageColorMap: Map<Color, Int> = emptyMap(),
    onAssignHeroDamage: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(GRID_UNIT))
            .clickable { onAssignHeroDamage() },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(GRID_UNIT / 2),
            verticalArrangement = Arrangement.spacedBy(GRID_UNIT / 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier = Modifier.padding(GRID_UNIT).size(32.dp),
                painter = painterResource(R.drawable.shield),
                contentDescription = stringResource(R.string.commander_damage_label),
                tint = LocalContentColor.current,
            )
            heroDamageColorMap.filter { it.value > 0 }.forEach { (color, num) ->
                Box(
                    modifier = Modifier
                        .border(4.dp, color, shape = RoundedCornerShape(GRID_UNIT))
                        .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(GRID_UNIT * 2))
                        .height(24.dp).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = num.toString(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}