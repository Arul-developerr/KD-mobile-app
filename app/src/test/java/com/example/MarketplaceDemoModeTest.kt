package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.DemoMarketCatalog
import com.example.data.MarketplaceListing
import com.example.ui.components.photoResForKey
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.theme.ThulirTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp-xxhdpi")
class MarketplaceDemoModeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `demo market dataset parses all 69 listings and 38 dated mandi references with strict safety guardrails`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dataset = DemoMarketCatalog.load(ctx, forceReload = true)

        assertTrue(dataset.demoOnly)
        assertEquals("INR", dataset.currency)
        assertEquals(69, dataset.listings.size)
        assertEquals(54, dataset.listings.count { it.category == "PRODUCE" })
        assertEquals(5, dataset.listings.count { it.category == "SEEDS" })
        assertEquals(5, dataset.listings.count { it.category == "CATTLE" })
        assertEquals(5, dataset.listings.count { it.category == "EQUIPMENT" })

        dataset.listings.forEach { item ->
            assertTrue("Demo flag must be true for ${item.id}", item.isDemo)
            assertFalse("Demo seller must NEVER be marked verified (${item.id})", item.sellerVerified)
            assertFalse("Real contact/transactions must be disabled (${item.id})", item.contactEnabled)
            assertTrue("English name required (${item.id})", item.title.isNotBlank())
            assertTrue("Tamil name required (${item.id})", item.titleTa.isNotBlank())
            assertTrue("Seller name required (${item.id})", item.sellerName.isNotBlank())
            assertTrue("Location required (${item.id})", item.location.isNotBlank())
            assertTrue("Quantity required (${item.id})", item.quantity.isNotBlank())
            assertTrue("Price must be > 0 (${item.id})", item.priceAmount > 0.0)
            // Must resolve to a valid bundled high-res drawable resource
            val resId = photoResForKey(item.imageKey)
            assertNotEquals("Expected high-res drawable for ${item.id}", 0, resId)
        }

        // All 38 dated mandi price references loaded separately
        assertEquals(38, dataset.mandiRecords.size)
        val dec14Tomato = dataset.mandiRecords.first { it.date == "2026-12-14" }
        assertEquals("Tomato", dec14Tomato.commodity)
        assertEquals("Deshi", dec14Tomato.variety)
        assertEquals(28.0, dec14Tomato.modalINRPerKg, 0.001)
        assertEquals(37, dataset.mandiRecords.count { it.date == "2026-12-13" })
    }

    @Test
    fun `marketplace supports category switching, bilingual search, sorting, filters, and separate mandi references`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dataset = DemoMarketCatalog.load(ctx, forceReload = true)
        var openedId: String? = null
        var savedClicked = false
        var refreshed = false

        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = "en") {
                MarketplaceScreen(
                    listings = emptyList(),
                    demoListings = dataset.listings,
                    mandiRecords = dataset.mandiRecords,
                    initialCategory = "PRODUCE",
                    isLoading = false,
                    bookmarkedIds = setOf("demo-1"),
                    onTriggerRefresh = { refreshed = true },
                    onOpenListing = { openedId = it },
                    onOpenCreateListing = {},
                    onOpenMyListings = {},
                    onOpenSaved = { savedClicked = true },
                    onOpenFarmServices = {},
                    onToggleSave = {},
                    onOpenVoiceAssistant = {}
                )
            }
        }

        // Demo Mode banner & section header displayed
        composeRule.onNodeWithTag("market_demo_mode_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("market_demo_section_header").assertIsDisplayed()

        // Switch categories to Seeds, Cattle, Equipment (scroll LazyColumn to verify cards & Demo badges)
        composeRule.onNodeWithTag("market_cat_seeds").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("demo_demo-55")
        composeRule.onNodeWithTag("listing_card_demo-55").assertIsDisplayed()
        composeRule.onNodeWithTag("demo_badge_demo-55", useUnmergedTree = true).assertIsDisplayed()

        // Test Price sorting (Low-High puts Green gram ₹140 before CR 1009 paddy ₹510)
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_filters")
        composeRule.onNodeWithTag("market_sort_price").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("demo_demo-59")
        composeRule.onNodeWithTag("listing_card_demo-59").assertIsDisplayed()

        // Switch to Cattle
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_categories")
        composeRule.onNodeWithTag("market_cat_cattle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("demo_demo-60")
        composeRule.onNodeWithTag("listing_card_demo-60").assertIsDisplayed()

        // Switch to Equipment and open product detail
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_categories")
        composeRule.onNodeWithTag("market_cat_equipment").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("demo_demo-68")
        composeRule.onNodeWithTag("listing_card_demo-68").assertIsDisplayed()
        composeRule.onNodeWithTag("listing_card_demo-68").performClick()
        assertEquals("demo-68", openedId)

        // Test Refresh & Saved buttons
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_filters")
        composeRule.onNodeWithTag("market_saved_btn").performClick()
        assertTrue(savedClicked)
        composeRule.onNodeWithTag("market_refresh_btn").performClick()
        assertTrue(refreshed)

        // Back to Produce & test Tamil search ("தக்காளி" -> demo-3 Tomato)
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_categories")
        composeRule.onNodeWithTag("market_cat_produce").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_search")
        composeRule.onNodeWithTag("market_search_input").performTextInput("தக்காளி")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("demo_demo-3")
        composeRule.onNodeWithTag("listing_card_demo-3").assertIsDisplayed()

        // Open filter panel & toggle Verified farmer sellers only -> strictly excludes demo listings
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_filters")
        composeRule.onNodeWithTag("market_filter_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_filter_panel_wrapper")
        composeRule.onNodeWithTag("market_filter_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("market_filter_verified_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_empty_state")
        composeRule.onNodeWithTag("market_empty_verified_listings").assertIsDisplayed()

        // Reset filters & verify Mandi References section renders separately
        composeRule.onNodeWithTag("market_empty_clear_filters").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_mandi_references")
        composeRule.onNodeWithTag("market_mandi_reference_section").assertIsDisplayed()
        composeRule.onNodeWithTag("market_mandi_toggle_all").assertIsDisplayed()
    }

    @Test
    fun `genuine farmer listings render in their own section separately from demo listings`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dataset = DemoMarketCatalog.load(ctx, forceReload = true)
        val genuineListing = MarketplaceListing(
            id = "live_farmer_1",
            sellerId = "farmer_arul",
            sellerName = "Arul Murugan",
            sellerRating = 4.9,
            sellerVerified = true,
            category = "PRODUCE",
            title = "Organic Ponni Rice",
            priceDisplay = "₹58/kg",
            priceAmount = 58.0,
            quantity = "200 kg",
            quality = "Farm graded",
            location = "Kandiyur",
            distanceKm = 2.1,
            imageKey = "paddy_seeds",
            status = "ACTIVE",
            isDemo = false,
            contactEnabled = true
        )

        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = "en") {
                MarketplaceScreen(
                    listings = listOf(genuineListing),
                    demoListings = dataset.listings,
                    mandiRecords = dataset.mandiRecords,
                    initialCategory = "PRODUCE",
                    isLoading = false,
                    bookmarkedIds = emptySet(),
                    onTriggerRefresh = {},
                    onOpenListing = {},
                    onOpenCreateListing = {},
                    onOpenMyListings = {},
                    onOpenSaved = {},
                    onOpenFarmServices = {},
                    onToggleSave = {},
                    onOpenVoiceAssistant = {}
                )
            }
        }

        // Farmer section appears first, followed separately by Demo section
        composeRule.onNodeWithTag("market_live_section_header").assertIsDisplayed()
        composeRule.onNodeWithTag("listing_card_live_farmer_1").assertIsDisplayed()

        composeRule.onNodeWithTag("marketplace_list").performScrollToKey("market_demo_section_header")
        composeRule.onNodeWithTag("market_demo_section_header").assertIsDisplayed()
    }

    @Test
    fun `demo listing detail displays demo badge, unverified seller, and disables real calls and chats`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dataset = DemoMarketCatalog.load(ctx, forceReload = true)
        val demoTomato = dataset.listings.first { it.id == "demo-3" }
        var saveToggled = false

        composeRule.setContent {
            ThulirTheme(darkTheme = false, language = "en") {
                ListingDetailScreen(
                    listing = demoTomato,
                    saved = false,
                    onToggleSave = { saveToggled = true },
                    onOpenSellerReviews = { throw AssertionError("Demo seller reviews must be disabled") },
                    onOpenChat = { _, _, _ -> throw AssertionError("Demo chat must be disabled") },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("detail_hero_demo_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_demo_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_demo_notice").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_demo_transactions_disabled").assertIsDisplayed()
        composeRule.onNodeWithText("Tomato").assertIsDisplayed()
        composeRule.onNodeWithText("தக்காளி").assertIsDisplayed()

        // Ensure real call/chat CTAs do not exist for demo listings
        assertTrue(composeRule.onAllNodesWithText("Chat with seller").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Call").fetchSemanticsNodes().isEmpty())

        // Save button remains interactive
        composeRule.onNodeWithTag("detail_demo_save_button").performClick()
        assertTrue(saveToggled)
    }
}
