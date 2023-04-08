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
        // Supply additional options for endcap layouts
        listOf(
            PlayerLayout(numPlayers = num, endcapLayout = false),
            PlayerLayout(numPlayers = num, endcapLayout = true),
        )
    } else {
        listOf(PlayerLayout(numPlayers = num))
    }
}

@Composable
fun ChooseLayoutDialog(
    onDismissRequest: () -> Unit,
    onLayoutSelect: (PlayerLayout) -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface {
            Column {
                options.forEach { layout ->
                    TextButton(onClick = { onLayoutSelect(layout); onDismissRequest() }) {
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