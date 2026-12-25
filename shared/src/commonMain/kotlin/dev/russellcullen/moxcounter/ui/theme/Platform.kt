package dev.russellcullen.moxcounter.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Colors based on the wallpaper, or null where that isn't supported. */
@Composable
expect fun dynamicDarkColorScheme(): ColorScheme?
