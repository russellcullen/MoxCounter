package dev.russellcullen.moxcounter.ui.player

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.R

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
                Icon(painterResource(R.drawable.layout), contentDescription = null)
            }
            IconButton(onClick = onGameReset) {
                Icon(painterResource(R.drawable.refresh), contentDescription = null)
            }
            IconButton(onClick = onDiceClick) {
                Icon(painter = painterResource(R.drawable.dice), contentDescription = null)
            }
            IconButton(onClick = onRowClose) {
                Icon(
                    painterResource(R.drawable.close),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
fun InfoButton(
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.gem),
            contentDescription = null,
        )
    }
}
