package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Bilingual
import com.example.data.ListingDraft
import com.example.data.MarketplaceListing
import com.example.data.UserProfile
import com.example.ui.components.OrganicBottomWaveShape
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ShimmerListingPlaceholder
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirLimeFilterChip
import com.example.ui.components.ThulirOutlinedDropdownChip
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirSearchBar
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal

// --- 19 Marketplace Hub (Reference 1 Screen 3 + S2 Shimmer Loading) ---
@Composable
fun MarketplaceScreen(
    listings: List<MarketplaceListing>,
    initialCategory: String,
    isLoading: Boolean,
    bookmarkedIds: Set<String>,
    onTriggerRefresh: () -> Unit,
    onOpenListing: (String) -> Unit,
    onOpenCreateListing: () -> Unit,
    onOpenMyListings: () -> Unit,
    onOpenFarmServices: () -> Unit,
    onToggleSave: (MarketplaceListing) -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    bottomDockPadding: Dp = 0.dp
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var search by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("NEARBY") } // NEARBY, PRICE
    var verifiedOnly by remember { mutableStateOf(false) }

    val categories = listOf(
        "PRODUCE" to Bilingual.pick(lang, "Produce", "விளைபொருள்"),
        "SEEDS" to Bilingual.pick(lang, "Seeds", "விதைகள்"),
        "CATTLE" to Bilingual.pick(lang, "Cattle", "கால்நடை"),
        "EQUIPMENT" to Bilingual.pick(lang, "Equipment", "இயந்திரம்")
    )

    val filtered = remember(listings, selectedCategory, search, sortMode, verifiedOnly) {
        val list = listings.filter {
            it.category == selectedCategory &&
                it.status == "ACTIVE" &&
                (!verifiedOnly || it.sellerVerified) &&
                (search.isBlank() || it.title.contains(search, true) || it.location.contains(search, true))
        }
        if (sortMode == "PRICE") list.sortedBy { it.priceAmount } else list.sortedBy { it.distanceKm }
    }

    val headerWaveShape = remember { OrganicBottomWaveShape(waveDepthDp = 22.dp) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface),
        contentPadding = PaddingValues(bottom = bottomDockPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Deep Green Organic Wave Header matching Reference 1 Screen 3
        item(key = "market_hero_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(headerWaveShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DeepGreen, Color(0xFF105B35))
                        )
                    )
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 34.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Bilingual.pick(lang, "Market", "சந்தை"),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = CanvasWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Outlined translucent "My listings" pill
                        Surface(
                            shape = CircleShape,
                            color = CanvasWhite.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, CanvasWhite.copy(alpha = 0.52f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .thulirPressScale(onClick = onOpenMyListings)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("market_my_listings_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Layers,
                                    contentDescription = null,
                                    tint = CanvasWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = Bilingual.pick(lang, "My listings", "என் பதிவுகள்"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CanvasWhite,
                                    maxLines = 1
                                )
                            }
                        }

                        // Fresh Lime "+ Sell" primary CTA pill
                        Surface(
                            shape = CircleShape,
                            color = FreshLime,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .thulirPressScale(onClick = onOpenCreateListing)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("market_sell_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = TextCharcoal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = Bilingual.pick(lang, "Sell", "விற்க"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = TextCharcoal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Rounded Search Pill
        item(key = "market_search") {
            ThulirSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = Bilingual.pick(
                    lang,
                    "Search produce, seeds, cattle...",
                    "விளைபொருள், விதை, கால்நடை தேடு..."
                ),
                onMicClick = onOpenVoiceAssistant,
                modifier = Modifier.padding(horizontal = 18.dp),
                testTag = "market_search_input"
            )
        }

        // 3. Category Pills (Fresh Lime Active Pill)
        item(key = "market_categories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                categories.forEach { (key, label) ->
                    ThulirLimeFilterChip(
                        text = label,
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        testTag = "market_cat_${key.lowercase()}"
                    )
                }
            }
        }

        // 4. Filter Controls Row (Nearby ⌄, Price ⌄, Filters ⌄, Refresh)
        item(key = "market_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThulirOutlinedDropdownChip(
                    text = Bilingual.pick(lang, "Nearby", "அருகில்"),
                    leadingIcon = Icons.Outlined.LocationOn,
                    selected = sortMode == "NEARBY",
                    onClick = { sortMode = "NEARBY" },
                    testTag = "market_sort_nearby"
                )
                ThulirOutlinedDropdownChip(
                    text = Bilingual.pick(lang, "Price", "விலை"),
                    leadingIcon = Icons.AutoMirrored.Outlined.TrendingUp,
                    selected = sortMode == "PRICE",
                    onClick = { sortMode = "PRICE" },
                    testTag = "market_sort_price"
                )
                ThulirOutlinedDropdownChip(
                    text = if (verifiedOnly) Bilingual.pick(lang, "Verified", "சரிபார்க்கப்பட்டது")
                    else Bilingual.pick(lang, "Filters", "வடிகட்டி"),
                    leadingIcon = Icons.Outlined.Tune,
                    selected = verifiedOnly,
                    onClick = { verifiedOnly = !verifiedOnly },
                    testTag = "market_filter_verified"
                )
                ThulirOutlinedDropdownChip(
                    text = Bilingual.pick(lang, "Refresh", "புதுப்பி"),
                    leadingIcon = Icons.Rounded.Refresh,
                    selected = false,
                    showChevron = false,
                    onClick = onTriggerRefresh,
                    testTag = "market_refresh_btn"
                )
                if (selectedCategory == "EQUIPMENT") {
                    ThulirOutlinedDropdownChip(
                        text = Bilingual.pick(lang, "Rentals & Labour", "வாடகை & கூலி"),
                        leadingIcon = Icons.Outlined.Layers,
                        selected = false,
                        showChevron = false,
                        onClick = onOpenFarmServices,
                        testTag = "market_rentals_btn"
                    )
                }
            }
        }

        // 5. Shimmer Loading or Edge-to-Edge Listing Cards
        if (isLoading) {
            item {
                Text(
                    text = Bilingual.pick(lang, "Finding nearby listings...", "அருகிலுள்ள பதிவுகளைத் தேடுகிறது..."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            items(2) {
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    ShimmerListingPlaceholder()
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                ThulirElevatedCard(
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = Bilingual.pick(lang, "No matching listings", "பொருத்தமான பதிவுகள் இல்லை"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "Try clearing your search or post your own harvest directly.",
                                "தேடலை அழித்துப் பார்க்கவும் அல்லது உங்கள் விளைபொருளைப் பதிவிடவும்."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        ThulirPrimaryPillButton(
                            text = Bilingual.pick(lang, "Post listing", "பதிவு செய்"),
                            icon = Icons.Rounded.Add,
                            onClick = onOpenCreateListing
                        )
                    }
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, item -> item.id }) { idx, listing ->
                val saved = listing.id in bookmarkedIds
                StaggeredEntrance(index = idx) {
                    ThulirElevatedCard(
                        onClick = { onOpenListing(listing.id) },
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .testTag("listing_card_${listing.id}")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Edge-to-edge top photographic hero with dark translucent badges
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                PhotoAsset(
                                    imageKey = listing.imageKey,
                                    contentDescription = listing.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Subtle top scrim so badges always stay legible
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .align(Alignment.TopCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x55000000), Color.Transparent)
                                            )
                                        )
                                )
                                // Dark translucent distance pill (top-left)
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xB3161E18),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            tint = CanvasWhite,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${listing.distanceKm} km",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = CanvasWhite
                                        )
                                    }
                                }

                                // Translucent dark rounded-square bookmark button (top-right, 48dp accessible hit area)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onToggleSave(listing) }
                                        .testTag("listing_save_${listing.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xB3161E18),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = if (saved) "Saved" else "Save listing",
                                                tint = if (saved) FreshLime else CanvasWhite,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Clean typography footer matching Reference 1 Screen 3
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = listing.title,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = listing.priceDisplay,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = colors.forest,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (listing.quality.isNotBlank()) "${listing.quantity} · ${listing.quality}" else listing.quantity,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (listing.sellerVerified) {
                                        Spacer(Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = colors.forest,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = Bilingual.verified(lang),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 20 Produce Detail / 21 Seed Detail / 22 Cattle Detail ---
@Composable
fun ListingDetailScreen(
    listing: MarketplaceListing,
    saved: Boolean,
    onToggleSave: () -> Unit,
    onOpenSellerReviews: (String) -> Unit,
    onOpenChat: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    var desiredUnits by remember { mutableIntStateOf(1) }

    val screenTitle = when (listing.category) {
        "SEEDS" -> Bilingual.pick(lang, "Seed detail", "விதை விவரம்")
        "CATTLE" -> Bilingual.pick(lang, "Cattle detail", "கால்நடை விவரம்")
        "EQUIPMENT" -> Bilingual.pick(lang, "Equipment detail", "இயந்திர விவரம்")
        else -> Bilingual.pick(lang, "Produce detail", "விளைபொருள் விவரம்")
    }

    val specRows: List<Pair<String, String>> = when (listing.category) {
        "SEEDS" -> listOf(
            "Variety" to "ADT 43",
            "Crop duration" to "110 days",
            "Seller-reported yield" to "2.1 t / acre",
            "Available" to listing.quantity
        )
        "CATTLE" -> listOf(
            "Breed · age" to listing.quantity,
            "Milk per day" to listing.quality,
            "Health record" to "Vet certificate verified",
            "Vaccination" to "Updated 12 Jun"
        )
        else -> listOf(
            "Quantity" to listing.quantity,
            "Quality" to listing.quality,
            "Harvested" to "This morning",
            "Collection" to "Farm pickup"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Full-bleed hero image with floating Back & Bookmark pills
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
            ) {
                PhotoAsset(
                    imageKey = listing.imageKey,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x88061F12), Color.Transparent)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xA6161E18),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("top_bar_back")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = CanvasWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xA6161E18),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleSave)
                            .testTag("listing_detail_save")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (saved) "Saved" else "Save",
                                tint = if (saved) FreshLime else CanvasWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xB3161E18),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 32.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (listing.category == "CATTLE") {
                            Icon(Icons.Rounded.Videocam, null, tint = FreshLime, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Video", style = MaterialTheme.typography.labelSmall, color = CanvasWhite)
                        } else {
                            Text("1 / 4", style = MaterialTheme.typography.labelSmall, color = CanvasWhite)
                        }
                    }
                }
            }

            // Curved sheet-style detail content overlapping hero edge
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.warmSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-22).dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = screenTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = colors.forest
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        VerifiedPill("Available")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = listing.priceDisplay,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.forest
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, null, tint = colors.forest, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${listing.location} · ${listing.distanceKm} km",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Optional quantity estimator for Produce & Seeds
                    if (listing.category == "PRODUCE" || listing.category == "SEEDS") {
                        ThulirElevatedCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = Bilingual.pick(lang, "Order quantity", "தேவையான அளவு"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textSecondary
                                    )
                                    Text(
                                        text = "Est. ₹${(listing.priceAmount * desiredUnits).toInt()}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.forest
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (desiredUnits > 1) desiredUnits-- },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(colors.warmSurface)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = colors.textPrimary)
                                    }
                                    Text(
                                        text = "$desiredUnits",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                    IconButton(
                                        onClick = { if (desiredUnits < 50) desiredUnits++ },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(FreshLime)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = TextCharcoal)
                                    }
                                }
                            }
                        }
                    }

                    // Specifications Card
                    ThulirElevatedCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            specRows.forEachIndexed { idx, (label, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                    Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                }
                                if (idx < specRows.lastIndex) {
                                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }

                    if (listing.description.isNotBlank()) {
                        ThulirElevatedCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = Bilingual.pick(lang, "Seller notes", "விற்பனையாளர் குறிப்பு"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = listing.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }

                    // Seller Row (taps to Reviews 30a)
                    ThulirElevatedCard(
                        onClick = { onOpenSellerReviews(listing.sellerName) },
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PhotoAsset("avatar_kumar", listing.sellerName, Modifier.size(46.dp).clip(CircleShape))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(listing.sellerName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = HarvestYellow, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${listing.sellerRating} · Seller", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                            }
                            if (listing.sellerVerified) VerifiedPill()
                        }
                    }
                }
            }
        }

        // Sticky elevated Call / Chat CTA bar
        Surface(
            color = colors.card,
            shadowElevation = 10.dp,
            border = BorderStroke(0.8.dp, colors.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThulirOutlinedPillButton(
                    text = Bilingual.pick(lang, "Call", "அழை"),
                    icon = Icons.Rounded.Call,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919842144210")))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "listing_call_button"
                )
                ThulirPrimaryPillButton(
                    text = Bilingual.pick(lang, "Chat", "அரட்டை"),
                    icon = Icons.Rounded.ChatBubbleOutline,
                    onClick = { onOpenChat("chat_listing_${listing.id}", listing.sellerName, "Verified Seller") },
                    modifier = Modifier.weight(1f),
                    testTag = "listing_chat_button"
                )
            }
        }
    }
}

// --- 23a–23c New Listing Wizard + S4 Error Draft Recovery + S5 Success ---
@Composable
fun CreateListingWizardScreen(
    profile: UserProfile,
    initialDraft: ListingDraft?,
    onSaveDraft: (ListingDraft) -> Unit,
    onPublish: (MarketplaceListing, String?, onSuccess: (String) -> Unit, onFailure: () -> Unit) -> Unit,
    onOpenListing: (String) -> Unit,
    onOpenMyListings: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalThulirColors.current
    var step by remember { mutableIntStateOf(if (initialDraft != null) 2 else 1) }
    BackHandler { if (step > 1) step-- else onBack() }
    var category by remember { mutableStateOf(initialDraft?.category ?: "PRODUCE") }
    var title by remember { mutableStateOf(initialDraft?.title?.ifBlank { "Fresh tomatoes" } ?: "Fresh tomatoes") }
    var quantity by remember { mutableStateOf(initialDraft?.quantity?.ifBlank { "120 kg" } ?: "120 kg") }
    var quality by remember { mutableStateOf(initialDraft?.quality?.ifBlank { "Grade A" } ?: "Grade A") }
    var description by remember { mutableStateOf(initialDraft?.description?.ifBlank { "Picked this morning. Available for pickup at my farm." } ?: "Picked this morning. Available for pickup at my farm.") }
    var priceInput by remember { mutableStateOf(initialDraft?.price?.ifBlank { "28" } ?: "28") }
    var location by remember { mutableStateOf(initialDraft?.location?.ifBlank { "${profile.village}, ${profile.district}" } ?: "${profile.village}, ${profile.district}") }
    var pickedPhotoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Result screens: null = editing, "SUCCESS" = S5, "ERROR" = S4
    var submitOutcome by remember { mutableStateOf<String?>(null) }
    var publishedId by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris ->
        if (uris.isNotEmpty()) pickedPhotoUris = uris
    }

    val imageKeyForCategory = when (category) {
        "SEEDS" -> "paddy_seeds"
        "CATTLE" -> "dairy_cow"
        "EQUIPMENT" -> "tractor"
        else -> "tomatoes"
    }

    fun buildListing(): MarketplaceListing {
        val numeric = priceInput.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 28.0
        val unitSuffix = when (category) {
            "SEEDS" -> "/ 5 kg"
            "CATTLE" -> ""
            "EQUIPMENT" -> "/ hr"
            else -> "/kg"
        }
        return MarketplaceListing(
            sellerName = profile.fullName,
            sellerRating = 4.8,
            sellerVerified = profile.verified,
            category = category,
            title = title.ifBlank { "Fresh tomatoes" },
            priceDisplay = "₹${priceInput.ifBlank { "28" }}$unitSuffix",
            priceAmount = numeric,
            quantity = quantity.ifBlank { "120 kg" },
            quality = quality.ifBlank { "Grade A" },
            location = location.ifBlank { "Kandiyur, Thanjavur" },
            distanceKm = 1.2,
            description = description,
            imageKey = imageKeyForCategory
        )
    }

    // S5 Success - Listing Published
    if (submitOutcome == "SUCCESS") {
        val published = buildListing()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.warmSurface)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(36.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colors.limeSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, null, tint = colors.forest, modifier = Modifier.size(38.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("Listing published", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Buyers can now find your ${published.title.lowercase()} and message you directly.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    PhotoAsset(published.imageKey, published.title, Modifier.fillMaxWidth().height(148.dp).clip(RoundedCornerShape(16.dp)))
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(published.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(published.priceDisplay, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    }
                    Text("${published.quantity} · ${published.quality}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                }
            }
            Spacer(Modifier.weight(1f))
            ThulirPrimaryPillButton(
                text = "View listing",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = { onOpenListing(publishedId) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "success_view_listing"
            )
            Spacer(Modifier.height(10.dp))
            ThulirOutlinedPillButton(
                text = "Manage listings",
                onClick = onOpenMyListings,
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    // S4 Error - Recover a draft
    if (submitOutcome == "ERROR") {
        val draftPreview = buildListing()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.warmSurface)
                .navigationBarsPadding()
        ) {
            ThulirTopBar(title = "New listing", onBack = { submitOutcome = null })
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(shape = RoundedCornerShape(16.dp), color = colors.errorSoft, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = colors.error)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Listing not published", style = MaterialTheme.typography.titleSmall, color = colors.error)
                            Text("The connection dropped. Your draft is safe.", style = MaterialTheme.typography.bodyMedium, color = colors.error)
                        }
                    }
                }
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        PhotoAsset(draftPreview.imageKey, draftPreview.title, Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)))
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(draftPreview.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(draftPreview.priceDisplay, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        }
                        Text("${draftPreview.quantity} · ${draftPreview.quality}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                }
                Text("Check your connection and try again. This won't create a second listing.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ThulirPrimaryPillButton(
                    text = "Try again",
                    icon = Icons.Rounded.Refresh,
                    onClick = {
                        onPublish(
                            draftPreview,
                            initialDraft?.id,
                            { newId -> publishedId = newId; submitOutcome = "SUCCESS" },
                            { submitOutcome = "ERROR" }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                ThulirOutlinedPillButton(
                    text = "Go to drafts",
                    onClick = onOpenMyListings,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    // Steps 1, 2, 3
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        ThulirTopBar(
            title = "New listing",
            onBack = { if (step > 1) step-- else onBack() },
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            onSaveDraft(
                                ListingDraft(
                                    id = initialDraft?.id.orEmpty(),
                                    category = category,
                                    title = title,
                                    quantity = quantity,
                                    quality = quality,
                                    price = priceInput,
                                    location = location,
                                    description = description,
                                    photoCount = pickedPhotoUris.size.coerceAtLeast(2)
                                )
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("listing_save_draft"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Save, null, tint = colors.forest, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save draft", style = MaterialTheme.typography.labelLarge, color = colors.forest)
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            val pct = when (step) {
                1 -> 33
                2 -> 67
                else -> 100
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("STEP $step OF 3", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Text("$pct%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { pct / 100f },
                color = colors.forest,
                trackColor = colors.cardBorder,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
            )
            Spacer(Modifier.height(20.dp))

            when (step) {
                1 -> {
                    Text("What are you selling?", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Choose one category for your listing.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    Spacer(Modifier.height(16.dp))

                    val options = listOf(
                        Triple("PRODUCE", "Produce", "Crops, fruit & vegetables" to "tomatoes"),
                        Triple("SEEDS", "Seeds", "Seeds & saplings" to "paddy_seeds"),
                        Triple("CATTLE", "Cattle", "Cows, goats & more" to "dairy_cow"),
                        Triple("EQUIPMENT", "Equipment", "Tools & machinery" to "tractor")
                    )
                    options.forEach { (key, label, pair) ->
                        val active = category == key
                        ThulirCard(
                            selected = active,
                            onClick = { category = key },
                            cornerRadius = 20.dp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                PhotoAsset(pair.second, label, Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)))
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(label, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    Text(pair.first, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                                Icon(
                                    if (active) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                    null,
                                    tint = if (active) colors.forest else colors.cardBorder
                                )
                            }
                        }
                    }
                }

                2 -> {
                    Text("Show your ${category.lowercase()}", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    Spacer(Modifier.height(12.dp))
                    Text("Photos · ${pickedPhotoUris.size.coerceAtLeast(2)} of 6", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (pickedPhotoUris.isEmpty()) {
                            PhotoAsset(imageKeyForCategory, null, Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)))
                            PhotoAsset("vegetables", null, Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)))
                        } else {
                            pickedPhotoUris.take(2).forEach { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Selected photo",
                                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(16.dp))
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.selectedCard)
                                .border(1.dp, colors.forest, RoundedCornerShape(16.dp))
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("listing_add_photo"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.AddPhotoAlternate, null, tint = colors.forest)
                                Text("Add photo", style = MaterialTheme.typography.labelSmall, color = colors.forest)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Crop / Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("listing_title_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("Quantity") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = quality,
                            onValueChange = { quality = it },
                            label = { Text("Quality") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> {
                    Text("Set your price", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Expected price (₹)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("listing_price_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Pickup location") },
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, null, tint = colors.forest) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(18.dp))
                    Text("Listing preview", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    val preview = buildListing()
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            PhotoAsset(preview.imageKey, preview.title, Modifier.fillMaxWidth().height(136.dp).clip(RoundedCornerShape(16.dp)))
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(preview.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Text(preview.priceDisplay, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            }
                            Text("${preview.quantity} · ${preview.quality}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Buyers can chat with you. Your phone number stays private until you share it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            if (step < 3) {
                ThulirPrimaryPillButton(
                    text = "Continue",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { step++ },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "listing_wizard_continue"
                )
            } else {
                ThulirPrimaryPillButton(
                    text = "Publish listing",
                    icon = Icons.Rounded.Publish,
                    onClick = {
                        onPublish(
                            buildListing(),
                            initialDraft?.id,
                            { newId -> publishedId = newId; submitOutcome = "SUCCESS" },
                            { submitOutcome = "ERROR" }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "listing_publish_button"
                )
            }
        }
    }
}

// --- 24 My Listings ---
@Composable
fun MyListingsScreen(
    myListings: List<MarketplaceListing>,
    drafts: List<ListingDraft>,
    onNewListing: () -> Unit,
    onResumeDraft: (ListingDraft) -> Unit,
    onMarkSold: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    var selectedTab by remember { mutableStateOf("ACTIVE") }

    val activeListings = myListings.filter { it.status == "ACTIVE" }
    val soldListings = myListings.filter { it.status == "SOLD" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = "My listings",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = FreshLime,
                    modifier = Modifier
                        .clip(CircleShape)
                        .thulirPressScale(onClick = onNewListing)
                        .defaultMinSize(minHeight = 40.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = TextCharcoal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "New",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextCharcoal
                        )
                    }
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "ACTIVE" to "Active · ${activeListings.size}",
                        "SOLD" to "Sold · ${soldListings.size}",
                        "DRAFTS" to "Drafts · ${drafts.size}"
                    ).forEach { (key, label) ->
                        ThulirLimeFilterChip(
                            text = label,
                            selected = selectedTab == key,
                            onClick = { selectedTab = key }
                        )
                    }
                }
            }

            if (selectedTab == "DRAFTS") {
                items(drafts, key = { it.id }) { draft ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.harvestSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResumeDraft(draft) }
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Edit, null, tint = colors.harvestText)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(draft.title.ifBlank { "Unfinished draft" }, style = MaterialTheme.typography.titleSmall, color = colors.harvestText)
                                Text("${draft.category} · Tap to finish publishing", style = MaterialTheme.typography.bodyMedium, color = colors.harvestText)
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = colors.harvestText)
                        }
                    }
                }
            } else {
                val display = if (selectedTab == "ACTIVE") activeListings else soldListings
                if (display.isEmpty()) {
                    item {
                        ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No ${selectedTab.lowercase()} listings yet", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                Text("Post your produce, seeds, or cattle directly to local buyers.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(14.dp))
                                ThulirPrimaryPillButton("Create listing", onNewListing)
                            }
                        }
                    }
                } else {
                    items(display, key = { it.id }) { item ->
                        ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PhotoAsset(item.imageKey, item.title, Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)))
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                        Text("${item.priceDisplay} · ${item.quantity}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                        Text("${item.viewsCount} views · ${item.enquiriesCount} enquiries", style = MaterialTheme.typography.labelSmall, color = colors.forest)
                                    }
                                }
                                if (item.status == "ACTIVE") {
                                    Spacer(Modifier.height(12.dp))
                                    HorizontalDivider(color = colors.cardBorder)
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Edit, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Active", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { onMarkSold(item.id) }
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Mark as sold", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (drafts.isNotEmpty() && selectedTab != "DRAFTS") {
                item {
                    val firstDraft = drafts.first()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.harvestSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResumeDraft(firstDraft) }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Edit, null, tint = colors.harvestText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${drafts.size} unfinished draft", style = MaterialTheme.typography.titleSmall, color = colors.harvestText)
                                Text("${firstDraft.title.ifBlank { "Samba paddy" }} · saved today", style = MaterialTheme.typography.bodyMedium, color = colors.harvestText)
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = colors.harvestText)
                        }
                    }
                }
            }
        }
    }
}
