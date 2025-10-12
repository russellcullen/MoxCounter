package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.common.Grid
import dev.russellcullen.moxcounter.ui.theme.CONTENT_PADDING
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import kotlin.random.Random

private val diceOptions = listOf(2, 4, 6, 8, 10, 12, 20)

@Composable
fun RollDiceDialog(onDismissRequest: () -> Unit) {
    var result by remember { mutableIntStateOf(0) }
    DicePickerDialog(
        onRollResult = { result = it },
        onDismissRequest = onDismissRequest,
    )
    if (result != 0) {
        ResultDialog(result, onDismissRequest = { result = 0 })
    }
}

@Composable
private fun DicePickerDialog(
    onRollResult: (Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var selectedDie by remember { mutableIntStateOf(0) }
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(CONTENT_PADDING),
                verticalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = stringResource(R.string.dice_title), style = MaterialTheme.typography.displaySmall)
                Text(text = stringResource(R.string.dice_subtitle), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(ITEM_SPACING))
                Grid(
                    modifier = Modifier.selectableGroup(),
                    items = diceOptions,
                    rowLength = 3,
                ) { sides ->
                    DieRadioButton(
                        sides = sides,
                        selected = selectedDie == sides,
                        onDieSelect = { selectedDie = sides },
                    )
                }
                Spacer(Modifier.height(ITEM_SPACING * 2))
                Button(
                    modifier = Modifier.widthIn(min = GRID_UNIT * 20),
                    onClick = { onRollResult(Random.nextInt(1, selectedDie + 1)) },
                    enabled = diceOptions.contains(selectedDie),
                ) {
                    Text(
                        text = stringResource(R.string.roll_cta),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun DieRadioButton(
    sides: Int,
    selected: Boolean,
    onDieSelect: () -> Unit,
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .selectable(
                    selected = selected,
                    onClick = onDieSelect,
                ).size(GRID_UNIT * 9)
                .border(GRID_UNIT / 2, bgColor, RoundedCornerShape(GRID_UNIT)),
    ) {
        Text(
            modifier = Modifier.align(Alignment.Center),
            text = sides.toString(),
            style = MaterialTheme.typography.displaySmall,
        )
        Icon(
            modifier = Modifier.align(Alignment.Center).alpha(0.25f).padding(GRID_UNIT),
            painter = painterResource(sides.toDieIcon()),
            contentDescription = stringResource(R.string.select_die_label),
        )
    }
}

@Composable
private fun ResultDialog(
    result: Int,
    onDismissRequest: () -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard(
            modifier = Modifier.defaultMinSize(GRID_UNIT * 12, GRID_UNIT * 12),
        ) {
            Text(
                modifier = Modifier.padding(CONTENT_PADDING).align(Alignment.CenterHorizontally),
                text = result.toString(),
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@DrawableRes
private fun Int.toDieIcon(): Int =
    when (this) {
        2 -> R.drawable.d2
        4 -> R.drawable.d4
        6 -> R.drawable.d6
        8 -> R.drawable.d8
        10 -> R.drawable.d10
        12 -> R.drawable.d12
        20 -> R.drawable.d20
        else -> R.drawable.gem
    }
