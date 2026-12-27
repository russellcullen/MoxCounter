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

package dev.russellcullen.moxcounter.game

import androidx.compose.ui.graphics.Color

val Red = Color(0xFFA3121F)
val Orange = Color(0xFFE04E0A)
val Yellow = Color(0xFFCA8A04)
val Green = Color(0xFF128F46)
val Cyan = Color(0xFF069FBF)
val Blue = Color(0xFF1D4ED8)
val Purple = Color(0xFFA44DF7)
val Magenta = Color(0xFFEC4899)
val Slate = Color(0xFF4A5160)

val PlayerColors: List<Color> =
    listOf(
        Red,
        Orange,
        Yellow,
        Green,
        Cyan,
        Blue,
        Purple,
        Magenta,
        Slate,
    )

/** Shades that older versions saved in games, and the ones that replaced them. */
internal val ReplacedColors: Map<Color, Color> =
    mapOf(
        Color(0xFFEA580C) to Orange,
        Color(0xFF16A34A) to Green,
        Color(0xFF06B6D4) to Cyan,
        Color(0xFF9333EA) to Purple,
    )
