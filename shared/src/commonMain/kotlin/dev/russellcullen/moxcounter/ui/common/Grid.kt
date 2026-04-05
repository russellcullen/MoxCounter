package dev.russellcullen.moxcounter.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING

@Composable
fun <T> Grid(
    items: List<T>,
    rowLength: Int,
    modifier: Modifier = Modifier,
    rowAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    gridSpacing: Dp = ITEM_SPACING,
    rowArrangement: Arrangement.Horizontal = Arrangement.spacedBy(gridSpacing),
    columnArrangement: Arrangement.Vertical = Arrangement.spacedBy(gridSpacing),
    itemContent: @Composable RowScope.(T) -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = columnArrangement,
        horizontalAlignment = rowAlignment,
    ) {
        items.chunked(rowLength).forEach { rowItems ->
            Row(
                horizontalArrangement = rowArrangement,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                rowItems.forEach { item ->
                    itemContent(item)
                }
            }
        }
    }
}
