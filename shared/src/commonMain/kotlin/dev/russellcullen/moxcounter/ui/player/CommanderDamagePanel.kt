package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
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

private val LIFE_HEIGHT = 36.dp

// Shorter panels put the buttons side by side. Those are always wide, so the blocks still fit next to them.
private val STACKED_BUTTONS_MIN_HEIGHT = 120.dp

/**
 * The text that fits in a block of a certain size.
 *
 * @property sideOffset How far the label and sign are from the center of the block.
 */
private enum class BlockText(
    val numberSize: TextUnit,
    val labelSize: TextUnit = TextUnit.Unspecified,
    val signSize: TextUnit = TextUnit.Unspecified,
    val sideOffset: Dp = 0.dp,
) {
    SMALL_NUMBER_ONLY(numberSize = 14.sp),
    NUMBER_ONLY(numberSize = 18.sp),
    SMALL(numberSize = 24.sp, labelSize = 10.sp, signSize = 12.sp, sideOffset = 16.dp),
    LARGE(numberSize = 28.sp, labelSize = 12.sp, signSize = 14.sp, sideOffset = 20.dp),
    ;

    val fitsLabelAndSign: Boolean
        get() = sideOffset > 0.dp

    companion object {
        fun fitting(
            width: Dp,
            height: Dp,
        ): BlockText =
            when {
                minOf(width, height) < 28.dp -> SMALL_NUMBER_ONLY
                minOf(width, height) < 48.dp -> NUMBER_ONLY
                height < 60.dp -> SMALL
                else -> LARGE
            }
    }
}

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
    BoxWithConstraints(modifier.fillMaxSize().padding(GRID_UNIT)) {
        val stackButtons = maxHeight >= STACKED_BUTTONS_MIN_HEIGHT
        // On narrow phones, stacked buttons shrink a little to fit below the life total.
        val buttonHeight = if (stackButtons) minOf(BUTTON_HEIGHT, (maxHeight - LIFE_HEIGHT - BLOCK_SPACING) / 2) else BUTTON_HEIGHT
        Row(horizontalArrangement = Arrangement.spacedBy(GRID_UNIT)) {
            PanelControls(
                life = player.totalLife,
                stackButtons = stackButtons,
                buttonHeight = buttonHeight,
                removing = removing,
                onRemovingChange = { removing = it },
                onDone = onDone,
            )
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

/** The player's life total, above the buttons for the whole panel. */
@Composable
private fun PanelControls(
    life: Int,
    stackButtons: Boolean,
    buttonHeight: Dp,
    removing: Boolean,
    onRemovingChange: (Boolean) -> Unit,
    onDone: () -> Unit,
) {
    Column(
        // A fixed width, so a long life total can't squeeze the blocks.
        modifier = Modifier.fillMaxHeight().width(if (stackButtons) BUTTON_WIDTH else BUTTON_WIDTH * 2 + BLOCK_SPACING),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val lifeText = "$life"
        Text(
            text = lifeText,
            fontSize = if (lifeText.length <= 2) 32.sp else 26.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
        )
        val buttons = @Composable {
            RemoveToggle(checked = removing, height = buttonHeight, onCheckedChange = onRemovingChange)
            DoneButton(height = buttonHeight, onClick = onDone)
        }
        if (stackButtons) {
            Column(verticalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) { buttons() }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) { buttons() }
        }
    }
}

@Composable
private fun RemoveToggle(
    checked: Boolean,
    height: Dp,
    onCheckedChange: (Boolean) -> Unit,
) {
    FilledTonalIconToggleButton(
        modifier = Modifier.width(BUTTON_WIDTH).height(height),
        checked = checked,
        onCheckedChange = onCheckedChange,
        shape = CircleShape,
    ) {
        Icon(painterResource(Res.drawable.subtract), contentDescription = stringResource(Res.string.remove_mode_label))
    }
}

@Composable
private fun DoneButton(
    height: Dp,
    onClick: () -> Unit,
) {
    Button(
        modifier = Modifier.width(BUTTON_WIDTH).height(height),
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
            DamageBlockText(
                text = BlockText.fitting(maxWidth, maxHeight),
                damage = damage,
                label = ownLabel.takeIf { isOwn },
                sign = if (removing) MINUS else PLUS,
            )
        }
    }
}

/**
 * The [damage] in the center of a block, so the numbers line up across blocks, with the [label]
 * above it and the [sign] below. The block describes itself, so screen readers skip these.
 */
@Composable
private fun DamageBlockText(
    text: BlockText,
    damage: Int,
    label: String?,
    sign: String,
) {
    Box(modifier = Modifier.fillMaxSize().clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Text(
            modifier = Modifier.rotateWithShadow(),
            text = "$damage",
            fontSize = text.numberSize,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
            style = MaterialTheme.typography.bodyLarge.copy(shadow = NumberShadow),
        )
        // Placed by distance from the center, as line heights would add more space than short blocks have.
        if (label != null && text.fitsLabelAndSign) {
            Text(
                modifier = Modifier.offset(y = -text.sideOffset),
                text = label,
                fontSize = text.labelSize,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
        if (text.fitsLabelAndSign) {
            Text(
                modifier = Modifier.offset(y = text.sideOffset),
                text = sign,
                fontSize = text.signSize,
                letterSpacing = 0.sp,
            )
        }
    }
}
