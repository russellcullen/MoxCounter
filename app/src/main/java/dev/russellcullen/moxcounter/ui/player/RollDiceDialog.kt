package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlin.random.Random

private val diceOptions = listOf(2, 4, 6, 8, 10, 12, 20)

@Composable
fun RollDiceDialog(
    onDismissRequest: () -> Unit,
) {
    var result by remember { mutableStateOf(0) }
    Dialog(onDismissRequest = onDismissRequest) {
        Surface {
            Column {
                diceOptions.forEach { sides ->
                    TextButton(onClick = { result = Random.nextInt(1, sides + 1) }) {
                        Text(text = sides.toString())
                    }
                }
            }
        }
    }
    if (result != 0) {
        Dialog(onDismissRequest = { result = 0 }) {
            Surface(
                modifier = Modifier.defaultMinSize(96.dp, 96.dp),
                shape = RoundedCornerShape(24.dp),
            ) {
                Text(
                    modifier = Modifier.padding(12.dp),
                    text = result.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}