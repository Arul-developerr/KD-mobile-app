package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddCircleOutline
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Bilingual
import com.example.data.ListingDraft
import com.example.data.MarketplaceListing
import com.example.data.UserProfile
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ShimmerListingPlaceholder
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirSearchBar
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors

// --- 19 Marketplace Hub (with S2 Shimmer Loading) ---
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
    onOpenVoiceAssistant: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var search by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("NEARBY") } // NEARBY, PRICE

    val categories = listOf(
        "PRODUCE" to "Produce",
        "SEEDS" to "Seeds",
        "CATTLE" to "Cattle",
        "EQUIPMENT" to "Equipment"
    )

    val filtered = remember(listings, selectedCategory, search, sortMode) {
        val list = listings.filter {
            it.category == selectedCategory &&
                it.status == "ACTIVE" &&
                (search.isBlank() || it.title.contains(search, true) || it.location.contains(search, true))
        }
        if (sortMode == "PRICE") list.sortedBy { it.priceAmount } else list.sortedBy { it.distanceKm }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(Bilingual.pick(lang, "Marketplace", "சந்தை"), style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "My listings",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenMyListings)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("market_my_listings_btn")
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.selectedCard)
                            .clickable(onClick = onOpenCreateListing)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("market_sell_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AddCircleOutline, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Sell", style = MaterialTheme.typography.labelLarge, color = colors.forest)
                    }
                }
            }
        }

        // Segmented Category Bar matching Sheet 19
        item {
            Surface(shape = CircleShape, color = colors.card, border = BorderStroke(1.dp, colors.cardBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    categories.forEach { (key, label) ->
                        val active = selectedCategory == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) colors.selectedCard else Color.Transparent)
                                .clickable { selectedCategory = key }
                                .padding(vertical = 9.dp)
                                .testTag("market_cat_${key.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) colors.forest else colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item {
            ThulirSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = "Search ${selectedCategory.lowercase()}",
                onMicClick = onOpenVoiceAssistant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThulirBadgeChip("Nearby", sortMode == "NEARBY", { sortMode = "NEARBY" })
                ThulirBadgeChip("Price", sortMode == "PRICE", { sortMode = "PRICE" })
                ThulirBadgeChip("Refresh", false, onTriggerRefresh)
                if (selectedCategory == "EQUIPMENT") {
                    ThulirBadgeChip("Rentals & Labour", false, onOpenFarmServices)
                }
            }
        }

        if (isLoading) {
            item {
                Text("Finding nearby listings...", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
            items(2) {
                ShimmerListingPlaceholder()
            }
        } else {
            items(filtered, key = { it.id }) { listing ->
                val saved = listing.id in bookmarkedIds
                ThulirCard(
                    onClick = { onOpenListing(listing.id) },
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listing_card_${listing.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            PhotoAsset(listing.imageKey, listing.title, Modifier.fillMaxSize())
                            Surface(
                                shape = CircleShape,
                                color = CanvasWhite.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.LocationOn, null, tint = ForestGreen, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${listing.distanceKm} km", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1D211B))
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = CanvasWhite.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clickable { onToggleSave(listing) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(if (saved) "Saved" else "Save", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1D211B))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(listing.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(listing.priceDisplay, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${listing.quantity} · ${listing.quality}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            if (listing.sellerVerified) VerifiedPill()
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
    val colors = LocalThulirColors.current
    val context = LocalContext.current

    val screenTitle = when (listing.category) {
        "SEEDS" -> "Seed detail"
        "CATTLE" -> "Cattle detail"
        "EQUIPMENT" -> "Equipment detail"
        else -> "Produce detail"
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
        ThulirTopBar(
            title = screenTitle,
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSave)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        null,
                        tint = colors.forest,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (saved) "Saved" else "Save", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                PhotoAsset(listing.imageKey, listing.title, Modifier.fillMaxSize())
                Surface(
                    shape = CircleShape,
                    color = CanvasWhite.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (listing.category == "CATTLE") {
                            Icon(Icons.Rounded.Videocam, null, tint = ForestGreen, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Video", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1D211B))
                        } else {
                            Text("1 / 4", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1D211B))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(listing.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                VerifiedPill("Available")
            }

            Text(
                listing.priceDisplay,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp),
                color = colors.forest
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("${listing.location} · ${listing.distanceKm} km away", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }

            // Specifications Table Card
            ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    specRows.forEachIndexed { idx, (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            Text(value, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        }
                        if (idx < specRows.lastIndex) {
                            HorizontalDivider(color = colors.cardBorder)
                        }
                    }
                }
            }

            // Seller Row (taps to Reviews 30a)
            ThulirCard(
                onClick = { onOpenSellerReviews(listing.sellerName) },
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhotoAsset("avatar_kumar", listing.sellerName, Modifier.size(44.dp).clip(CircleShape))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(listing.sellerName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = HarvestYellow, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${listing.sellerRating} · Seller", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }
                    if (listing.sellerVerified) VerifiedPill()
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThulirOutlinedPillButton(
                text = "Call",
                icon = Icons.Rounded.Call,
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919842144210")))
                },
                modifier = Modifier.weight(1f),
                testTag = "listing_call_button"
            )
            ThulirPrimaryPillButton(
                text = "Chat",
                icon = Icons.Rounded.ChatBubbleOutline,
                onClick = { onOpenChat("chat_listing_${listing.id}", listing.sellerName, "Verified Seller") },
                modifier = Modifier.weight(1f),
                testTag = "listing_chat_button"
            )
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
                Text(
                    "+ New",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.forest,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onNewListing)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(shape = CircleShape, color = colors.card, border = BorderStroke(1.dp, colors.cardBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                        listOf(
                            "ACTIVE" to "Active · ${activeListings.size}",
                            "SOLD" to "Sold · ${soldListings.size}",
                            "DRAFTS" to "Drafts · ${drafts.size}"
                        ).forEach { (key, label) ->
                            val selected = selectedTab == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.selectedCard else Color.Transparent)
                                    .clickable { selectedTab = key }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) colors.forest else colors.textSecondary
                                )
                            }
                        }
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
