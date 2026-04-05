package dev.russellcullen.moxcounter.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.ui.theme.MoxCounterTheme

@Composable
fun MoxCounterApp() {
    MoxCounterTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            GameScreen(Modifier.fillMaxSize().systemBarsPadding())
        }
    }
}
