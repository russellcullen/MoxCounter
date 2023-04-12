package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.theme.CONTENT_PADDING

private const val FILL_RATIO = 0.40f

@Composable
fun CounterButtonOverlay(
    rotation: Rotation = Rotation.BOTTOM,
    onPositiveClicked: () -> Unit = {},
    onNegativeClicked: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val tint = LocalContentColor.current.copy(alpha = 0.8f)
        val sizeModifier = Modifier
            .fillMaxHeight(if (rotation.isVertical) 1f else FILL_RATIO)
            .fillMaxWidth(if (rotation.isVertical) FILL_RATIO else 1f)

        Box(
            modifier = sizeModifier
                .align(Alignment.TopStart)
                .clickable { if (rotation.isFlipped) onPositiveClicked() else onNegativeClicked() },
        ) {
            Icon(
                modifier = Modifier
                    .align(if (rotation.isVertical) Alignment.CenterStart else Alignment.TopCenter)
                    .rotate(rotation.rotation)
                    .padding(CONTENT_PADDING),
                painter = painterResource(id = if (rotation.isFlipped) R.drawable.add else R.drawable.subtract),
                contentDescription = null,
                tint = tint,
            )
        }
        Box(
            modifier = sizeModifier
                .align(Alignment.BottomEnd)
                .clickable { if (rotation.isFlipped) onNegativeClicked() else onPositiveClicked() },
        ) {
            Icon(
                modifier = Modifier
                    .align(if (rotation.isVertical) Alignment.CenterEnd else Alignment.BottomCenter)
                    .rotate(rotation.rotation)
                    .padding(CONTENT_PADDING),
                painter = painterResource(id = if (rotation.isFlipped) R.drawable.subtract else R.drawable.add),
                contentDescription = null,
                tint = tint,
            )
        }
    }
}
