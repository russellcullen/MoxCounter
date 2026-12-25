package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints

/**
 * Lays out the content as if the window were in portrait. When the window is wider than it is tall,
 * the content is measured with its sides swapped and turned by [landscapeRotation] degrees.
 */
internal fun Modifier.alwaysPortrait(landscapeRotation: Float) =
    layout { measurable, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val isLandscape = width > height
        val placeable =
            measurable.measure(if (isLandscape) Constraints.fixed(height, width) else Constraints.fixed(width, height))
        layout(width, height) {
            // The layer rotates around the placeable's center, so center it before turning.
            placeable.placeWithLayer((width - placeable.width) / 2, (height - placeable.height) / 2) {
                rotationZ = if (isLandscape) landscapeRotation else 0f
            }
        }
    }

/** How far to turn the board in landscape, in degrees clockwise. */
@Composable
internal expect fun landscapeRotation(): Float
