package dev.russellcullen.moxcounter.ui.player

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

/** Lifts a number off the color behind it. Use with [rotateWithShadow]. */
internal val NumberShadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f)

/**
 * Draws the text upright, with its shadow, and lets the tile rotate the finished image.
 * Drawn while rotated, the shadow was heavier and pointed a different way in every seat on Android.
 */
internal fun Modifier.rotateWithShadow() =
    graphicsLayer(
        compositingStrategy = CompositingStrategy.Offscreen,
        // The image would otherwise end at the text's bounds and cut the shadow off.
        outsets = LayerOutsets(GRID_UNIT),
    )
