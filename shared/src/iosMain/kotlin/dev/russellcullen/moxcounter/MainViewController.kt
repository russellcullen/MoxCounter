package dev.russellcullen.moxcounter

import androidx.compose.ui.window.ComposeUIViewController
import dev.russellcullen.moxcounter.ui.MoxCounterApp

fun MainViewController() = ComposeUIViewController { MoxCounterApp(gameStore = UserDefaultsGameStore) }
