package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT

/** One of several choices in a picker, highlighted while [selected]. */
@Composable
internal fun PickerOption(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.semantics { this.role = role },
        shape = RoundedCornerShape(GRID_UNIT * 1.5f),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerHighest,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(GRID_UNIT / 4, colors.primary).takeIf { selected },
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}
