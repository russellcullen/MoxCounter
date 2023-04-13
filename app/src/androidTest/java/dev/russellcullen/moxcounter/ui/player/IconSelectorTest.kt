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

package dev.russellcullen.moxcounter.ui.player

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.russellcullen.moxcounter.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [IconSelector].
 */
@RunWith(AndroidJUnit4::class)
class IconSelectorTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val testOptions = listOf(R.drawable.heart, R.drawable.bolt, R.drawable.fire)

    @Test
    fun test_when_no_options_then_not_shown() {
        composeTestRule.setContent {
            IconSelector(
                currentIcons = emptyList(),
                iconOptions = emptyList(),
                onIconSelected = {},
                onDismissRequest = {},
            )
        }

        composeTestRule.onRoot()
            .onChildren()
            .assertCountEquals(0)
    }

    @Test
    fun test_when_same_options_then_not_shown() {
        composeTestRule.setContent {
            IconSelector(
                currentIcons = testOptions.reversed(),
                iconOptions = testOptions,
                onIconSelected = {},
                onDismissRequest = {},
            )
        }

        composeTestRule.onRoot()
            .onChildren()
            .assertCountEquals(0)
    }

    @Test
    fun test_shows_provided_options() {
        composeTestRule.setContent {
            IconSelector(
                currentIcons = emptyList(),
                iconOptions = testOptions,
                onIconSelected = {},
                onDismissRequest = {},
            )
        }

        composeTestRule
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertCountEquals(testOptions.size)
    }

    @Test
    fun test_shows_filtered_options() {
        val numRemaining = 2
        composeTestRule.setContent {
            IconSelector(
                currentIcons = testOptions.shuffled().drop(numRemaining),
                iconOptions = testOptions,
                onIconSelected = {},
                onDismissRequest = {},
            )
        }

        composeTestRule
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertCountEquals(numRemaining)
    }

    @Test
    fun test_when_background_click_then_dismiss() {
        var selected = 0
        var dismissedCount = 0
        composeTestRule.setContent {
            IconSelector(
                currentIcons = emptyList(),
                onIconSelected = { selected = it },
                onDismissRequest = { dismissedCount++ },
            )
        }

        composeTestRule
            .onNode(dismissNodeMatcher)
            .performClick()

        assert(dismissedCount == 1)
        assert(selected == 0)
    }

    @Test
    fun test_when_click_icon_then_callback_and_dismiss() {
        var selected = 0
        var dismissedCount = 0
        composeTestRule.setContent {
            IconSelector(
                currentIcons = emptyList(),
                iconOptions = testOptions,
                onIconSelected = { selected = it },
                onDismissRequest = { dismissedCount++ },
            )
        }

        composeTestRule
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .onFirst()
            .performClick()

        assert(dismissedCount == 1)
        assert(selected == testOptions.first())
    }
}

private val dismissNodeMatcher = SemanticsMatcher("matches onClickLabel") {
    it.config.getOrNull(SemanticsActions.OnClick)?.label == "dismiss icon selection"
}
