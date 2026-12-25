package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.compose.ui.window.Dialog
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.add
import dev.russellcullen.moxcounter.shared.generated.resources.add_damage_label
import dev.russellcullen.moxcounter.shared.generated.resources.commander_dmg_title
import dev.russellcullen.moxcounter.shared.generated.resources.remove_damage_label
import dev.russellcullen.moxcounter.shared.generated.resources.subtract
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.theme.CONTENT_PADDING
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HeroDamageDialog(
    onDismissRequest: () -> Unit,
    currentPlayer: PlayerTile,
    players: List<PlayerTile>,
    onDamageChange: (fromId: Int, delta: Int) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
    ) {
        ElevatedCard(modifier = Modifier.fillMaxWidth(0.9f)) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(GRID_UNIT),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    modifier = Modifier.padding(vertical = ITEM_SPACING),
                    text = stringResource(Res.string.commander_dmg_title),
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                players.forEach { player ->
                    val dmg = currentPlayer.heroDamageMap[player.id] ?: 0
                    PlayerRow(
                        text = "$dmg",
                        color = player.color,
                        showNegative = dmg > 0,
                        onNegativeClicked = { onDamageChange(player.id, -1) },
                        onPositiveClicked = { onDamageChange(player.id, 1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(
    text: String,
    color: Color,
    showNegative: Boolean,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
) {
    Surface(
        color = color,
        shape = RoundedCornerShape(GRID_UNIT),
        modifier = Modifier.fillMaxWidth().padding(GRID_UNIT),
    ) {
        Row(
            modifier = Modifier.height(64.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(horizontal = CONTENT_PADDING, vertical = ITEM_SPACING),
                text = text,
                style =
                    MaterialTheme.typography.displaySmall.copy(
                        shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                    ),
            )
            if (showNegative) {
                Box(
                    modifier = Modifier.fillMaxHeight().clickable(role = Role.Button) { onNegativeClicked() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        modifier =
                            Modifier
                                .padding(1.5 * GRID_UNIT),
                        painter = painterResource(Res.drawable.subtract),
                        contentDescription = stringResource(Res.string.remove_damage_label),
                    )
                }
            }
            Box(
                modifier = Modifier.fillMaxHeight().clickable(role = Role.Button) { onPositiveClicked() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    modifier = Modifier.padding(1.5 * GRID_UNIT),
                    painter = painterResource(Res.drawable.add),
                    contentDescription = stringResource(Res.string.add_damage_label),
                )
            }
        }
    }
}
