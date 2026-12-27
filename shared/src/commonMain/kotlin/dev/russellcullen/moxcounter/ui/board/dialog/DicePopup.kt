package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.d10
import dev.russellcullen.moxcounter.shared.generated.resources.d12
import dev.russellcullen.moxcounter.shared.generated.resources.d2
import dev.russellcullen.moxcounter.shared.generated.resources.d20
import dev.russellcullen.moxcounter.shared.generated.resources.d4
import dev.russellcullen.moxcounter.shared.generated.resources.d6
import dev.russellcullen.moxcounter.shared.generated.resources.d8
import dev.russellcullen.moxcounter.shared.generated.resources.die_name
import dev.russellcullen.moxcounter.shared.generated.resources.roll_die_label
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.random.Random

private val diceIcons =
    mapOf(
        2 to Res.drawable.d2,
        4 to Res.drawable.d4,
        6 to Res.drawable.d6,
        8 to Res.drawable.d8,
        10 to Res.drawable.d10,
        12 to Res.drawable.d12,
        20 to Res.drawable.d20,
    )

private const val ROLL_STEPS = 8
private const val ROLL_MILLIS = 500

// Leaves some of the board visible on both sides of the card, even on a phone.
private val MAX_CARD_WIDTH = 334.dp

/** Rolls dice in a card that floats over the board, centered on [center] in the window. */
@Composable
fun DicePopup(
    center: IntOffset,
    onDismissRequest: () -> Unit,
    random: Random = Random,
) {
    val visibility = remember { MutableTransitionState(false).apply { targetState = true } }
    Popup(
        popupPositionProvider = remember(center) { CenteredAt(center) },
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        AnimatedVisibility(visibleState = visibility, enter = fadeIn() + scaleIn(initialScale = 0.8f)) {
            Surface(
                // The padding leaves room for the shadow, which the popup would otherwise cut off.
                modifier = Modifier.padding(GRID_UNIT * 1.5f).widthIn(max = MAX_CARD_WIDTH),
                shape = RoundedCornerShape(GRID_UNIT * 3.5f),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = GRID_UNIT,
            ) {
                // The numbers have to fit the dice, so they don't grow with the system's font size.
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density)) {
                    DiceRoller(random)
                }
            }
        }
    }
}

@Composable
private fun DiceRoller(random: Random) {
    var sides by remember { mutableIntStateOf(20) }
    var result by remember { mutableStateOf<Int?>(null) }
    var rollCount by remember { mutableIntStateOf(0) }

    fun roll(die: Int) {
        sides = die
        result = random.nextInt(1, die + 1)
        rollCount++
    }

    Column(
        modifier = Modifier.padding(GRID_UNIT * 1.5f),
        verticalArrangement = Arrangement.spacedBy(GRID_UNIT),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RollResult(sides = sides, result = result, rollCount = rollCount, onClick = { roll(sides) })
        Row(horizontalArrangement = Arrangement.spacedBy(GRID_UNIT / 2)) {
            diceIcons.keys.forEach { die ->
                val label = stringResource(Res.string.roll_die_label, die)
                PickerOption(
                    modifier = Modifier.heightIn(min = 52.dp).semantics { contentDescription = label },
                    selected = die == sides,
                    role = Role.Button,
                    onClick = { roll(die) },
                ) {
                    Text(
                        modifier = Modifier.clearAndSetSemantics {},
                        text = "$die",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/** Shows the latest [result], or the name of the die before the first roll. Tapping it rolls again. */
@Composable
private fun RollResult(
    sides: Int,
    result: Int?,
    rollCount: Int,
    onClick: () -> Unit,
) {
    // Flicker through other numbers first, so rolling the same number twice still looks like a roll.
    // Starting over with each roll keeps its result hidden from the very first frame.
    val numbers = remember(rollCount) { result?.let { flickerNumbers(sides, it) }.orEmpty() }
    var step by remember(rollCount) { mutableIntStateOf(0) }
    LaunchedEffect(rollCount) {
        Animatable(0, Int.VectorConverter).animateTo(numbers.size, tween(ROLL_MILLIS, easing = LinearEasing)) {
            step = value
        }
        step = numbers.size
    }
    val flicker = numbers.getOrNull(step)
    val finalText = result?.toString() ?: stringResource(Res.string.die_name, sides)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(GRID_UNIT * 2))
                .clickable(
                    onClickLabel = stringResource(Res.string.roll_die_label, sides),
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(104.dp).alpha(0.35f),
            painter = painterResource(diceIcons.getValue(sides)),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            // Screen readers skip the flicker. Clearing the text makes a repeated number count as a change.
            modifier =
                Modifier
                    .alpha(if (flicker == null) 1f else 0.5f)
                    .clearAndSetSemantics {
                        text = AnnotatedString(if (flicker == null) finalText else "")
                        liveRegion = LiveRegionMode.Polite
                    },
            text = flicker?.toString() ?: finalText,
            fontSize = if (result == null) 28.sp else 56.sp,
            lineHeight = 64.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Random numbers to show before [result], which isn't in the list: [RollResult] shows it once these run out.
 * Each number differs from the one shown after it, so every step is visible.
 */
internal fun flickerNumbers(
    sides: Int,
    result: Int,
): List<Int> =
    // Works backwards from the result, so the last number differs from it too.
    generateSequence(result) { shownAfter -> (1..sides).filter { it != shownAfter }.random() }
        .drop(1) // The result itself.
        .take(ROLL_STEPS)
        .toList()
        .reversed()

/** Centers a popup on [center], moved as little as needed to fit inside the window. */
internal class CenteredAt(
    private val center: IntOffset,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset =
        IntOffset(
            x = (center.x - popupContentSize.width / 2).coerceIn(0, maxOf(0, windowSize.width - popupContentSize.width)),
            y = (center.y - popupContentSize.height / 2).coerceIn(0, maxOf(0, windowSize.height - popupContentSize.height)),
        )
}
