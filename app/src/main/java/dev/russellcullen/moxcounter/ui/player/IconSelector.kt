package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.common.Grid

private const val ICON_LIST_SIZE = 6
private val ICON_LIST = List(ICON_LIST_SIZE) {
    when (it) {
        0 -> R.drawable.skull
        1 -> R.drawable.fire
        2 -> R.drawable.bolt
        3 -> R.drawable.tree
        4 -> R.drawable.sun
        5 -> R.drawable.drop
        else -> R.drawable.gem
    }
}

@Composable
internal fun IconSelector(
    currentIcons: List<Int>,
    onIconSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    iconOptions: List<Int> = ICON_LIST,
) {
    val items = iconOptions.filter { icon ->
        currentIcons.any { it == icon }.not()
    }
    if (items.isEmpty()) return
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismissRequest,
                onClickLabel = stringResource(R.string.icon_selector_dismiss_label),
            ),
    )
    ElevatedCard(modifier = modifier) {
        Grid(
            modifier = Modifier.padding(8.dp),
            items = items,
            rowLength = if (items.size > 3) (items.size + 1) / 2 else items.size,
        ) { iconRes ->
            IconButton(onClick = { onIconSelected(iconRes); onDismissRequest() }) {
                Icon(
                    painterResource(iconRes),
                    contentDescription = stringResource(R.string.icon_selection_label),
                )
            }
        }
    }
}
