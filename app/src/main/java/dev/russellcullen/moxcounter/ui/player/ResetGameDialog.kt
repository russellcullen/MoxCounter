package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog

private val defaultLifeOptions = listOf(20, 30, 40, 60)

@Composable
fun ResetGameDialog(
    onDismissRequest: () -> Unit,
    onGameReset: (Int) -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface {
            Column {
                defaultLifeOptions.forEach { life ->
                    TextButton(onClick = { onGameReset(life); onDismissRequest() }) {
                        Text(text = life.toString())
                    }
                }
            }
        }
    }
}