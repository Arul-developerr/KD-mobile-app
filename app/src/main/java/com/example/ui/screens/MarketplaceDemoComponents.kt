package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.DemoMandiRecord
import com.example.data.MarketplaceListing
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirLimeFilterChip
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.FreshLime
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors

@Composable
internal fun MarketplaceListingCard(
    listing: MarketplaceListing,
    saved: Boolean,
    onOpenListing: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val primaryTitle = listing.displayTitle(lang)
    val secondaryTitle = listing.secondaryTitle(lang)

    ThulirElevatedCard(
        onClick = onOpenListing,
        cornerRadius = 24.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("listing_card_${listing.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Edge-to-edge top high-resolution agricultural hero photograph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                PhotoAsset(
                    imageKey = listing.imageKey,
                    contentDescription = primaryTitle,
                    modifier = Modifier.fillMaxSize()
                )
                // Top scrim for crisp badge contrast
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x66000000), Color.Transparent)
                            )
                        )
                )
                // Bottom scrim when demo badge is displayed over hero photo
                if (listing.isDemo) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0x66000000))
                                )
                            )
                    )
                }

                // Distance pill (top-left)
                Surface(
                    shape = CircleShape,
                    color = Color(0xB8161E18),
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

                // Bookmark button (top-right, 48dp accessible hit area)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleSave)
                        .testTag("listing_save_${listing.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xB8161E18),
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

                // Clear Demo Listing badge on every simulated listing (never marked verified)
                if (listing.isDemo) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF7E5B7),
                        border = BorderStroke(1.dp, Color(0xFFD6A844)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .testTag("demo_badge_${listing.id}")
                    ) {
                        Text(
                            text = Bilingual.pick(lang, "Demo listing", "மாதிரி பதிவு"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.2.sp
                            ),
                            color = Color(0xFF4A3100),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Product typography footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = primaryTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!secondaryTitle.isNullOrBlank()) {
                            Text(
                                text = secondaryTitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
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

                // Quantity & Location row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = listOf(listing.quantity, listing.location)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (listing.retailRange.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = listing.retailRange,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }

                // Seller name & verification/demo status row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = listing.sellerName.ifBlank { Bilingual.pick(lang, "Farmer", "விவசாயி") },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (listing.isDemo) {
                        Text(
                            text = Bilingual.pick(lang, "Simulated · Not verified", "மாதிரி · சரிபார்க்கப்படவில்லை"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    } else if (listing.sellerVerified) {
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

@Composable
internal fun MarketplaceSectionHeader(
    title: String,
    subtitle: String,
    countLabel: String,
    isDemoSection: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        Spacer(Modifier.width(10.dp))
        Surface(
            shape = CircleShape,
            color = if (isDemoSection) colors.harvestSoft else colors.limeSoft
        ) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isDemoSection) colors.harvestText else colors.forest,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
internal fun MarketplaceDemoStatusBanner(
    hasFarmerListings: Boolean,
    demoCountInCategory: Int,
    onPostListing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.harvestSoft,
        border = BorderStroke(1.dp, Color(0xFFE3C884)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .testTag("market_demo_mode_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colors.harvestText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (hasFarmerListings) {
                        Bilingual.pick(
                            lang,
                            "Demo Mode active · $demoCountInCategory sample items shown separately",
                            "மாதிரி பயன்முறை · $demoCountInCategory மாதிரி பொருட்கள் தனியாகக் காட்டப்படுகின்றன"
                        )
                    } else {
                        Bilingual.pick(
                            lang,
                            "Demo Mode · No live farmer listings yet",
                            "மாதிரி பயன்முறை · நேரடி விவசாயி பதிவுகள் இன்னும் இல்லை"
                        )
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.harvestText,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = Bilingual.pick(
                    lang,
                    "Browsing supplied demo dataset. Simulated sellers are unverified and real calls or transactions are disabled. Real farmer listings appear in their own section above when published.",
                    "வழங்கப்பட்ட மாதிரி தரவுத்தொகுப்பு காட்டப்படுகிறது. மாதிரி விற்பனையாளர்கள் சரிபார்க்கப்படாதவர்கள்; நேரடி அழைப்பு மற்றும் பரிவர்த்தனைகள் முடக்கப்பட்டுள்ளன."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.harvestText.copy(alpha = 0.9f)
            )
            if (!hasFarmerListings) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.card)
                        .clickable(onClick = onPostListing)
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Bilingual.pick(lang, "Post a genuine farmer listing", "உண்மையான விவசாயி பதிவை இடுங்கள்"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
                }
            }
        }
    }
}

@Composable
internal fun MarketplaceFilterPanel(
    sourceFilter: String,
    onSourceFilterChange: (String) -> Unit,
    selectedLocation: String,
    availableLocations: List<String>,
    onLocationChange: (String) -> Unit,
    maxDistanceKm: Double?,
    onMaxDistanceChange: (Double?) -> Unit,
    verifiedOnly: Boolean,
    onVerifiedOnlyChange: (Boolean) -> Unit,
    savedOnly: Boolean,
    onSavedOnlyChange: (Boolean) -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    ThulirElevatedCard(
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .testTag("market_filter_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Bilingual.pick(lang, "Filter listings", "பதிவுகளை வடிகட்டுக"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary
                )
                Text(
                    text = Bilingual.pick(lang, "Reset", "மீட்டமை"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.forest,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onResetAll)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("market_filter_reset")
                )
            }

            // Listing source filter (All / Farmer / Demo)
            Text(
                text = Bilingual.pick(lang, "Listing source", "பதிவு வகை"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to Bilingual.pick(lang, "All", "அனைத்தும்"),
                    "LIVE" to Bilingual.pick(lang, "Farmer listings", "விவசாயி பதிவுகள்"),
                    "DEMO" to Bilingual.pick(lang, "Demo only", "மாதிரி மட்டும்")
                ).forEach { (key, label) ->
                    ThulirLimeFilterChip(
                        text = label,
                        selected = sourceFilter == key,
                        onClick = { onSourceFilterChange(key) },
                        testTag = "market_source_${key.lowercase()}"
                    )
                }
            }

            // Location chips
            Text(
                text = Bilingual.pick(lang, "Location", "இடம்"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThulirLimeFilterChip(
                    text = Bilingual.pick(lang, "All locations", "அனைத்து இடங்கள்"),
                    selected = selectedLocation == "ALL",
                    onClick = { onLocationChange("ALL") },
                    testTag = "market_loc_all"
                )
                availableLocations.forEach { loc ->
                    ThulirLimeFilterChip(
                        text = loc,
                        selected = selectedLocation == loc,
                        onClick = { onLocationChange(loc) },
                        testTag = "market_loc_${loc.lowercase().replace(" ", "_")}"
                    )
                }
            }

            // Max distance chips
            Text(
                text = Bilingual.pick(lang, "Distance", "தூரம்"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    null to Bilingual.pick(lang, "Any distance", "எந்த தூரமும்"),
                    5.0 to "≤ 5 km",
                    10.0 to "≤ 10 km"
                ).forEach { (limit, label) ->
                    ThulirLimeFilterChip(
                        text = label,
                        selected = maxDistanceKm == limit,
                        onClick = { onMaxDistanceChange(limit) },
                        testTag = "market_dist_${limit?.toInt() ?: "any"}"
                    )
                }
            }

            HorizontalDivider(color = colors.cardBorder)

            // Saved only toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Bilingual.pick(lang, "Saved products only", "சேமித்தவை மட்டும்"),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
                Switch(
                    checked = savedOnly,
                    onCheckedChange = onSavedOnlyChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.forest),
                    modifier = Modifier.testTag("market_filter_saved_switch")
                )
            }

            // Verified sellers only toggle (explicitly excludes demo listings)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Bilingual.pick(lang, "Verified farmer sellers only", "சரிபார்க்கப்பட்ட விவசாயிகள் மட்டும்"),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = Bilingual.pick(lang, "Excludes simulated demo listings", "மாதிரி பதிவுகளைத் தவிர்க்கும்"),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
                Switch(
                    checked = verifiedOnly,
                    onCheckedChange = onVerifiedOnlyChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.forest),
                    modifier = Modifier.testTag("market_filter_verified_switch")
                )
            }
        }
    }
}

@Composable
internal fun MarketplaceMandiReferenceSection(
    records: List<DemoMandiRecord>,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current

    if (records.isEmpty()) return

    val visibleRecords = if (expanded) records else records.take(6)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .testTag("market_mandi_reference_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        ThulirCard(
            cornerRadius = 22.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = colors.forest,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "DATED MANDI PRICE REFERENCES",
                                "தேதியிடப்பட்ட சந்தை விலை குறிப்புகள்"
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = colors.forest
                        )
                    }
                    Surface(shape = CircleShape, color = colors.limeSoft) {
                        Text(
                            text = "${records.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.forest,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = Bilingual.pick(
                        lang,
                        "Nagapattinam Uzhavar Sandhai · Dated public market references (not active seller lots). Tap any row to open the published source.",
                        "நாகப்பட்டினம் உழவர் சந்தை · தேதியிடப்பட்ட பொது சந்தை விலை குறிப்புகள் (விற்பனையாளர் பதிவுகள் அல்ல). ஆதாரத்தைப் பார்க்க வரிசையைத் தட்டவும்."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                HorizontalDivider(color = colors.cardBorder)

                visibleRecords.forEachIndexed { idx, rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { openOfficialPortal(context, rec.source, lang) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("mandi_ref_row_${rec.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.displayCommodity(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${rec.variety} · ${rec.date}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = rec.modalPriceDisplay(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.forest
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open source",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    if (idx < visibleRecords.lastIndex) {
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.6f))
                    }
                }

                if (records.size > 6) {
                    Surface(
                        shape = CircleShape,
                        color = colors.warmSurface,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .clickable(onClick = onToggleExpanded)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("market_mandi_toggle_all")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (expanded) {
                                    Bilingual.pick(lang, "Show fewer mandi rates", "குறைவாகக் காட்டு")
                                } else {
                                    Bilingual.pick(
                                        lang,
                                        "Show all ${records.size} dated mandi rates",
                                        "அனைத்து ${records.size} சந்தை விலைகளையும் காண்க"
                                    )
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.forest
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.forest,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
