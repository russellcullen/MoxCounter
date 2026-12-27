package dev.russellcullen.moxcounter.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.game.Player
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.change_color_label
import dev.russellcullen.moxcounter.shared.generated.resources.death
import dev.russellcullen.moxcounter.shared.generated.resources.palette
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_LIFE_FONT_SIZE = 160f
private const val LIFE_DIGIT_WIDTH_EM = 0.6f

// The life total and its signs together take up to about half the tile's width. This is the signs' share.
private val LIFE_SIGNS_WIDTH = 56.dp

/** A minus sign as wide as the plus, unlike a hyphen or a dash. */
internal const val MINUS = "−"

/** What a player's tile is showing. */
private enum class TileContent { LIFE, COMMANDER_DAMAGE, COLORS }

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    player: Player,
    playersById: Map<Int, Player>,
    canChangeColor: Boolean = false,
    onLifeChange: (delta: Int) -> Unit,
    onCommanderDamageChange: (fromId: Int, delta: Int) -> Unit = { _, _ -> },
    onColorChange: (Color) -> Unit = {},
) {
    var lastLife by remember { mutableIntStateOf(player.life) }
    val diff = player.life - lastLife
    LaunchedEffect(player.life) {
        delay(2500)
        lastLife = player.life
    }

    var content by remember { mutableStateOf(TileContent.LIFE) }
    val assigningDamage = content == TileContent.COMMANDER_DAMAGE

    LaunchedEffect(canChangeColor) {
        if (!canChangeColor && content == TileContent.COLORS) content = TileContent.LIFE
    }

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
        // The text has to fit the tile, so it doesn't grow with the system's font size.
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density)) {
            when (content) {
                TileContent.LIFE -> {
                    LifePanel(
                        player = player,
                        playersById = playersById,
                        recentChange = diff,
                        canChangeColor = canChangeColor,
                        onLifeChange = onLifeChange,
                        onAssignCommanderDamage = { content = TileContent.COMMANDER_DAMAGE },
                        onPickColor = { content = TileContent.COLORS },
                    )
                }

                TileContent.COMMANDER_DAMAGE -> {
                    CommanderDamagePanel(
                        player = player,
                        players = playersById.values,
                        onDamageChange = onCommanderDamageChange,
                        onDone = { content = TileContent.LIFE },
                    )
                }

                TileContent.COLORS -> {
                    ColorPanel(
                        // Keeps the colors off the border.
                        modifier = Modifier.padding(if (isDead) GRID_UNIT / 2 else 0.dp),
                        player = player,
                        onColorPick = {
                            onColorChange(it)
                            content = TileContent.LIFE
                        },
                        onCancel = { content = TileContent.LIFE },
                    )
                }
            }
        }
    }
}

/** Fills a player's tile with their life total and the commander damage they have taken. */
@Composable
private fun LifePanel(
    player: Player,
    playersById: Map<Int, Player>,
    recentChange: Int,
    canChangeColor: Boolean,
    onLifeChange: (delta: Int) -> Unit,
    onAssignCommanderDamage: () -> Unit,
    onPickColor: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        CounterButtonOverlay(
            showNegative = player.totalLife > 0,
            onValueChange = onLifeChange,
        )
        LifeCounter(
            life = player.totalLife,
            diff = recentChange,
            fontSize = lifeFontSize(digits = "${player.totalLife}".length, tileWidth = maxWidth, tileHeight = maxHeight),
        )
        CommanderDamageView(
            tileWidth = maxWidth,
            damageByColor =
                player.commanderDamage.mapKeys { (k) ->
                    playersById[k]?.color ?: Color.Transparent
                },
            onAssignCommanderDamage = onAssignCommanderDamage,
        )
        AnimatedVisibility(
            modifier = Modifier.align(Alignment.TopEnd).padding(GRID_UNIT / 2),
            visible = canChangeColor,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
        ) {
            IconButton(onClick = onPickColor) {
                Icon(painterResource(Res.drawable.palette), contentDescription = stringResource(Res.string.change_color_label))
            }
        }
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
    life: Int,
    diff: Int,
    fontSize: TextUnit,
) {
    val signSize = maxOf(20f, fontSize.value * 0.36f).sp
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
                fontSize = maxOf(14f, fontSize.value * 0.17f).sp,
                lineHeight = maxOf(18f, fontSize.value * 0.2f).sp,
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
            // At zero there is no life left to lose, but the sign keeps its space so the total stays centered.
            Text(modifier = Modifier.alpha(if (life > 0) 1f else 0f).clearAndSetSemantics {}, text = MINUS, fontSize = signSize)
            LifeTotal("$life", fontSize)
            Text(modifier = Modifier.clearAndSetSemantics {}, text = "+", fontSize = signSize)
        }
        Spacer(modifier = Modifier.weight(1f).fillMaxWidth())
    }
}

@Composable
private fun LifeTotal(
    text: String,
    fontSize: TextUnit,
) {
    Text(
        modifier = Modifier.wrapContentHeight(),
        text = text,
        fontSize = fontSize,
        // Leaves room above it for the recent change, even on the shortest tiles.
        lineHeight = fontSize,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Visible,
        style =
            MaterialTheme.typography.displayLarge.copy(
                shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
            ),
    )
}

/** The largest life total that leaves room for its signs, the recent change and the commander damage. */
private fun lifeFontSize(
    digits: Int,
    tileWidth: Dp,
    tileHeight: Dp,
): TextUnit {
    // One digit gets the same size as two, so the total doesn't jump at ten.
    val widthInEm = maxOf(digits, 2) * LIFE_DIGIT_WIDTH_EM
    val byWidth = (tileWidth / 2 - LIFE_SIGNS_WIDTH).value / widthInEm
    val byHeight = tileHeight.value / 2
    val smallest = if (digits <= 2) 48f else 40f
    return minOf(byWidth, byHeight, MAX_LIFE_FONT_SIZE).coerceAtLeast(smallest).sp
}

private fun Int.formatAsDiff(): String? =
    when {
        this == 0 -> null
        this > 0 -> "+$this"
        else -> "$MINUS${-this}"
    }
