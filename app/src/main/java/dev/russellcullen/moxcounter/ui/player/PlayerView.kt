package dev.russellcullen.moxcounter.ui.player

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import kotlinx.coroutines.delay

@Immutable
data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val counters: List<Counter> = emptyList(),
    val heroDamageMap: Map<Int, Int> = emptyMap(),
    val tax: Tax = Tax(),
) {
    internal val combinedCounters = listOf(Counter(life, R.drawable.heart)) + counters
    internal val totalLife = life - heroDamageMap.values.sum()
}

data class Counter(
    val count: Int,
    @DrawableRes val icon: Int,
)

data class Tax(
    val tax1: Int = 0,
    val tax2: Int? = null,
)

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    player: PlayerTile,
    playersById: Map<Int, PlayerTile>,
    onPlayerChange: (PlayerTile) -> Unit,
    onAssignHeroDamage: () -> Unit = {},
) {
    val combinedList = player.combinedCounters
    val combinedIdx by remember(combinedList.size) { mutableIntStateOf(combinedList.lastIndex) }
    var showIconSelector by remember(player) { mutableStateOf(false) }
    var showTaxEditor by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var enableCommanderDamage by remember { mutableStateOf(false) }
    var lastLife by remember { mutableIntStateOf(player.life) }
    val diff = player.life - lastLife
    LaunchedEffect(player.life) {
        delay(2500)
        lastLife = player.life
    }

    val count = combinedList[combinedIdx].count
    val isDead = player.totalLife <= 0
    val value = if (combinedIdx == 0) player.totalLife else count

    val bgColor = when {
        isDead -> Color.Transparent
        highlight -> {
            MaterialTheme.colorScheme
                .inverseSurface
                .copy(alpha = 0.5f)
                .compositeOver(player.color)
        }
        else -> player.color
    }
    Surface(
        modifier = modifier.fillMaxSize().padding(GRID_UNIT / 2),
        color = bgColor,
        shape = RoundedCornerShape(GRID_UNIT * 1.5f),
        border = BorderStroke(GRID_UNIT / 2, player.color).takeIf { isDead },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CounterButtonOverlay(
                showNegative = value > 0,
                onValueChange = { change ->
                    val newCount = (count + change).coerceAtLeast(0)
                    onPlayerChange(player.updateCombined(combinedIdx, newCount))
                },
            )
            LifeCounter(diff = diff, text = value.toString())
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val width = 1 / 4f
            if (enableCommanderDamage) {
                HeroDamageView(
                    modifier = Modifier.fillMaxWidth(width),
                    totalPlayers = playersById.size,
                    heroDamageColorMap = player.heroDamageMap.mapKeys { (k) ->
                        playersById[k]?.color ?: Color.Transparent
                    },
                    onAssignHeroDamage = onAssignHeroDamage,
                )
            }
        }
        if (showIconSelector) {
            IconSelector(
                modifier = Modifier,
                currentIcons = combinedList.map { it.icon },
                onIconSelected = { iconRes ->
                    onPlayerChange(
                        player.copy(
                            counters = player.counters + Counter(0, iconRes),
                        ),
                    )
                },
                onDismissRequest = { showIconSelector = false },
            )
        }
        if (showTaxEditor) {
            TaxEditor(
                modifier = Modifier.fillMaxSize(0.8f),
                tax = player.tax,
                onTaxChange = { onPlayerChange(player.copy(tax = it)) },
                onDismissRequest = { showTaxEditor = false },
            )
        }
        if (isDead) {
            Icon(
                modifier = Modifier.padding(GRID_UNIT * 2).fillMaxSize(),
                tint = Color.White.copy(alpha = 0.1f),
                painter = painterResource(R.drawable.death),
                contentDescription = null,
            )
        }
    }
    SettingsView(
        settingsVisible = showSettings,
        mainColor = player.color,
        commanderTaxEnabled = enableCommanderDamage,
        onCommanderTaxChange = { enableCommanderDamage = it },
    )
    Box(
        modifier = Modifier.fillMaxSize().padding(GRID_UNIT / 2),
        contentAlignment = Alignment.BottomCenter,
    ) {
        IconButton(
            onClick = { showSettings = !showSettings },
        ) {
            Icon(painterResource(R.drawable.gear), contentDescription = "Player settings")
        }
    }
}

@Composable
private fun SettingsView(
    settingsVisible: Boolean,
    mainColor: Color,
    commanderTaxEnabled: Boolean,
    onCommanderTaxChange: (Boolean) -> Unit,
) {
    val enterExitOrigin = TransformOrigin(0.5f, 1f)
    AnimatedVisibility(
        modifier = Modifier.wrapContentSize().padding(GRID_UNIT),
        visible = settingsVisible,
        enter = fadeIn() + scaleIn(transformOrigin = enterExitOrigin),
        exit = fadeOut() + scaleOut(transformOrigin = enterExitOrigin),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(GRID_UNIT * 1.5f))
                .padding(bottom = GRID_UNIT * 6),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            IconToggleButton(
                checked = commanderTaxEnabled,
                onCheckedChange = onCommanderTaxChange,
                colors = IconButtonDefaults.iconToggleButtonColors().copy(
                    checkedContainerColor = mainColor,
                    checkedContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.crown),
                    contentDescription = null,
                )
            }
            IconToggleButton(
                checked = false,
                onCheckedChange = {},
                colors = IconButtonDefaults.iconToggleButtonColors().copy(
                    checkedContainerColor = mainColor,
                    checkedContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.bolt),
                    contentDescription = null,
                )
            }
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
                style = MaterialTheme.typography.headlineSmall.copy(
                    lineHeightStyle = LineHeightStyle(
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
            Text(text = "—")
            Text(
                modifier = Modifier.wrapContentHeight(),
                text = text,
                fontSize = if (text.length <= 2) 48.sp else 40.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Visible,
                style = MaterialTheme.typography.displayLarge.copy(
                    shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                ),
            )
            Text(text = "+")
        }
        Spacer(modifier = Modifier.weight(1f).fillMaxWidth())
    }
}

private fun PlayerTile.updateCombined(selectedIndex: Int, count: Int): PlayerTile {
    return if (selectedIndex == 0) {
        copy(life = count)
    } else {
        copy(
            counters = counters.mapIndexed { idx, counter ->
                if (idx == selectedIndex - 1) counter.copy(count = count) else counter
            },
        )
    }
}

private fun Int.formatAsDiff(): String? = when {
    this == 0 -> null
    this > 0 -> "+$this"
    else -> this.toString()
}
