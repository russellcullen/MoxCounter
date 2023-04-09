package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.russellcullen.moxcounter.R

@Composable
fun CounterButtonOverlay(
    rotation: Rotation = Rotation.BOTTOM,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val tint = LocalContentColor.current.copy(alpha = 0.8f)
        val sizeModifier = Modifier
            .fillMaxHeight(if (rotation.isVertical) 1f else 0.5f)
            .fillMaxWidth(if (rotation.isVertical) 0.5f else 1f)

        Box(modifier = sizeModifier
            .align(Alignment.TopStart)
            .clickable { if (rotation.isFlipped) onPositiveClicked() else onNegativeClicked() }
        ) {
            Icon(
                modifier = Modifier
                    .align(if (rotation.isVertical) Alignment.CenterStart else Alignment.TopCenter)
                    .rotate(rotation.rotation)
                    .padding(16.dp),
                painter = painterResource(id = if (rotation.isFlipped) R.drawable.add else R.drawable.subtract),
                contentDescription = null,
                tint = tint,
            )
        }
        Box(modifier = sizeModifier
            .align(Alignment.BottomEnd)
            .clickable { if (rotation.isFlipped) onNegativeClicked() else onPositiveClicked() }
        ) {
            Icon(
                modifier = Modifier
                    .align(if (rotation.isVertical) Alignment.CenterEnd else Alignment.BottomCenter)
                    .rotate(rotation.rotation)
                    .padding(16.dp),
                painter = painterResource(id = if (rotation.isFlipped) R.drawable.subtract else R.drawable.add),
                contentDescription = null,
                tint = tint,
            )
        }
    }
}