package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.CropSowingPlan
import com.example.data.CropTask
import com.example.data.LiveWeatherReport
import com.example.data.LiveWeatherService
import com.example.data.MandiFieldData
import com.example.data.MandiPriceRecord
import com.example.data.MarketplaceListing
import com.example.data.SeedCatalog
import com.example.data.UserProfile
import com.example.ui.components.AnimatedRainCloudIcon
import com.example.ui.components.OfflineBanner
import com.example.ui.components.OrganicWaveBandShape
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal
import java.time.LocalDate
import java.util.Locale

// -----------------------------------------------------------------------------
// 25a & 25b — Farm Services (Real-time Equipment Listings & District Support)
// -----------------------------------------------------------------------------
@Composable
fun FarmServicesScreen(
    profile: UserProfile,
    equipmentListings: List<MarketplaceListing> = emptyList(),
    onBack: () -> Unit,
    onOpenChat: (chatId: String, peerName: String, peerRole: String) -> Unit,
    onOpenCreateListing: () -> Unit = {},
    onPostJobSubmitted: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Equipment, 1 = Farm labour
    var withinKm by remember { mutableIntStateOf(20) }
    var showPostJobDialog by remember { mutableStateOf(false) }
    var jobWorkType by remember { mutableStateOf("Harvest") }
    var jobWorkersCount by remember { mutableStateOf("6") }
    var jobDailyWage by remember { mutableStateOf("600") }

    val radiusOptions = listOf(5, 10, 20, 50)
    val activeEquipment = remember(equipmentListings, withinKm) {
        equipmentListings.filter { it.status == "ACTIVE" && it.distanceKm <= withinKm }
    }
    val locationLabel = profile.district.ifBlank { "Nagapattinam" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Farm services", "பண்ணை சேவைகள்"),
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            val idx = radiusOptions.indexOf(withinKm)
                            withinKm = radiusOptions[(idx + 1) % radiusOptions.size]
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("farm_services_filter"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Filter radius", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("${withinKm} km", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Pill Toggle: Equipment | Farm labour
            item {
                Surface(
                    shape = CircleShape,
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(
                            Bilingual.pick(lang, "Equipment", "இயந்திரங்கள்"),
                            Bilingual.pick(lang, "Farm labour", "விவசாயத் தொழிலாளர்கள்")
                        ).forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Surface(
                                shape = CircleShape,
                                color = if (active) LimeAccent else Color.Transparent,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { selectedTab = idx }
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("farm_services_tab_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (active) TextCharcoal else colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Location + Radius selector bar
            item {
                ThulirCard(
                    onClick = {
                        val idx = radiusOptions.indexOf(withinKm)
                        withinKm = radiusOptions[(idx + 1) % radiusOptions.size]
                    },
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("farm_services_radius_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.forest,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "$locationLabel · Within $withinKm km",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change radius",
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                if (activeEquipment.isEmpty()) {
                    item {
                        ThulirElevatedCard(
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("equipment_empty_state")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = Bilingual.pick(lang, "No verified listings", "சரிபார்க்கப்பட்ட பதிவுகள் இல்லை"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "Machinery availability, distance, and verification require actual farmer listings or approved provider data.",
                                        "இயந்திர இருப்பு, தூரம் மற்றும் சரிபார்ப்பு ஆகியவை உண்மையான பதிவுகள் அல்லது அங்கீகரிக்கப்பட்ட வழங்குநர் தரவுகளிலிருந்து மட்டுமே காட்டப்படும்."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(14.dp))
                                ThulirPrimaryPillButton(
                                    text = Bilingual.pick(lang, "Post equipment listing", "இயந்திரத்தைப் பதிவிடு"),
                                    icon = Icons.Rounded.Add,
                                    onClick = onOpenCreateListing,
                                    testTag = "farm_services_post_equipment"
                                )
                            }
                        }
                    }
                } else {
                    items(activeEquipment, key = { it.id }) { listing ->
                        ThulirCard(
                            cornerRadius = 22.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("equipment_card_${listing.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PhotoAsset(
                                        imageKey = listing.imageKey.ifBlank { "tractor" },
                                        contentDescription = listing.title,
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = listing.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.textPrimary
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = listing.priceDisplay,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.forest
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "${listing.location} · ${listing.sellerName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = colors.cardBorder)
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                onOpenChat("service_${listing.id}", listing.sellerName, "Equipment · ${listing.title}")
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("enquire_${listing.id}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Chat,
                                            contentDescription = null,
                                            tint = colors.forest,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = Bilingual.pick(lang, "Enquire", "விசாரிக்க"),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colors.forest
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Labour tab: honest empty state + post crew request banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { showPostJobDialog = true }
                            .testTag("post_labour_job_banner")
                    ) {
                        PhotoAsset(
                            imageKey = "welcome_community",
                            contentDescription = "Post a farm labour job",
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ForestGreenDeep.copy(alpha = 0.94f),
                                            ForestGreenDeep.copy(alpha = 0.80f),
                                            ForestGreenDeep.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = Bilingual.pick(lang, "Need a crew?", "குழு வேண்டுமா?"),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = CanvasWhite
                                )
                                Text(
                                    text = Bilingual.pick(lang, "Share dates and daily pay.", "தேதி மற்றும் தினக்கூலி பகிரவும்."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CanvasWhite.copy(alpha = 0.86f)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.AddCircleOutline,
                                    contentDescription = null,
                                    tint = LimeAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = Bilingual.pick(lang, "Post a job", "வேலை பதிவிடு"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = LimeAccent
                                )
                            }
                        }
                    }
                }

                item {
                    ThulirElevatedCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("labour_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "No verified listings", "சரிபார்க்கப்பட்ட பதிவுகள் இல்லை"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "Verified crew rosters and daily availability appear only when submitted by consenting local providers.",
                                    "சரிபார்க்கப்பட்ட தொழிலாளர் குழுக்கள் மற்றும் இருப்பு விவரங்கள் உள்ளூர் வழங்குநர்கள் பதிவிடும்போது மட்டுமே தோன்றும்."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Official District Support Offices (Verified Sources T3 & R4)
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = Bilingual.pick(lang, "Official district agriculture offices", "மாவட்ட வேளாண்மை அலுவலகங்கள்"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
            }

            items(SeedCatalog.districtContacts, key = { it.id }) { office ->
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Bilingual.pick(lang, office.nameEn, office.nameTa),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = colors.selectedCard,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { openOfficialPortal(context, office.sourceUrl, lang) }
                            ) {
                                Text(
                                    text = "Source ${office.sourceCode} ↗",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(office.address, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Text(
                            text = Bilingual.pick(lang, office.noteEn, office.noteTa),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.forest
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            office.phone?.let { phone ->
                                ThulirOutlinedPillButton(
                                    text = phone,
                                    icon = Icons.Rounded.Call,
                                    onClick = {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ThulirPrimaryPillButton(
                                text = Bilingual.pick(lang, "Open portal", "இணையதளம்"),
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                onClick = { openOfficialPortal(context, office.sourceUrl, lang) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPostJobDialog) {
        AlertDialog(
            onDismissRequest = { showPostJobDialog = false },
            title = { Text(Bilingual.pick(lang, "Post a farm labour request", "விவசாய வேலை கோரிக்கை")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = jobWorkType,
                        onValueChange = { jobWorkType = it },
                        label = { Text("Work type (Harvest, Weeding, Planting)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jobWorkersCount,
                        onValueChange = { jobWorkersCount = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Number of workers needed") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jobDailyWage,
                        onValueChange = { jobDailyWage = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Daily pay (₹ / person)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPostJobDialog = false
                        onPostJobSubmitted("Posted: $jobWorkersCount workers for $jobWorkType at ₹$jobDailyWage/day")
                    }
                ) {
                    Text("Post job", color = colors.forest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostJobDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// -----------------------------------------------------------------------------
// 26 & S1 — Live Weather Forecast + 381-Record / 11-Market Verified Mandi Directory
// -----------------------------------------------------------------------------
@Composable
fun WeatherAndMandiScreen(
    profile: UserProfile,
    liveWeather: LiveWeatherReport = LiveWeatherService.imdFallbackBulletin(profile.district),
    isWeatherRefreshing: Boolean = false,
    isOffline: Boolean,
    lastSyncLabel: String,
    priceAlertEnabled: Boolean,
    onBack: () -> Unit,
    onRetrySync: () -> Unit,
    onRefreshWeather: () -> Unit = onRetrySync,
    onTogglePriceAlert: () -> Unit,
    onOpenOfflineData: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current

    val initialMarket = remember(profile.district) {
        MandiFieldData.primaryMarketForDistrict(profile.district).id
    }
    var selectedMarketId by remember(initialMarket) { mutableStateOf(initialMarket) }
    var searchQuery by remember { mutableStateOf("") }

    val activeMarket = remember(selectedMarketId) {
        MandiFieldData.markets.firstOrNull { it.id == selectedMarketId } ?: MandiFieldData.markets.first()
    }
    val displayedRecords = remember(selectedMarketId, searchQuery) {
        if (searchQuery.isNotBlank()) {
            MandiFieldData.searchRecords(searchQuery)
        } else {
            MandiFieldData.recordsForMarket(selectedMarketId)
        }
    }
    val tomatoRef = MandiFieldData.homeTomatoReference
    val paddyRef = MandiFieldData.thanjavurCommonPaddyReference

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Weather & mandi", "வானிலை & மண்டி"),
            onBack = onBack,
            listenText = if (lang == "ta") {
                "${liveWeather.district} வானிலை ${liveWeather.primaryTempDisplay()}. ${liveWeather.conditionTa}. ${liveWeather.advisoryTa}. நாகப்பட்டினம் உழவர் சந்தை தக்காளி கிலோ 28 ரூபாய்."
            } else {
                "${liveWeather.district} weather ${liveWeather.primaryTempDisplay()}. ${liveWeather.conditionEn}. ${liveWeather.advisoryEn}. Nagapattinam Uzhavar Sandhai Deshi tomato is 28 rupees per kg on 14 December."
            },
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = !isWeatherRefreshing) { onRefreshWeather() }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("weather_refresh_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isWeatherRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.forest
                        )
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh weather", tint = colors.forest, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Bilingual.pick(lang, "Refresh", "புதுப்பி"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isOffline) {
                item {
                    OfflineBanner(onRetry = onRetrySync)
                }
            }

            // 1. Live / Dated Weather Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(OrganicWaveBandShape(topWaveDp = 12.dp, bottomWaveDp = 16.dp))
                        .testTag("weather_hero_card")
                ) {
                    PhotoAsset(
                        imageKey = "splash_sunrise",
                        contentDescription = "Weather forecast",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        DeepGreen.copy(alpha = 0.90f),
                                        DeepGreen.copy(alpha = 0.68f),
                                        DeepGreen.copy(alpha = 0.28f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (liveWeather.isLive) LimeAccent else Color(0xFFF5B83D)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (liveWeather.isLive) Icons.Rounded.CloudDone else Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = TextCharcoal,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (liveWeather.isLive) {
                                            "LIVE · ${liveWeather.district}"
                                        } else {
                                            "${liveWeather.stationId} · Issued ${liveWeather.issueDate}"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextCharcoal
                                    )
                                }
                            }
                            Text(
                                text = liveWeather.retrievedAtLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = CanvasWhite.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = liveWeather.primaryTempDisplay(),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = if (liveWeather.isLive) 42.sp else 36.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CanvasWhite
                            )
                            Spacer(Modifier.width(12.dp))
                            if (liveWeather.conditionKey == "RAIN" || liveWeather.conditionKey == "DRIZZLE" || liveWeather.conditionKey == "STORM") {
                                AnimatedRainCloudIcon(modifier = Modifier.size(38.dp), tint = CanvasWhite)
                            } else {
                                Icon(
                                    imageVector = weatherIconFor(liveWeather.conditionKey),
                                    contentDescription = liveWeather.conditionEn,
                                    tint = if (liveWeather.conditionKey == "SUNNY") HarvestYellow else CanvasWhite,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = Bilingual.pick(lang, liveWeather.conditionEn, liveWeather.conditionTa),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CanvasWhite
                            )
                            Text(
                                text = buildString {
                                    append(Bilingual.pick(lang, liveWeather.advisoryEn, liveWeather.advisoryTa))
                                    if (liveWeather.isLive && liveWeather.humidityPercent != null) {
                                        append(" · RH ${liveWeather.humidityPercent}%")
                                    }
                                    if (liveWeather.isLive && liveWeather.windKmh != null) {
                                        append(" · Wind ${liveWeather.windKmh} km/h")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CanvasWhite.copy(alpha = 0.92f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. 7-Day Forecast Strip
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(liveWeather.days) { day ->
                        val isRain = day.conditionKey == "RAIN" || day.conditionKey == "DRIZZLE" || day.conditionKey == "STORM"
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isRain) colors.selectedCard else colors.card,
                            border = BorderStroke(
                                1.dp,
                                if (isRain) colors.forest.copy(alpha = 0.4f) else colors.cardBorder
                            ),
                            modifier = Modifier.width(96.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isRain) colors.forest else colors.textSecondary,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(6.dp))
                                Icon(
                                    imageVector = weatherIconFor(day.conditionKey),
                                    contentDescription = day.conditionEn,
                                    tint = if (day.conditionKey == "SUNNY") HarvestYellow else colors.forest,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${day.minTempC}°–${day.maxTempC}°",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = Bilingual.pick(lang, day.conditionEn, day.conditionTa),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. Weather Metadata & IMD Station 43347 Historical Observations (Page 2 — Sources T0 & T2)
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "Station metadata & IMD observations", "நிலைய விபரம் & IMD பதிவுகள்"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            if (liveWeather.errorMessage != null) {
                                Text(
                                    text = Bilingual.pick(lang, "Fallback active", "மாற்று அறிக்கை"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.harvestText
                                )
                            }
                        }
                        Text(
                            text = "Station: ${liveWeather.stationId} · District: ${liveWeather.district} · Issue: ${liveWeather.issueDate} · Valid: ${liveWeather.validDate} · Units: ${liveWeather.units}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        HorizontalDivider(color = colors.cardBorder)
                        Text(
                            text = Bilingual.pick(lang, liveWeather.historicalObsSummaryEn, liveWeather.historicalObsSummaryTa),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = colors.selectedCard,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { openOfficialPortal(context, LiveWeatherService.IMD_NAGAPATTINAM_FORECAST_URL, lang) }
                                    .testTag("weather_source_t2")
                            ) {
                                Text(
                                    text = "IMD Forecast (T2) ↗",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.selectedCard,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { openOfficialPortal(context, LiveWeatherService.IMD_NAGAPATTINAM_OBS_URL, lang) }
                                    .testTag("weather_source_t0")
                            ) {
                                Text(
                                    text = "IMD Obs (T0) ↗",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Verified Mandi Summary & Key Field References (R7 & A7)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Bilingual.pick(lang, "Verified mandi prices", "சரிபார்க்கப்பட்ட மண்டி விலைகள்"),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${MandiFieldData.allRecords.size} records · ${MandiFieldData.markets.size} markets (${MandiFieldData.latestSnapshotCount} dated 14 Dec, ${MandiFieldData.historicalCount} historical)",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Key verified callouts (R7 Tomato & A7 Thanjavur RM Common Paddy)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThulirElevatedCard(
                            onClick = { openOfficialPortal(context, MandiFieldData.sourceUrl("R7"), lang) },
                            cornerRadius = 20.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mandi_ref_tomato_r7")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Tomato · Deshi (R7)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                                Text(
                                    text = tomatoRef.modalPerKgDisplay(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = tomatoRef.verifiedDailyChangeLabel().orEmpty(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.harvestText
                                )
                                Text(
                                    text = "Nagapattinam US · 14 Dec · Reference only",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        ThulirElevatedCard(
                            onClick = { openOfficialPortal(context, MandiFieldData.sourceUrl("A7"), lang) },
                            cornerRadius = 20.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mandi_ref_paddy_a7")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Paddy · Common (A7)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                                Text(
                                    text = paddyRef.modalPerQuintalDisplay(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${paddyRef.modalPerKgDisplay()} · 10 Dec",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "Thanjavur RM · Not Samba paddy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.harvestText
                                )
                            }
                        }
                    }
                }
            }

            // 5. Search across all 381 records
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            Bilingual.pick(
                                lang,
                                "Search any crop across all 11 markets (e.g. Tomato, Onion, Paddy)",
                                "11 சந்தைகளிலும் பயிர் விலையைத் தேடு (எ.கா. Tomato, Onion, Paddy)"
                            )
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.forest) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mandi_search_input")
                )
            }

            // 6. 11-Market Selector Strip (hidden while global search is typed)
            if (searchQuery.isBlank()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(MandiFieldData.markets, key = { it.id }) { mkt ->
                            val selected = mkt.id == selectedMarketId
                            val shortName = mkt.marketName.replace(" Uzhavar Sandhai", "")
                            ThulirBadgeChip(
                                text = "$shortName · ${mkt.observationDate.substringBefore(" 2026")}",
                                selected = selected,
                                onClick = { selectedMarketId = mkt.id },
                                testTag = "mandi_market_${mkt.id}"
                            )
                        }
                    }
                }

                // Active market metadata banner with clickable source URL
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (activeMarket.isCurrentSnapshot) colors.selectedCard else colors.harvestSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeMarket.marketName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${activeMarket.observationDate} · ${if (activeMarket.isCurrentSnapshot) "14 Dec snapshot" else "Historical comparison"} · ${displayedRecords.size} rows",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (activeMarket.isCurrentSnapshot) colors.forest else colors.harvestText
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.card,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { openOfficialPortal(context, activeMarket.sourceUrl, lang) }
                                    .testTag("mandi_open_source_${activeMarket.sourceCode}")
                            ) {
                                Text(
                                    text = "Source ${activeMarket.sourceCode} ↗",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "${displayedRecords.size} matching quotes across ${displayedRecords.map { it.marketId }.distinct().size} markets",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.forest
                    )
                }
            }

            // 7. Mandi Price Rows
            items(
                items = displayedRecords,
                key = { "${it.marketId}_${it.commodity}_${it.variety}_${it.modalPerQuintal}" }
            ) { record ->
                MandiPriceRecordRow(
                    record = record,
                    showMarketName = searchQuery.isNotBlank(),
                    onOpenSource = { openOfficialPortal(context, record.sourceUrl, lang) }
                )
            }

            // 8. Table reading note + Price alert + Offline data link
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = Bilingual.pick(
                            lang,
                            "All prices are INR. 1 quintal (q) = 100 kg. Modal is the most common reported rate, not an average. Daily change is shown only when a prior comparable quote exists.",
                            "அனைத்து விலைகளும் ரூபாய் (INR). 1 குவிண்டால் = 100 கிலோ. மோடல் விலை என்பது அதிகமாகப் பதிவான விலை."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onTogglePriceAlert)
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                .testTag("set_price_alert_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (priceAlertEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = colors.forest,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (priceAlertEnabled) "Price alert active" else "Set price alert",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.forest
                            )
                        }
                        if (isOffline) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenOfflineData)
                                    .padding(vertical = 8.dp)
                                    .testTag("weather_view_saved_data"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Saved ($lastSyncLabel)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MandiPriceRecordRow(
    record: MandiPriceRecord,
    showMarketName: Boolean,
    onOpenSource: () -> Unit
) {
    val colors = LocalThulirColors.current
    ThulirCard(
        onClick = onOpenSource,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.commodity,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val varietyLabel = if (record.variety == "-") "Variety not reported" else record.variety
                Text(
                    text = if (showMarketName) {
                        "$varietyLabel · ${record.marketName.replace(" Uzhavar Sandhai", "")} (${record.observationDate.substringBefore(" 2026")})"
                    } else {
                        "$varietyLabel · Min ₹${"%,d".format(Locale("en", "IN"), record.minPerQuintal)} – Max ₹${"%,d".format(Locale("en", "IN"), record.maxPerQuintal)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                record.verifiedDailyChangeLabel()?.let { delta ->
                    Text(
                        text = "$delta · Source ${record.changeSourceCode}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.harvestText
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = record.modalPerKgDisplay(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.forest
                )
                Text(
                    text = "${record.modalPerQuintalDisplay()} · ${record.sourceCode} ↗",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

private fun weatherIconFor(condition: String) = when (condition) {
    "RAIN" -> Icons.Rounded.WaterDrop
    "DRIZZLE" -> Icons.Rounded.Grain
    "STORM" -> Icons.Rounded.Thunderstorm
    "SUNNY" -> Icons.Rounded.WbSunny
    "PARTLY_CLOUDY" -> Icons.Rounded.WbCloudy
    else -> Icons.Rounded.Cloud
}

// -----------------------------------------------------------------------------
// 27 — TNAU Rice Calendar & Farmer Sowing Plan (Page 5 — Sources T4 & R6)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CropCalendarScreen(
    profile: UserProfile,
    tasks: List<CropTask>,
    cropSowingPlan: CropSowingPlan = CropSowingPlan(),
    onSaveCropSowingPlan: (CropSowingPlan) -> Unit = {},
    onBack: () -> Unit,
    onToggleTaskDone: (CropTask) -> Unit,
    onAddTask: (title: String, subtitle: String, dateLabel: String) -> Unit,
    onRemindClick: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showPlanDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newSubtitle by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf("") }

    val sortedTasks = remember(tasks) { tasks.sortedBy { it.orderIndex } }
    val activeTask = remember(sortedTasks) { sortedTasks.firstOrNull { !it.completed } ?: sortedTasks.lastOrNull() }
    val completedCount = sortedTasks.count { it.completed }
    val selectedSeason = remember(cropSowingPlan.seasonId) {
        SeedCatalog.tnauRiceSeasons.firstOrNull { it.id == cropSowingPlan.seasonId }
    }
    val currentCropDay = remember(cropSowingPlan.sowingDateIso) {
        SeedCatalog.calculateCropDay(cropSowingPlan.sowingDateIso)
    }
    val progressFraction = remember(currentCropDay, cropSowingPlan.knownDurationDays, completedCount, sortedTasks.size) {
        val dur = cropSowingPlan.knownDurationDays
        when {
            currentCropDay != null && dur != null && dur > 0 ->
                (currentCropDay.toFloat() / dur.toFloat()).coerceIn(0.05f, 1f)
            sortedTasks.isNotEmpty() ->
                (completedCount.toFloat() / sortedTasks.size.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Crop calendar", "பயிர் நாட்காட்டி"),
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showPlanDialog = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("crop_calendar_edit_plan"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.EditCalendar, contentDescription = "Set sowing date", tint = colors.forest, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        Bilingual.pick(lang, "Field setup", "விதைப்பு"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Dynamic Field & Sowing Plan Hero (Never hard-codes "Day 45 of 135")
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 152.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showPlanDialog = true }
                        .testTag("crop_calendar_hero")
                ) {
                    PhotoAsset(
                        imageKey = "paddy_field",
                        contentDescription = "Rice crop calendar",
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ForestGreenDeep.copy(alpha = 0.94f),
                                        ForestGreenDeep.copy(alpha = 0.74f),
                                        ForestGreenDeep.copy(alpha = 0.30f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = LimeAccent) {
                                Text(
                                    text = selectedSeason?.let {
                                        Bilingual.pick(lang, "${it.nameEn} · ${it.sowingWindowEn}", "${it.nameTa} · ${it.sowingWindowTa}")
                                    } ?: Bilingual.pick(lang, "Set field & sowing date", "வயல் & விதைப்புத் தேதியை அமைக்கவும்"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextCharcoal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (cropSowingPlan.isConfigured) {
                            Text(
                                text = "${cropSowingPlan.fieldName} · ${cropSowingPlan.variety}",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = CanvasWhite
                            )
                            val dayLine = buildString {
                                if (currentCropDay != null) {
                                    append("Day $currentCropDay")
                                    cropSowingPlan.knownDurationDays?.let { dur ->
                                        val remaining = (dur - currentCropDay).coerceAtLeast(0)
                                        append(" of $dur · $remaining days remaining")
                                    }
                                } else {
                                    append("Sowing date: ${cropSowingPlan.sowingDateIso}")
                                }
                                if (sortedTasks.isNotEmpty()) {
                                    append(" · $completedCount of ${sortedTasks.size} tasks done")
                                }
                            }
                            Text(
                                text = dayLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = CanvasWhite.copy(alpha = 0.92f)
                            )
                            if (cropSowingPlan.knownDurationDays == null) {
                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "Sowing date counts as Day 1. Harvest countdown stays blank until duration is entered.",
                                        "விதைப்புத் தேதி நாள் 1 எனக் கணக்கிடப்படும். கால அளவு உள்ளிடும் வரை அறுவடை நாள் காட்டப்படாது."
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CanvasWhite.copy(alpha = 0.78f)
                                )
                            } else {
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    color = LimeAccent,
                                    trackColor = CanvasWhite.copy(alpha = 0.28f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                )
                            }
                        } else {
                            Text(
                                text = Bilingual.pick(lang, "Start your field calendar", "உங்கள் பயிர் நாட்காட்டியைத் தொடங்குங்கள்"),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = CanvasWhite
                            )
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "Tap here to enter your field name, TNAU rice variety, and actual sowing date (counted as Day 1).",
                                    "உங்கள் வயல் பெயர், TNAU நெல் ரகம் மற்றும் உண்மையான விதைப்புத் தேதியை உள்ளிட இங்கே தட்டவும்."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CanvasWhite.copy(alpha = 0.90f)
                            )
                        }
                    }
                }
            }

            // 2. Farmer's Live Crop Tasks Header & Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Bilingual.pick(lang, "Your crop timeline", "உங்கள் பயிர் அட்டவணை"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showAddTaskDialog = true }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("add_crop_task_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Bilingual.pick(lang, "Add task", "பணி சேர்"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                    }
                }
            }

            item {
                ThulirCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    if (sortedTasks.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "No crop tasks logged yet", "பயிர் பணிகள் எதுவும் பதிவு செய்யப்படவில்லை"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "Add your own sowing, weeding, top-dressing, or harvest dates — Thulir never guesses field dates.",
                                    "விதைப்பு, களை எடுத்தல், உரமிடுதல் மற்றும் அறுவடைத் தேதிகளை நீங்களே பதிவு செய்யலாம்."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(modifier = Modifier.padding(16.dp)) {
                            sortedTasks.forEachIndexed { idx, task ->
                                val isCurrent = activeTask?.id == task.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onToggleTaskDone(task) }
                                        .padding(vertical = 10.dp, horizontal = 4.dp)
                                        .testTag("crop_task_${task.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    task.completed -> colors.selectedCard
                                                    isCurrent -> HarvestYellow
                                                    else -> colors.warmSurface
                                                }
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = when {
                                                    task.completed -> colors.forest.copy(alpha = 0.35f)
                                                    isCurrent -> HarvestYellow
                                                    else -> colors.cardBorder
                                                },
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when {
                                            task.completed -> Icon(Icons.Rounded.Check, "Done", tint = colors.forest, modifier = Modifier.size(18.dp))
                                            isCurrent -> Icon(Icons.Rounded.NotificationsActive, "Next task", tint = TextCharcoal, modifier = Modifier.size(17.dp))
                                            else -> Text("${idx + 1}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textSecondary)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.stageTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                        Text(task.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                    }
                                    Text(task.dateLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                }
                                if (idx < sortedTasks.lastIndex) {
                                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(start = 46.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (activeTask != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThulirOutlinedPillButton(
                            text = Bilingual.pick(lang, "Remind me", "நினைவூட்டு"),
                            onClick = onRemindClick,
                            icon = Icons.Rounded.NotificationsNone,
                            modifier = Modifier.weight(1f),
                            testTag = "crop_calendar_remind"
                        )
                        ThulirPrimaryPillButton(
                            text = Bilingual.pick(lang, "Mark done", "முடிந்தது"),
                            onClick = { onToggleTaskDone(activeTask) },
                            icon = Icons.Rounded.Check,
                            modifier = Modifier.weight(1f),
                            testTag = "crop_calendar_mark_done"
                        )
                    }
                }
            }

            // 3. Verified TNAU Nagapattinam & Mayiladuthurai Rice Seasons & Seed Catalogue (Sources T4 & R6)
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Bilingual.pick(lang, "TNAU rice seasons & varieties", "TNAU நெல் பருவங்கள் & ரகங்கள்"),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "Nagapattinam & Mayiladuthurai · A variety entry is not a stock or price claim.",
                                "நாகப்பட்டினம் & மயிலாடுதுறை · ரகப் பட்டியல் கடை இருப்பு அல்லது விலை அல்ல."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            items(SeedCatalog.tnauRiceSeasons, key = { it.id }) { season ->
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${Bilingual.pick(lang, season.nameEn, season.nameTa)} · ${Bilingual.pick(lang, season.sowingWindowEn, season.sowingWindowTa)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${season.varieties.size} varieties",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.forest
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.selectedCard,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { openOfficialPortal(context, MandiFieldData.sourceUrl(season.sourceCode), lang) }
                            ) {
                                Text(
                                    text = "TNAU (${season.sourceCode}) ↗",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Text(
                            text = Bilingual.pick(lang, season.durationNoteEn, season.durationNoteTa),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            season.varieties.forEach { v ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.warmSurface,
                                    border = BorderStroke(1.dp, colors.cardBorder)
                                ) {
                                    Text(
                                        text = v,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.textPrimary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Configure Field & Actual Sowing Date Dialog
    if (showPlanDialog) {
        var fieldName by remember(cropSowingPlan) { mutableStateOf(cropSowingPlan.fieldName.ifBlank { "${profile.district.ifBlank { "Nagapattinam" }} Plot 1" }) }
        var pickedSeasonId by remember(cropSowingPlan) { mutableStateOf(cropSowingPlan.seasonId.ifBlank { "samba" }) }
        val seasonObj = SeedCatalog.tnauRiceSeasons.firstOrNull { it.id == pickedSeasonId } ?: SeedCatalog.tnauRiceSeasons.first()
        var pickedVariety by remember(cropSowingPlan, pickedSeasonId) {
            mutableStateOf(
                if (cropSowingPlan.variety in seasonObj.varieties) cropSowingPlan.variety else seasonObj.varieties.first()
            )
        }
        var sowingDateText by remember(cropSowingPlan) {
            mutableStateOf(cropSowingPlan.sowingDateIso.ifBlank { LocalDate.now().toString() })
        }
        var durationText by remember(cropSowingPlan) {
            mutableStateOf(cropSowingPlan.knownDurationDays?.toString().orEmpty())
        }

        AlertDialog(
            onDismissRequest = { showPlanDialog = false },
            title = { Text(Bilingual.pick(lang, "Set field & sowing date", "வயல் & விதைப்புத் தேதி")) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = fieldName,
                        onValueChange = { fieldName = it },
                        label = { Text("Field / Plot name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("TNAU Season", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SeedCatalog.tnauRiceSeasons.forEach { s ->
                            ThulirBadgeChip(
                                text = s.nameEn,
                                selected = pickedSeasonId == s.id,
                                onClick = {
                                    pickedSeasonId = s.id
                                    pickedVariety = s.varieties.first()
                                }
                            )
                        }
                    }
                    Text("Variety (${seasonObj.varieties.size} TNAU options)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        seasonObj.varieties.forEach { v ->
                            ThulirBadgeChip(
                                text = v,
                                selected = pickedVariety == v,
                                onClick = { pickedVariety = v }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = sowingDateText,
                        onValueChange = { sowingDateText = it },
                        label = { Text("Actual sowing date (YYYY-MM-DD, Day 1)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Known crop duration in days (optional)") },
                        placeholder = { Text("Leave blank if unsure") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Sowing counts as Day 1. Harvest countdown stays blank until duration is known.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveCropSowingPlan(
                            CropSowingPlan(
                                fieldName = fieldName.trim().ifBlank { "Main Field" },
                                seasonId = pickedSeasonId,
                                variety = pickedVariety,
                                sowingDateIso = sowingDateText.trim(),
                                knownDurationDays = durationText.toIntOrNull()?.takeIf { it in 60..240 }
                            )
                        )
                        showPlanDialog = false
                    }
                ) {
                    Text("Save field", color = colors.forest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlanDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text(Bilingual.pick(lang, "Add crop task", "பயிர் பணி சேர்")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Stage title (e.g. Top dressing)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newSubtitle,
                        onValueChange = { newSubtitle = it },
                        label = { Text("Action note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it },
                        label = { Text("Target date (e.g. 20 Dec)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            onAddTask(
                                newTitle.trim(),
                                newSubtitle.trim().ifBlank { "Scheduled field check" },
                                newDate.trim().ifBlank { "Upcoming" }
                            )
                            newTitle = ""
                            newSubtitle = ""
                            newDate = ""
                            showAddTaskDialog = false
                        }
                    }
                ) {
                    Text("Save task", color = colors.forest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
