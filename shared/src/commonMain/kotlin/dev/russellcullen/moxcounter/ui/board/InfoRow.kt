package dev.russellcullen.moxcounter.ui.board

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.change_layout_label
import dev.russellcullen.moxcounter.shared.generated.resources.dice
import dev.russellcullen.moxcounter.shared.generated.resources.gem
import dev.russellcullen.moxcounter.shared.generated.resources.group
import dev.russellcullen.moxcounter.shared.generated.resources.hide_info_label
import dev.russellcullen.moxcounter.shared.generated.resources.refresh
import dev.russellcullen.moxcounter.shared.generated.resources.reset_game_label
import dev.russellcullen.moxcounter.shared.generated.resources.roll_dice_label
import dev.russellcullen.moxcounter.shared.generated.resources.show_info_label
import dev.russellcullen.moxcounter.shared.generated.resources.shrink
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun InfoRow(
    modifier: Modifier = Modifier,
    onRowClose: () -> Unit,
    onGameReset: () -> Unit,
    onLayoutChange: () -> Unit,
    onDiceClick: () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onLayoutChange) {
                Icon(painterResource(Res.drawable.group), contentDescription = stringResource(Res.string.change_layout_label))
            }
            IconButton(onClick = onGameReset) {
                Icon(painterResource(Res.drawable.refresh), contentDescription = stringResource(Res.string.reset_game_label))
            }
            IconButton(onClick = onDiceClick) {
                Icon(
                    painter = painterResource(Res.drawable.dice),
                    contentDescription = stringResource(Res.string.roll_dice_label),
                )
            }
            IconButton(onClick = onRowClose) {
                Icon(
                    painterResource(Res.drawable.shrink),
                    contentDescription = stringResource(Res.string.hide_info_label),
                )
            }
        }
    }
}

@Composable
fun InfoButton(onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
    ) {
        Icon(
            painter = painterResource(Res.drawable.gem),
            contentDescription = stringResource(Res.string.show_info_label),
        )
    }
}
