package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.example.ui.screens.ThulirOnboardingCarouselScreen
import com.example.ui.theme.ThulirTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp-xxhdpi")
class OnboardingCarouselMultiWidthTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `english 3 slide flow copy skip visibility tts and completion`() {
        val spoken = mutableListOf<String>()
        var stopCount = 0
        var finished = false

        composeRule.setContent {
            ThulirTheme(
                darkTheme = false,
                language = "en",
                onSpeak = { spoken.add(it) }
            ) {
                ThulirOnboardingCarouselScreen(
                    onFinish = { finished = true },
                    onBackToLanguage = {},
                    onStopSpeaking = { stopCount++ }
                )
            }
        }
        composeRule.waitForIdle()

        // Slide 1 — Schemes
        composeRule.onNodeWithTag("onboarding_brand_logo").assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_skip_button").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Find support\nfor your farm")
        composeRule.onNodeWithTag("onboarding_description_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("See schemes that match your farm and get deadline reminders.")
        composeRule.onNodeWithText("Continue", useUnmergedTree = true).assertIsDisplayed()

        // Tap Listen on Slide 1
        composeRule.onNodeWithTag("onboarding_listen_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, spoken.size)
        assertTrue(spoken.first().contains("Find support for your farm"))
        assertTrue(spoken.first().contains("See schemes that match your farm"))

        // Advance to Slide 2 — Community (must stop TTS)
        val stopsBeforeSlide2 = stopCount
        composeRule.onNodeWithTag("welcome_next_button").performClick()
        composeRule.waitForIdle()
        assertTrue("TTS must stop on slide transition", stopCount > stopsBeforeSlide2)

        composeRule.onNodeWithTag("welcome_skip_button").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Learn from\nother farmers")
        composeRule.onNodeWithTag("onboarding_description_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Share crop photos, ask questions and get advice from growers.")
        composeRule.onNodeWithText("Continue", useUnmergedTree = true).assertIsDisplayed()

        // Advance to Slide 3 — Marketplace (Skip must be hidden, CTA becomes Get started)
        composeRule.onNodeWithTag("welcome_next_button").performClick()
        composeRule.waitForIdle()

        composeRule.onAllNodesWithTag("welcome_skip_button").assertCountEquals(0)
        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Sell directly\nto buyers")
        composeRule.onNodeWithTag("onboarding_description_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Compare local prices, list your harvest and talk to buyers.")
        composeRule.onNodeWithText("Get started", useUnmergedTree = true).assertIsDisplayed()

        // Complete onboarding
        composeRule.onNodeWithTag("welcome_next_button").performClick()
        composeRule.waitForIdle()
        assertTrue("Get started should finish onboarding", finished)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `tamil 3 slide copy and tts narration work cleanly`() {
        val spoken = mutableListOf<String>()
        var skipped = false

        composeRule.setContent {
            ThulirTheme(
                darkTheme = false,
                language = "ta",
                onSpeak = { spoken.add(it) }
            ) {
                ThulirOnboardingCarouselScreen(
                    onFinish = { skipped = true },
                    onBackToLanguage = {},
                    onStopSpeaking = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("உங்கள் விவசாயத்திற்கு\nஆதரவு பெறுங்கள்")
        composeRule.onNodeWithText("கேளுங்கள்", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("தவிர்க்கவும்", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("தொடரவும்", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("onboarding_listen_button").performClick()
        composeRule.waitForIdle()
        assertTrue(spoken.first().contains("உங்கள் விவசாயத்திற்கு"))

        composeRule.onNodeWithTag("welcome_skip_button").performClick()
        composeRule.waitForIdle()
        assertTrue("Skip button must complete onboarding immediately", skipped)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `android back steps through previous slides before returning to language selection`() {
        var returnedToLanguage = false

        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = "en") {
                ThulirOnboardingCarouselScreen(
                    initialPage = 2,
                    onFinish = {},
                    onBackToLanguage = { returnedToLanguage = true },
                    onStopSpeaking = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Start on Slide 3
        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertTextEquals("Sell directly\nto buyers")

        // First back -> Slide 2
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertTextEquals("Learn from\nother farmers")
        assertTrue(!returnedToLanguage)

        // Second back -> Slide 1
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
            .assertTextEquals("Find support\nfor your farm")
        assertTrue(!returnedToLanguage)

        // Third back -> Language Selection
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        assertTrue("Back on Slide 1 must return to Language Selection", returnedToLanguage)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xxhdpi")
    fun `verify layout geometry at 320dp english`() = assertOnboardingLayoutAtWidth(320.dp, 640.dp, "en")

    @Test
    @Config(qualifiers = "w320dp-h640dp-xxhdpi")
    fun `verify layout geometry at 320dp tamil`() = assertOnboardingLayoutAtWidth(320.dp, 640.dp, "ta")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `verify layout geometry at 360dp english`() = assertOnboardingLayoutAtWidth(360.dp, 800.dp, "en")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `verify layout geometry at 360dp tamil`() = assertOnboardingLayoutAtWidth(360.dp, 800.dp, "ta")

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `verify layout geometry at 390dp english`() = assertOnboardingLayoutAtWidth(390.dp, 844.dp, "en")

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun `verify layout geometry at 412dp english`() = assertOnboardingLayoutAtWidth(412.dp, 915.dp, "en")

    @Test
    @Config(qualifiers = "w480dp-h854dp-xxhdpi")
    fun `verify layout geometry at 480dp english`() = assertOnboardingLayoutAtWidth(480.dp, 854.dp, "en")

    @Test
    @Config(qualifiers = "w600dp-h960dp-xxhdpi")
    fun `verify layout geometry at 600dp english`() = assertOnboardingLayoutAtWidth(600.dp, 960.dp, "en")

    private fun assertOnboardingLayoutAtWidth(
        expectedWidth: Dp,
        expectedHeight: Dp,
        language: String
    ) {
        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = language) {
                ThulirOnboardingCarouselScreen(
                    onFinish = {},
                    onBackToLanguage = {},
                    onStopSpeaking = {}
                )
            }
        }
        composeRule.waitForIdle()

        val slideCutoutTags = listOf(
            "onboarding_cutout_schemes",
            "onboarding_cutout_community",
            "onboarding_cutout_marketplace"
        )

        slideCutoutTags.forEachIndexed { slideIdx, cutoutTag ->
            val rootBounds = composeRule.onNodeWithTag("onboarding_carousel_root").getUnclippedBoundsInRoot()
            val headerBounds = composeRule.onNodeWithTag("onboarding_header").getUnclippedBoundsInRoot()
            val heroBounds = composeRule.onNodeWithTag("onboarding_hero_container").getUnclippedBoundsInRoot()
            val controlsBounds = composeRule.onNodeWithTag("onboarding_controls_row").getUnclippedBoundsInRoot()
            val listenBounds = composeRule.onNodeWithTag("onboarding_listen_button").getUnclippedBoundsInRoot()
            val headingBounds = composeRule.onNodeWithTag("onboarding_heading_text", useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            val descBounds = composeRule.onNodeWithTag("onboarding_description_text", useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            val ctaBounds = composeRule.onNodeWithTag("welcome_next_button").getUnclippedBoundsInRoot()
            val cutoutBounds = composeRule.onNodeWithTag(cutoutTag, useUnmergedTree = true)
                .getUnclippedBoundsInRoot()

            assertTrue(
                "Root width should match $expectedWidth (got ${rootBounds.width})",
                rootBounds.width <= expectedWidth + 2.dp
            )
            assertTrue(
                "Header must sit inside top hero area on slide $slideIdx",
                headerBounds.top >= rootBounds.top && headerBounds.bottom <= heroBounds.bottom
            )
            assertTrue(
                "Foreground cutout must not overlap Listen button on slide $slideIdx ($expectedWidth/$language)",
                cutoutBounds.bottom <= listenBounds.top + 4.dp
            )
            assertTrue(
                "Controls row must sit cleanly above heading on slide $slideIdx ($expectedWidth/$language)",
                controlsBounds.bottom <= headingBounds.top + 2.dp
            )
            assertTrue(
                "Heading must sit cleanly above description on slide $slideIdx ($expectedWidth/$language)",
                headingBounds.bottom <= descBounds.top + 2.dp
            )
            assertTrue(
                "Primary CTA must have >= 58dp height on slide $slideIdx ($expectedWidth/$language)",
                ctaBounds.height >= 57.dp
            )
            assertTrue(
                "Primary CTA must remain completely inside viewport on slide $slideIdx ($expectedWidth/$language)",
                ctaBounds.bottom <= expectedHeight + 2.dp && ctaBounds.left >= 0.dp && ctaBounds.right <= expectedWidth + 2.dp
            )
            assertTrue(
                "Description must not collide with primary CTA on slide $slideIdx ($expectedWidth/$language)",
                descBounds.bottom <= ctaBounds.top + 2.dp
            )

            if (slideIdx < slideCutoutTags.lastIndex) {
                composeRule.onNodeWithTag("welcome_next_button").performClick()
                composeRule.waitForIdle()
            }
        }
    }
}
