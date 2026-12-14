package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.SeedCatalog
import com.example.data.UserProfile
import com.example.ui.components.MainTab
import com.example.ui.components.ThulirFloatingDock
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.theme.ThulirTheme
import kotlin.math.abs
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp-xxhdpi")
class HomeDashboardMultiWidthTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `all Manrope and Noto Sans Tamil font weights load cleanly`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val fontResIds = listOf(
            R.font.manrope_400,
            R.font.manrope_500,
            R.font.manrope_600,
            R.font.manrope_700,
            R.font.manrope_800,
            R.font.noto_sans_tamil_400,
            R.font.noto_sans_tamil_500,
            R.font.noto_sans_tamil_600,
            R.font.noto_sans_tamil_700,
            R.font.noto_sans_tamil_800
        )
        fontResIds.forEach { resId ->
            assertNotNull("Font resource $resId failed to load", ResourcesCompat.getFont(ctx, resId))
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `noaccount display name falls back cleanly to vanakkam only`() {
        val noAccountProfile = UserProfile(
            id = "u1",
            userId = "u1",
            fullName = "Noaccount",
            district = "Nagapattinam",
            village = "Sikkal"
        )
        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = "en") {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeDashboardScreen(
                        profile = noAccountProfile,
                        schemeProgress = null,
                        unreadCount = 2,
                        isOffline = false,
                        isAdmin = false,
                        onRetrySync = {},
                        onOpenProfile = {},
                        onOpenNotifications = {},
                        onOpenWeatherMandi = {},
                        onOpenSchemeDetail = {},
                        onOpenSchemesTab = {},
                        onOpenPriceCompare = {},
                        onOpenCreateListing = {},
                        onOpenMarketCategory = {},
                        onOpenFarmServices = {},
                        onOpenCropCalendar = {},
                        onOpenAdmin = {},
                        onOpenVoiceAssistant = {},
                        bottomDockPadding = 104.dp
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_greeting_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("வணக்கம்!")
    }

    @Test
    @Config(qualifiers = "w320dp-h680dp-xxhdpi")
    fun `verify home layout hierarchy and non overlap at 320dp`() {
        assertHomeLayoutAtWidth(320.dp, language = "en")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `verify home layout hierarchy and non overlap at 360dp`() {
        assertHomeLayoutAtWidth(360.dp, language = "en")
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `verify home layout hierarchy and non overlap at 390dp`() {
        assertHomeLayoutAtWidth(390.dp, language = "en")
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun `verify home layout hierarchy and non overlap at 412dp`() {
        assertHomeLayoutAtWidth(412.dp, language = "en")
    }

    @Test
    @Config(qualifiers = "w480dp-h960dp-xxhdpi")
    fun `verify home layout hierarchy and non overlap at 480dp`() {
        assertHomeLayoutAtWidth(480.dp, language = "en")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `verify home layout hierarchy in Tamil at 360dp`() {
        assertHomeLayoutAtWidth(360.dp, language = "ta")
    }

    private fun assertHomeLayoutAtWidth(widthDp: Dp, language: String) {
        val profile = UserProfile(
            id = "u_arul",
            userId = "u_arul",
            fullName = "Arulselvan R",
            district = "Nagapattinam",
            village = "Sikkal",
            crops = listOf("Paddy", "Banana"),
            landSizeAcres = 2.0
        )

        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = language) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeDashboardScreen(
                        profile = profile,
                        schemeProgress = null,
                        unreadCount = 3,
                        isOffline = false,
                        isAdmin = false,
                        onRetrySync = {},
                        onOpenProfile = {},
                        onOpenNotifications = {},
                        onOpenWeatherMandi = {},
                        onOpenSchemeDetail = {},
                        onOpenSchemesTab = {},
                        onOpenPriceCompare = {},
                        onOpenCreateListing = {},
                        onOpenMarketCategory = {},
                        onOpenFarmServices = {},
                        onOpenCropCalendar = {},
                        onOpenAdmin = {},
                        onOpenVoiceAssistant = {},
                        cropTasks = SeedCatalog.defaultCropTasks,
                        bottomDockPadding = 104.dp
                    )
                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        ThulirFloatingDock(
                            selectedTab = MainTab.HOME,
                            onSelectTab = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        // 1. Greeting renders real sanitized first name
        val expectedGreeting = if (language == "ta") "வணக்கம், அருள்!" else "வணக்கம், Arul!"
        composeRule.onNodeWithTag("home_greeting_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals(expectedGreeting)

        // 2. Weather Hero & Today For You card displayed with proper dimensions
        val weatherBounds = composeRule.onNodeWithTag("home_weather_hero")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Weather hero width (${weatherBounds.right - weatherBounds.left}) must span viewport $widthDp",
            (weatherBounds.right - weatherBounds.left) >= widthDp - 2.dp
        )

        composeRule.onNodeWithTag("home_today_scheme_card").assertIsDisplayed()

        // 3. Bento row: Mandi & Schemes cards equal width and equal height
        composeRule.onNodeWithTag("home_scroll_list").performScrollToKey("home_bento_row")
        composeRule.waitForIdle()
        val mandiBounds = composeRule.onNodeWithTag("home_mandi_card").getUnclippedBoundsInRoot()
        val schemesBounds = composeRule.onNodeWithTag("home_schemes_card").getUnclippedBoundsInRoot()
        val mandiW = mandiBounds.right - mandiBounds.left
        val schemesW = schemesBounds.right - schemesBounds.left
        val mandiH = mandiBounds.bottom - mandiBounds.top
        val schemesH = schemesBounds.bottom - schemesBounds.top
        assertTrue(
            "Mandi ($mandiW) and Schemes ($schemesW) must have equal width at $widthDp",
            abs((mandiW - schemesW).value) <= 2f
        )
        assertTrue(
            "Mandi ($mandiH) and Schemes ($schemesH) must have equal height at $widthDp",
            abs((mandiH - schemesH).value) <= 2f
        )

        // 4. Floating Speak button sits cleanly ABOVE floating bottom dock with zero overlap
        val speakBounds = composeRule.onNodeWithTag("home_speak_fab")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val dockBounds = composeRule.onNodeWithTag("floating_bottom_dock")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Speak button bottom (${speakBounds.bottom}) must stay above floating dock top (${dockBounds.top}) at $widthDp",
            speakBounds.bottom <= dockBounds.top - 4.dp
        )
        assertTrue(
            "Floating bottom dock height (${dockBounds.bottom - dockBounds.top}) must be >= 76dp at $widthDp",
            (dockBounds.bottom - dockBounds.top) >= 75.dp
        )

        // 5. All 5 bottom nav tabs exist & are displayed
        listOf("home", "schemes", "market", "community", "farm").forEach { tab ->
            composeRule.onNodeWithTag("nav_tab_$tab").assertIsDisplayed()
        }

        // 6. Scroll to bottom: Quick Actions & bottom shortcuts scroll COMPLETELY above Speak button
        composeRule.onNodeWithTag("home_scroll_list").performScrollToKey("home_bottom_safe_spacer")
        composeRule.waitForIdle()
        val qaPrice = composeRule.onNodeWithTag("qa_price").assertIsDisplayed().getUnclippedBoundsInRoot()
        val qaSell = composeRule.onNodeWithTag("qa_sell").assertIsDisplayed().getUnclippedBoundsInRoot()
        val qaCattle = composeRule.onNodeWithTag("qa_cattle").assertIsDisplayed().getUnclippedBoundsInRoot()
        val qaSeeds = composeRule.onNodeWithTag("qa_seeds").assertIsDisplayed().getUnclippedBoundsInRoot()

        val qaWidths = listOf(qaPrice, qaSell, qaCattle, qaSeeds).map { (it.right - it.left).value }
        assertTrue(
            "All 4 Quick Action tiles must have equal width at $widthDp: $qaWidths",
            (qaWidths.max() - qaWidths.min()) <= 2f
        )
        val qaHeights = listOf(qaPrice, qaSell, qaCattle, qaSeeds).map { (it.bottom - it.top).value }
        assertTrue(
            "All 4 Quick Action tiles must have equal height at $widthDp: $qaHeights",
            (qaHeights.max() - qaHeights.min()) <= 2f
        )
        assertTrue(
            "Quick Actions (${qaPrice.bottom}) must scroll completely above Speak button (${speakBounds.top}) at $widthDp",
            qaPrice.bottom <= speakBounds.top
        )

        val calBounds = composeRule.onNodeWithTag("home_calendar_shortcut").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(
            "Bottom shortcuts (${calBounds.bottom}) must scroll completely above Speak button (${speakBounds.top}) at $widthDp",
            calBounds.bottom <= speakBounds.top
        )
    }
}
