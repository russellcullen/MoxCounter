package dev.russellcullen.moxcounter.ui.board

import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalView

/** Turns the board against the display, so it stays in place on the table when the device is turned. */
@Composable
internal actual fun landscapeRotation(): Float = if (LocalView.current.display?.rotation == Surface.ROTATION_270) 90f else -90f
