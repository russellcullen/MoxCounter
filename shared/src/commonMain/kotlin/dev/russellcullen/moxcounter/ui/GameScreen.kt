/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.russellcullen.moxcounter.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import dev.russellcullen.moxcounter.ui.board.GameBoard
import dev.russellcullen.moxcounter.ui.board.GameStore
import dev.russellcullen.moxcounter.ui.board.rememberGameState

@Composable
fun GameScreen(
    modifier: Modifier = Modifier,
    gameStore: GameStore? = null,
) {
    val gameState = rememberGameState(infoRowExpanded = true, gameStore = gameStore)
    GameBoard(
        modifier = modifier,
        state = gameState,
    )
    // Immediately hide info row to give a quick "peek" effect
    LaunchedEffect(Unit) {
        gameState.hideInfoRow()
    }
}
