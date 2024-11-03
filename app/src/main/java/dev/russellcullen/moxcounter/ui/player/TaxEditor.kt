package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
        Surface(
            modifier = Modifier.wrapContentSize(),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clickable { onDismissRequest() }
                    .size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "X")
            }
            Column(
                modifier = Modifier
                    .wrapContentSize()
                    .padding(vertical = GRID_UNIT * 2, horizontal = GRID_UNIT * 2),
                verticalArrangement = Arrangement.spacedBy(GRID_UNIT),
            ) {
                Box(
                    modifier = Modifier,
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        modifier = Modifier,
                        text = "Commander Tax",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Row(
                    modifier = Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(GRID_UNIT, Alignment.CenterHorizontally),
                ) {
                    Box(
                        modifier = Modifier,
                        contentAlignment = Alignment.Center,
                    ) {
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
                    FlowRow(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.spacedBy(GRID_UNIT),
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
    Box(
        modifier = modifier
            .widthIn(max = 80.dp)
            .aspectRatio(1f)
            .border(
                2.dp,
                MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(GRID_UNIT),
            ),
        contentAlignment = Alignment.Center,
    ) {
        CounterButtonOverlay(
            showNegative = count > 0,
            changeOnClick = 2,
            changeOnHold = 2,
            onValueChange = { diff -> onCountChange(count + diff) },
        )
        Text(text = count.toString())
    }
}
