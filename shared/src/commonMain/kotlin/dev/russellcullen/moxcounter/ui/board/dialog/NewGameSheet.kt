package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.game.SeatRow
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.new_game_title
import dev.russellcullen.moxcounter.shared.generated.resources.players_heading
import dev.russellcullen.moxcounter.shared.generated.resources.seats_each_end
import dev.russellcullen.moxcounter.shared.generated.resources.seats_heading
import dev.russellcullen.moxcounter.shared.generated.resources.seats_one_end
import dev.russellcullen.moxcounter.shared.generated.resources.seats_sides
import dev.russellcullen.moxcounter.shared.generated.resources.start_game_cta
import dev.russellcullen.moxcounter.shared.generated.resources.starting_life_heading
import dev.russellcullen.moxcounter.ui.theme.CONTENT_PADDING
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val lifeOptions = listOf(20, 30, 40, 60)

/** Sets up a new game, starting from the current [layout] and [startingLife]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewGameSheet(
    layout: PlayerLayout,
    startingLife: Int,
    onDismissRequest: () -> Unit,
    onGameStart: (PlayerLayout, Int) -> Unit,
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    var started by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = sheetState) {
        NewGameForm(
            initialLayout = layout,
            initialLife = startingLife,
            onGameStart = { newLayout, newLife ->
                // The button can still be tapped while the sheet slides away.
                if (!started) {
                    started = true
                    onGameStart(newLayout, newLife)
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismissRequest() }
                }
            },
        )
    }
}

@Composable
private fun NewGameForm(
    initialLayout: PlayerLayout,
    initialLife: Int,
    onGameStart: (PlayerLayout, Int) -> Unit,
) {
    var layout by remember { mutableStateOf(initialLayout) }
    var life by remember { mutableIntStateOf(initialLife) }
    Column(
        modifier =
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = CONTENT_PADDING, end = CONTENT_PADDING, bottom = CONTENT_PADDING),
        verticalArrangement = Arrangement.spacedBy(GRID_UNIT * 2.5f),
    ) {
        Text(
            modifier = Modifier.semantics { heading() },
            text = stringResource(Res.string.new_game_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        PickerRow(stringResource(Res.string.players_heading)) {
            PlayerLayout.playerCounts.forEach { count ->
                NumberOption(
                    number = count,
                    selected = count == layout.numPlayers,
                    onClick = { if (count != layout.numPlayers) layout = PlayerLayout.forPlayerCount(count).last() },
                )
            }
        }
        PickerRow(stringResource(Res.string.seats_heading)) {
            PlayerLayout.forPlayerCount(layout.numPlayers).forEach { option ->
                SeatsOption(layout = option, selected = option == layout, onClick = { layout = option })
            }
        }
        PickerRow(stringResource(Res.string.starting_life_heading)) {
            lifeOptions.forEach { option ->
                NumberOption(number = option, selected = option == life, onClick = { life = option })
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth().heightIn(min = GRID_UNIT * 7),
            onClick = { onGameStart(layout, life) },
        ) {
            Text(text = stringResource(Res.string.start_game_cta), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PickerRow(
    title: String,
    options: @Composable RowScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ITEM_SPACING)) {
        Text(
            modifier = Modifier.semantics { heading() },
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ITEM_SPACING),
            content = options,
        )
    }
}

@Composable
private fun RowScope.NumberOption(
    number: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    PickerOption(
        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
        selected = selected,
        onClick = onClick,
    ) {
        Text(text = "$number", style = MaterialTheme.typography.titleMedium)
    }
}

@Suppress("RestrictedApi") // Lint wrongly reports fontScale, which is public.
@Composable
private fun RowScope.SeatsOption(
    layout: PlayerLayout,
    selected: Boolean,
    onClick: () -> Unit,
) {
    PickerOption(
        modifier = Modifier.weight(1f),
        selected = selected,
        onClick = onClick,
    ) {
        val label = stringResource(layout.seatsLabel())
        val style = MaterialTheme.typography.bodyMedium
        val spacing = Arrangement.spacedBy(GRID_UNIT * 1.5f)
        // Large text needs the full width.
        if (LocalDensity.current.fontScale > 1.3f) {
            Column(
                modifier = Modifier.padding(GRID_UNIT * 1.5f),
                verticalArrangement = spacing,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SeatMap(layout)
                Text(text = label, style = style, textAlign = TextAlign.Center)
            }
        } else {
            Row(
                modifier = Modifier.padding(GRID_UNIT * 1.5f),
                horizontalArrangement = spacing,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SeatMap(layout)
                Text(modifier = Modifier.weight(1f, fill = false), text = label, style = style)
            }
        }
    }
}

/** A small picture of the board, with the same proportions as [layout] has in the game. */
@Composable
private fun SeatMap(layout: PlayerLayout) {
    val gap = GRID_UNIT / 4
    Column(
        modifier = Modifier.size(width = 44.dp, height = 72.dp),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        layout.rows.forEach { row ->
            Row(
                modifier = Modifier.weight(row.seats.toFloat()),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                repeat(row.seats) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(LocalContentColor.current, RoundedCornerShape(3.dp)),
                    )
                }
            }
        }
    }
}

private fun PlayerLayout.seatsLabel() =
    when {
        SeatRow.TOP_END in rows -> Res.string.seats_each_end
        SeatRow.BOTTOM_END in rows -> Res.string.seats_one_end
        else -> Res.string.seats_sides
    }
