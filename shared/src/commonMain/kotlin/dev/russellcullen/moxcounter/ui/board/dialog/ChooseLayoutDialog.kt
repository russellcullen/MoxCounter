package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import dev.russellcullen.moxcounter.game.PlayerLayout
import dev.russellcullen.moxcounter.game.SeatRow
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.layout
import dev.russellcullen.moxcounter.shared.generated.resources.layout_4
import dev.russellcullen.moxcounter.shared.generated.resources.layout_4_endcap
import dev.russellcullen.moxcounter.shared.generated.resources.layout_6
import dev.russellcullen.moxcounter.shared.generated.resources.layout_6_endcap
import dev.russellcullen.moxcounter.shared.generated.resources.layout_ends_label
import dev.russellcullen.moxcounter.shared.generated.resources.layout_sides_label
import dev.russellcullen.moxcounter.shared.generated.resources.layout_subtitle
import dev.russellcullen.moxcounter.shared.generated.resources.layout_title
import dev.russellcullen.moxcounter.shared.generated.resources.players_subtitle
import dev.russellcullen.moxcounter.shared.generated.resources.players_title
import dev.russellcullen.moxcounter.ui.common.Grid
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChooseLayoutDialog(
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    // Set once a player count with more than one layout has been picked.
    var layoutOptions by remember { mutableStateOf(emptyList<PlayerLayout>()) }
    if (layoutOptions.isNotEmpty()) {
        LayoutSelection(
            options = layoutOptions,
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
                val options = PlayerLayout.forPlayerCount(num)
                if (options.size > 1) {
                    layoutOptions = options
                } else {
                    onLayoutSelect(options.single())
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
    DialogCard(
        title = stringResource(Res.string.players_title),
        subtitle = stringResource(Res.string.players_subtitle),
        onDismissRequest = onDismissRequest,
    ) {
        Spacer(Modifier.height(ITEM_SPACING))
        Grid(
            items = PlayerLayout.playerCounts,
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
private fun LayoutSelection(
    options: List<PlayerLayout>,
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    DialogCard(
        title = stringResource(Res.string.layout_title),
        subtitle = stringResource(Res.string.layout_subtitle),
        onDismissRequest = onDismissRequest,
    ) {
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
                    contentDescription = stringResource(layout.toLabel()),
                )
            }
        }
    }
}

private fun PlayerLayout.toLabel() = if (SeatRow.TOP_END in rows) Res.string.layout_ends_label else Res.string.layout_sides_label

private fun PlayerLayout.toDrawable() =
    when (this) {
        PlayerLayout.FOUR_SIDES -> Res.drawable.layout_4
        PlayerLayout.FOUR_ENDS -> Res.drawable.layout_4_endcap
        PlayerLayout.SIX_SIDES -> Res.drawable.layout_6
        PlayerLayout.SIX_ENDS -> Res.drawable.layout_6_endcap
        PlayerLayout.TWO, PlayerLayout.THREE, PlayerLayout.FIVE -> Res.drawable.layout
    }
