package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaxEditor(
    modifier: Modifier = Modifier,
    tax: Tax,
    onTaxChange: (Tax) -> Unit,
    onDismissRequest: () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                    onClickLabel = stringResource(R.string.tax_editor_dismiss_label),
                ),
        )
        ElevatedCard(
            modifier = Modifier.wrapContentSize()
                .padding(GRID_UNIT / 2),
        ) {
            Row(
                modifier = Modifier
                    .wrapContentSize()
                    .padding(vertical = GRID_UNIT / 2, horizontal = GRID_UNIT),
                horizontalArrangement = Arrangement.spacedBy(GRID_UNIT / 2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TaxCounter(
                    modifier = Modifier,
                    count = tax.tax1,
                    onCountChange = { onTaxChange(tax.copy(tax1 = it)) },
                )
                tax.tax2?.let { t ->
                    TaxCounter(
                        modifier = Modifier,
                        count = t,
                        onCountChange = { onTaxChange(tax.copy(tax2 = it)) },
                    )
                }
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    IconButton(
                        onClick = onDismissRequest,
                    ) {
                        Icon(
                            painterResource(R.drawable.close),
                            contentDescription = stringResource(R.string.hide_info_label),
                        )
                    }
                    FilledIconToggleButton(
                        checked = tax.tax2 != null,
                        onCheckedChange = { checked ->
                            onTaxChange(tax.copy(tax2 = 0.takeIf { checked }))
                        },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.pair),
                            contentDescription = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaxCounter(
    modifier: Modifier = Modifier,
    count: Int,
    onCountChange: (Int) -> Unit,
) {
    OutlinedCard(
        modifier = modifier
            .width(64.dp)
            .padding(vertical = GRID_UNIT, horizontal = GRID_UNIT / 2),
    ) {
        Box(
            modifier = Modifier.fillMaxHeight().fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = count.toString(),
                fontSize = 24.sp,
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable { onCountChange(count + 2) }
                        .padding(GRID_UNIT),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.up),
                        contentDescription = null,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable { onCountChange((count - 2).coerceAtLeast(0)) }
                        .padding(GRID_UNIT),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.down),
                        contentDescription = null,
                    )
                }
            }
        }
    }
}
