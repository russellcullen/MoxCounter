package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.russellcullen.moxcounter.R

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
        ElevatedCard(modifier = Modifier.wrapContentSize()) {
            Column {
                Row {

                }
                Row {
                    Switch(
                        checked = tax.tax2 != null,
                        onCheckedChange = { checked ->
                            onTaxChange(tax.copy(tax2 = 0.takeIf { checked }))
                        }
                    )
                    Text(text = "Partner")
                }
            }
        }
    }
}