package dev.russellcullen.moxcounter.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.russellcullen.moxcounter.ui.theme.getUniqueColor

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    initialTotal: Int = 40,
    color: Color = getUniqueColor(),
    rotation: Float = 0f,
) {
    var life by remember { mutableStateOf(initialTotal) }
    Surface(
        modifier = modifier,
        color = color,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .rotate(rotation)
        ) {
            Text(
                text = life.toString(),
                modifier = Modifier.align(Alignment.Center)
            )
            Spacer(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .align(Alignment.TopCenter)
                .clickable { life++ }
            )
            Spacer(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .align(Alignment.BottomCenter)
                .clickable { life-- }
            )
        }
    }
}

@Preview
@Composable
fun PlayerGrid(
    num: Int = 4,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        when (num) {
            2 -> PlayerView(
                modifier = Modifier
                    .fillMaxHeight(0.5f),
                rotation = 180f,
            )

            3 -> {
                Duo(modifier = Modifier.weight(2f))
            }

            4 -> {
                PlayerView(
                    modifier = Modifier
                        .rotate(180f)
                        .weight(1f)
                )
                Duo(modifier = Modifier.weight(2f))
            }

            5 -> {
                Duo(modifier = Modifier.weight(2f))
                Duo(modifier = Modifier.weight(2f))
            }

            6 -> {
                PlayerView(
                    modifier = Modifier
                        .rotate(180f)
                        .weight(1f)
                )
                Duo(modifier = Modifier.weight(2f))
                Duo(modifier = Modifier.weight(2f))
            }
        }
        // Always one on bottom
        PlayerView(modifier = Modifier.weight(1f))
    }
}

@Preview
@Composable
fun Duo(modifier: Modifier = Modifier) {
    Row(modifier) {
        PlayerView(
            modifier = Modifier
                .weight(1f),
            rotation = 90f,
        )
        PlayerView(
            modifier = Modifier
                .weight(1f),
            rotation = -90f,
        )
    }
}
