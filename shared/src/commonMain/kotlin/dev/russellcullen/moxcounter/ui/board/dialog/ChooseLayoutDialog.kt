package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.Dialog
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.layout
import dev.russellcullen.moxcounter.shared.generated.resources.layout_4
import dev.russellcullen.moxcounter.shared.generated.resources.layout_4_endcap
import dev.russellcullen.moxcounter.shared.generated.resources.layout_6
import dev.russellcullen.moxcounter.shared.generated.resources.layout_6_endcap
import dev.russellcullen.moxcounter.shared.generated.resources.layout_selection_label
import dev.russellcullen.moxcounter.shared.generated.resources.layout_subtitle
import dev.russellcullen.moxcounter.shared.generated.resources.layout_title
import dev.russellcullen.moxcounter.shared.generated.resources.players_subtitle
import dev.russellcullen.moxcounter.shared.generated.resources.players_title
import dev.russellcullen.moxcounter.ui.board.PlayerLayout
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import dev.russellcullen.moxcounter.ui.common.Grid
import dev.russellcullen.moxcounter.ui.theme.CONTENT_PADDING
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING

@Composable
fun ChooseLayoutDialog(
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    var playersSelected by remember { mutableIntStateOf(0) }
    if (playersSelected.hasAlternateLayout()) {
        AlternateLayoutSelection(
            numPlayers = playersSelected,
            onDismissRequest = onDismissRequest,
            onLayoutSelect = { layout ->
                onLayoutSelect(layout)
                onDismissRequest()
            },
        )
    } else {
        PlayerCountSelection(
            onDismissRequest = onDismissRequest,
            onCountSelected = { num ->
                if (num.hasAlternateLayout()) {
                    playersSelected = num
                } else {
                    onLayoutSelect(PlayerLayout(num, false))
                    onDismissRequest()
                }
            },
        )
    }
}

@Composable
private fun PlayerCountSelection(
    onDismissRequest: () -> Unit,
    onCountSelected: (Int) -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(CONTENT_PADDING),
                verticalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = stringResource(Res.string.players_title), style = MaterialTheme.typography.displaySmall)
                Text(text = stringResource(Res.string.players_subtitle), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(ITEM_SPACING))
                Grid(
                    items = (PlayerLayout.PLAYERS_MIN..PlayerLayout.PLAYERS_MAX).toList(),
                    rowLength = 2,
                    gridSpacing = ITEM_SPACING * 2,
                ) { num ->
                    PlayerCountButton(
                        numPlayers = num,
                        onClick = { onCountSelected(num) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerCountButton(
    numPlayers: Int,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.size(GRID_UNIT * 10),
        onClick = onClick,
    ) {
        Box(Modifier.fillMaxSize()) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = numPlayers.toString(),
                style = MaterialTheme.typography.displayMedium,
            )
        }
    }
}

@Composable
private fun AlternateLayoutSelection(
    numPlayers: Int,
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    val options =
        listOf(
            PlayerLayout(numPlayers = numPlayers, endcapLayout = false),
            PlayerLayout(numPlayers = numPlayers, endcapLayout = true),
        ).takeIf { numPlayers.hasAlternateLayout() }.orEmpty()
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(CONTENT_PADDING),
                verticalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = stringResource(Res.string.layout_title), style = MaterialTheme.typography.displaySmall)
                Text(text = stringResource(Res.string.layout_subtitle), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(GRID_UNIT))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                ) {
                    options.forEach { layout ->
                        Icon(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(GRID_UNIT))
                                    .clickable { onLayoutSelect(layout) },
                            painter = painterResource(layout.toDrawable()),
                            contentDescription = stringResource(Res.string.layout_selection_label),
                        )
                    }
                }
            }
        }
    }
}

private fun Int.hasAlternateLayout(): Boolean = this > 2 && this % 2 == 0

private fun PlayerLayout.toDrawable() =
    when (numPlayers) {
        4 -> if (endcapLayout) Res.drawable.layout_4_endcap else Res.drawable.layout_4
        6 -> if (endcapLayout) Res.drawable.layout_6_endcap else Res.drawable.layout_6
        else -> Res.drawable.layout
    }
