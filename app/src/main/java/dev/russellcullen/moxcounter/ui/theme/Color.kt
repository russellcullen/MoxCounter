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

package dev.russellcullen.moxcounter.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val Pink = Color(0xFFEA3556)
val Amber = Color(0xFFA83920)
val Orange = Color(0xFFFF9900)
val Mint = Color(0xFFA0D4A4)
val Olive = Color(0xFF7B9359)
val Teal = Color(0xFF0E8388)
val SeaBlue = Color(0xFF3C84AB)
val Indigo = Color(0xFF37306B)
val Violet = Color(0xFF66347F)

val PlayerColors = setOf(
    Pink, Amber, Orange, Mint, Olive, Teal, SeaBlue, Indigo, Violet
)

private val unpicked = PlayerColors.toMutableSet()

internal fun getUniqueColor(): Color {
    val color = unpicked.random()
    unpicked.remove(color)
    if (unpicked.isEmpty()) {
        unpicked.addAll(PlayerColors)
    }
    return color
}