package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog

const val PLAYERS_MIN = 2
const val PLAYERS_MAX = 6

private val options = (PLAYERS_MIN..PLAYERS_MAX).flatMap { num ->
    if (num > 2 && num % 2 == 0) {
        // Supply addition options for endcap layouts
        listOf(
            Layout(numPlayers = num, endcapLayout = false),
            Layout(numPlayers = num, endcapLayout = true),
        )
    } else {
        listOf(Layout(numPlayers = num))
    }
}

data class Layout(
    val numPlayers: Int,
    val endcapLayout: Boolean = false,
)

@Composable
fun ChooseLayoutDialog(
    onDismssRequest: () -> Unit,
    onLayoutSelect: (Layout) -> Unit,
) {
    Dialog(onDismissRequest = onDismssRequest) {
        Surface {
            Column {
                options.forEach { layout ->
                    TextButton(onClick = { onLayoutSelect(layout); onDismssRequest() }) {
                        Text(
                            text = "Players: ${layout.numPlayers}  ${
                                "with end".takeIf { layout.endcapLayout }.orEmpty()
                            }"
                        )
                    }
                }
            }
        }
    }
}