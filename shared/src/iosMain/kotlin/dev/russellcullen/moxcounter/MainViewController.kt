package dev.russellcullen.moxcounter

import androidx.compose.ui.window.ComposeUIViewController
import dev.russellcullen.moxcounter.ui.MoxCounterApp

@Suppress("ktlint:standard:function-naming")
fun MainViewController() = ComposeUIViewController { MoxCounterApp(gameStore = UserDefaultsGameStore) }
