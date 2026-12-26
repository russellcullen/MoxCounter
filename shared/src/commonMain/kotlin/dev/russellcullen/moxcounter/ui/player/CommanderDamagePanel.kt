package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.game.LETHAL_COMMANDER_DAMAGE
import dev.russellcullen.moxcounter.game.Player
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.add_damage_label
import dev.russellcullen.moxcounter.shared.generated.resources.done_cta
import dev.russellcullen.moxcounter.shared.generated.resources.own_commander_label
import dev.russellcullen.moxcounter.shared.generated.resources.remove_damage_label
import dev.russellcullen.moxcounter.shared.generated.resources.remove_mode_label
import dev.russellcullen.moxcounter.shared.generated.resources.subtract
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_BLOCKS_IN_ONE_ROW = 4
private const val BLOCKS_PER_ROW = 3
private val BLOCK_SPACING = 6.dp
private val BUTTON_WIDTH = 58.dp
private val BUTTON_HEIGHT = 48.dp

// The least height that fits the life total above two stacked buttons.
private val STACKED_BUTTONS_MIN_HEIGHT = 144.dp

// Below this width or height, a block has room only for its number.
private val FULL_BLOCK_MIN_SIZE = 44.dp

/**
 * Fills a player's tile with a block for each commander that can damage them. Tapping a block adds
 * damage, and the minus button switches the blocks to removing it.
 */
@Composable
internal fun CommanderDamagePanel(
    player: Player,
    players: Collection<Player>,
    onDamageChange: (fromId: Int, delta: Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var removing by remember { mutableStateOf(false) }
    // The text has to fit the blocks, so it doesn't grow with the system's font size.
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density)) {
        BoxWithConstraints(modifier.fillMaxSize().padding(GRID_UNIT)) {
            val stackButtons = maxHeight >= STACKED_BUTTONS_MIN_HEIGHT
            Row(horizontalArrangement = Arrangement.spacedBy(GRID_UNIT)) {
                Column(
                    // A fixed width, so a long life total can't squeeze the blocks.
                    modifier = Modifier.fillMaxHeight().width(if (stackButtons) BUTTON_WIDTH else BUTTON_WIDTH * 2 + BLOCK_SPACING),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val life = "${player.totalLife}"
                    Text(
                        text = life,
                        fontSize = if (life.length <= 2) 32.sp else 26.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                    )
                    val buttons = @Composable {
                        RemoveToggle(checked = removing, onCheckedChange = { removing = it })
                        DoneButton(onClick = onDone)
                    }
                    if (stackButtons) {
                        Column(verticalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) { buttons() }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) { buttons() }
                    }
                }
                DamageBlocks(
                    modifier = Modifier.weight(1f),
                    player = player,
                    // Your own commander goes last, as it only matters when someone else controls it.
                    sources = players.sortedBy { it.id == player.id },
                    removing = removing,
                    onDamageChange = onDamageChange,
                )
            }
        }
    }
}

@Composable
private fun RemoveToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    FilledTonalIconToggleButton(
        modifier = Modifier.width(BUTTON_WIDTH).height(BUTTON_HEIGHT),
        checked = checked,
        onCheckedChange = onCheckedChange,
        shape = CircleShape,
    ) {
        Icon(painterResource(Res.drawable.subtract), contentDescription = stringResource(Res.string.remove_mode_label))
    }
}

@Composable
private fun DoneButton(onClick: () -> Unit) {
    Button(
        modifier = Modifier.width(BUTTON_WIDTH).height(BUTTON_HEIGHT),
        contentPadding = PaddingValues(0.dp),
        onClick = onClick,
    ) {
        Text(text = stringResource(Res.string.done_cta), maxLines = 1)
    }
}

@Composable
private fun DamageBlocks(
    player: Player,
    sources: List<Player>,
    removing: Boolean,
    onDamageChange: (fromId: Int, delta: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = sources.chunked(if (sources.size > MAX_BLOCKS_IN_ONE_ROW) BLOCKS_PER_ROW else MAX_BLOCKS_IN_ONE_ROW)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) {
        rows.forEach { row ->
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) {
                row.forEach { source ->
                    DamageBlock(
                        modifier = Modifier.weight(1f),
                        color = source.color,
                        damage = player.commanderDamage[source.id] ?: 0,
                        isOwn = source.id == player.id,
                        removing = removing,
                        onDamageChange = { onDamageChange(source.id, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DamageBlock(
    color: Color,
    damage: Int,
    isOwn: Boolean,
    removing: Boolean,
    onDamageChange: (delta: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sign = if (removing) -1 else 1
    val label = stringResource(if (removing) Res.string.remove_damage_label else Res.string.add_damage_label)
    val ownLabel = stringResource(Res.string.own_commander_label)
    Surface(
        modifier = modifier.fillMaxHeight(),
        color = color,
        contentColor = Color.White,
        shape = RoundedCornerShape(GRID_UNIT),
        border = BorderStroke(3.dp, Color.White).takeIf { damage >= LETHAL_COMMANDER_DAMAGE },
    ) {
        BoxWithConstraints(
            modifier =
                Modifier
                    .changeOnTapOrHold { onDamageChange(sign * it) }
                    .semantics {
                        contentDescription = label
                        stateDescription = if (isOwn) "$ownLabel, $damage" else "$damage"
                    },
        ) {
            val isCompact = minOf(maxWidth, maxHeight) < FULL_BLOCK_MIN_SIZE
            Column(
                modifier = Modifier.fillMaxWidth().align(Alignment.Center).clearAndSetSemantics {},
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "$damage",
                    fontSize = if (isCompact) 18.sp else 28.sp,
                    lineHeight = if (isCompact) 20.sp else 30.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    style =
                        MaterialTheme.typography.bodyLarge.copy(
                            shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                        ),
                )
                if (!isCompact) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isOwn) {
                            Text(text = ownLabel, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = if (removing) "—" else "+", fontSize = 14.sp, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}
