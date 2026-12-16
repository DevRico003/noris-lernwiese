package de.nori.lernwiese

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLaunchTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeShowsNoriAndLearningAreas() {
        rule.onNodeWithText("Hallo Nori!").assertIsDisplayed()
        rule.onNodeWithText("Zahlenhügel").assertIsDisplayed()
        rule.onNodeWithText("Lautewald").assertIsDisplayed()
        rule.onNodeWithText("Sandkasten").assertIsDisplayed()
        rule.onNodeWithText("Denkpfad").assertIsDisplayed()
    }

    @Test
    fun openingNumbersAreaShowsFirstActivity() {
        rule.onNodeWithTag("area_NUMBERS").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Wie viele sind es?").assertIsDisplayed()
    }

    @Test
    fun activityStartsWithExplanationBeforePractice() {
        rule.onNodeWithTag("area_NUMBERS").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Wie viele sind es?").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("So geht's").assertIsDisplayed()
        rule.onNodeWithText("Jetzt probieren").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Runde 1 von 3").assertIsDisplayed()
    }
}
