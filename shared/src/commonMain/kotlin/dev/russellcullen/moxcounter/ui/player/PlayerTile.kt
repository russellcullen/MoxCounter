package dev.russellcullen.moxcounter.ui.player

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val heroDamageMap: Map<Int, Int> = emptyMap(),
) {
    val totalLife = life - heroDamageMap.values.sum()
}
