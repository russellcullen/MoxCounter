package dev.russellcullen.moxcounter

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    @Before
    @After
    fun clearGame() {
        ApplicationProvider.getApplicationContext<Context>().deleteSharedPreferences("game")
    }

    @Test
    fun gameContinuesAfterRelaunch() {
        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.onAllNodesWithText("40").assertCountEquals(4)
            composeTestRule.onAllNodesWithContentDescription("gain life").onFirst().performClick()
            composeTestRule.onNodeWithText("41").assertExists()
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.onNodeWithText("41").assertExists()
        }
    }
}
