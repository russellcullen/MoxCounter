package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.game.Player
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.death
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

private const val COMMANDER_DAMAGE_WIDTH_FRACTION = 0.25f

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    player: Player,
    playersById: Map<Int, Player>,
    onLifeChange: (delta: Int) -> Unit,
    onCommanderDamageChange: (fromId: Int, delta: Int) -> Unit = { _, _ -> },
) {
    var lastLife by remember { mutableIntStateOf(player.life) }
    val diff = player.life - lastLife
    LaunchedEffect(player.life) {
        delay(2500)
        lastLife = player.life
    }

    var assigningDamage by remember { mutableStateOf(false) }

    val isDead = player.totalLife <= 0

    val bgColor =
        when {
            assigningDamage -> {
                MaterialTheme.colorScheme.surfaceContainerLow
            }

            isDead -> {
                Color.Transparent
            }

            highlight -> {
                MaterialTheme.colorScheme
                    .inverseSurface
                    .copy(alpha = 0.5f)
                    .compositeOver(player.color)
            }

            else -> {
                player.color
            }
        }
    Surface(
        modifier = modifier.fillMaxSize().padding(GRID_UNIT / 2),
        color = bgColor,
        shape = RoundedCornerShape(GRID_UNIT * 1.5f),
        border = BorderStroke(GRID_UNIT / 2, player.color).takeIf { isDead || assigningDamage },
    ) {
        if (assigningDamage) {
            CommanderDamagePanel(
                player = player,
                players = playersById.values,
                onDamageChange = onCommanderDamageChange,
                onDone = { assigningDamage = false },
            )
        } else {
            LifePanel(
                player = player,
                playersById = playersById,
                recentChange = diff,
                onLifeChange = onLifeChange,
                onAssignCommanderDamage = { assigningDamage = true },
            )
        }
    }
}

/** Fills a player's tile with their life total and the commander damage they have taken. */
@Composable
private fun LifePanel(
    player: Player,
    playersById: Map<Int, Player>,
    recentChange: Int,
    onLifeChange: (delta: Int) -> Unit,
    onAssignCommanderDamage: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CounterButtonOverlay(
            showNegative = player.totalLife > 0,
            onValueChange = onLifeChange,
        )
        LifeCounter(diff = recentChange, text = player.totalLife.toString())
        CommanderDamageView(
            modifier = Modifier.fillMaxWidth(COMMANDER_DAMAGE_WIDTH_FRACTION),
            totalPlayers = playersById.size,
            damageByColor =
                player.commanderDamage.mapKeys { (k) ->
                    playersById[k]?.color ?: Color.Transparent
                },
            onAssignCommanderDamage = onAssignCommanderDamage,
        )
        if (player.totalLife <= 0) {
            Icon(
                modifier = Modifier.padding(GRID_UNIT * 2).fillMaxSize(),
                tint = Color.White.copy(alpha = 0.1f),
                painter = painterResource(Res.drawable.death),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun LifeCounter(
    diff: Int,
    text: String,
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                text = diff.formatAsDiff().orEmpty(),
                textAlign = TextAlign.Center,
                style =
                    MaterialTheme.typography.headlineSmall.copy(
                        lineHeightStyle =
                            LineHeightStyle(
                                LineHeightStyle.Alignment.Bottom,
                                trim = LineHeightStyle.Trim.None,
                            ),
                    ),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Visible,
            )
        }
        Row(
            modifier = Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GRID_UNIT * 2),
        ) {
            // The tap areas already have labels, so screen readers can skip these signs.
            Text(modifier = Modifier.clearAndSetSemantics {}, text = "—")
            Text(
                modifier = Modifier.wrapContentHeight(),
                text = text,
                fontSize = if (text.length <= 2) 48.sp else 40.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Visible,
                style =
                    MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                    ),
            )
            Text(modifier = Modifier.clearAndSetSemantics {}, text = "+")
        }
        Spacer(modifier = Modifier.weight(1f).fillMaxWidth())
    }
}

private fun Int.formatAsDiff(): String? =
    when {
        this == 0 -> null
        this > 0 -> "+$this"
        else -> this.toString()
    }
