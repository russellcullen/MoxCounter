package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaxView(
    modifier: Modifier = Modifier,
    tax: Tax,
    onTaxOpen: () -> Unit = {},
) {
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(GRID_UNIT))
                .clickable { onTaxOpen() },
    ) {
        Column(
            modifier =
                Modifier.padding(
                    vertical = GRID_UNIT / 2,
                    horizontal = GRID_UNIT / 2,
                ),
            verticalArrangement = Arrangement.spacedBy(GRID_UNIT / 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier = Modifier.padding(GRID_UNIT).size(28.dp),
                painter = painterResource(R.drawable.block),
                contentDescription = stringResource(R.string.tax_label),
                tint = LocalContentColor.current,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GRID_UNIT / 2, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(GRID_UNIT / 2, Alignment.CenterVertically),
            ) {
                if (tax.tax1 > 0 || tax.tax2 != null) {
                    TaxTextBox(text = tax.tax1.toString())
                }
                tax.tax2?.let { t ->
                    TaxTextBox(text = t.toString())
                }
            }
        }
    }
}

@Composable
private fun TaxTextBox(text: String) {
    Box(
        modifier =
            Modifier
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface,
                    RoundedCornerShape(GRID_UNIT / 2),
                ).padding(horizontal = GRID_UNIT / 2)
                .height(32.dp)
                .widthIn(min = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            overflow = TextOverflow.Visible,
            maxLines = 1,
            style =
                LocalTextStyle.current.copy(
                    shadow = Shadow(offset = Offset(1f, 1f), blurRadius = 1f),
                ),
        )
    }
}
