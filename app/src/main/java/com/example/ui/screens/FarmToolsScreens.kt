package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CropTask
import com.example.data.FarmServiceItem
import com.example.data.MandiCommodity
import com.example.data.SeedCatalog
import com.example.data.UserProfile
import com.example.data.WeatherDay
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

// -----------------------------------------------------------------------------
// 25a & 25b — Farm Services (Equipment Rental & Find Farm Labour)
// -----------------------------------------------------------------------------
@Composable
fun FarmServicesScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onOpenChat: (chatId: String, peerName: String, peerRole: String) -> Unit,
    onPostJobSubmitted: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Equipment, 1 = Farm labour
    var selectedLabourFilter by remember { mutableStateOf("All") }
    var withinKm by remember { mutableIntStateOf(10) }
    var showPostJobDialog by remember { mutableStateOf(false) }
    var jobWorkType by remember { mutableStateOf("Harvest") }
    var jobWorkersCount by remember { mutableStateOf("6") }
    var jobDailyWage by remember { mutableStateOf("600") }

    val radiusOptions = listOf(5, 10, 20)
    val labourFilters = listOf("All", "Harvest", "Weeding", "Planting")

    val displayedItems = remember(selectedTab, selectedLabourFilter, withinKm) {
        val type = if (selectedTab == 0) "EQUIPMENT" else "LABOUR"
        SeedCatalog.farmServices.filter { item ->
            item.serviceType == type &&
                item.distanceKm <= withinKm &&
                (selectedTab == 0 || selectedLabourFilter == "All" || item.categoryTag.equals(selectedLabourFilter, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (lang == "ta") "பண்ணை சேவைகள்" else "Farm services",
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
                    Text("Filter", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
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
                            if (lang == "ta") "இயந்திரங்கள்" else "Equipment",
                            if (lang == "ta") "விவசாயத் தொழிலாளர்கள்" else "Farm labour"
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
                            text = "${profile.village} · Within $withinKm km",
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

            if (selectedTab == 1) {
                // Labour category filter chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        labourFilters.forEach { tag ->
                            ThulirBadgeChip(
                                text = tag,
                                selected = selectedLabourFilter == tag,
                                onClick = { selectedLabourFilter = tag },
                                testTag = "labour_filter_${tag.lowercase()}"
                            )
                        }
                    }
                }

                // Dark-green photographic "Need a crew? Post a job" banner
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
                                    text = if (lang == "ta") "குழு வேண்டுமா?" else "Need a crew?",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = CanvasWhite
                                )
                                Text(
                                    text = if (lang == "ta") "தேதி மற்றும் தினக்கூலி பகிரவும்." else "Share dates and daily pay.",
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
                                    text = if (lang == "ta") "வேலை பதிவிடு" else "Post a job",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = LimeAccent
                                )
                            }
                        }
                    }
                }
            }

            // Equipment or Labour Cards
            items(displayedItems, key = { it.id }) { item ->
                if (item.serviceType == "EQUIPMENT") {
                    EquipmentServiceCard(
                        item = item,
                        onEnquire = {
                            onOpenChat("service_${item.id}", item.title, "Equipment rental · ${item.subtitle}")
                        }
                    )
                } else {
                    LabourCrewCard(
                        item = item,
                        onCall = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}"))
                            context.startActivity(intent)
                        },
                        onChat = {
                            onOpenChat("crew_${item.id}", item.title, "Farm labour · ${item.subtitle}")
                        }
                    )
                }
            }
        }
    }

    if (showPostJobDialog) {
        AlertDialog(
            onDismissRequest = { showPostJobDialog = false },
            title = { Text("Post a farm labour request") },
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

@Composable
private fun EquipmentServiceCard(
    item: FarmServiceItem,
    onEnquire: () -> Unit
) {
    val colors = LocalThulirColors.current
    val isToday = item.availability.equals("Today", ignoreCase = true)

    ThulirCard(
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("equipment_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PhotoAsset(
                    imageKey = item.imageKey,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.rateDisplay,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${item.distanceKm} km · ${item.subtitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.cardBorder)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isToday) colors.selectedCard else colors.harvestSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isToday) colors.forest else colors.harvestText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = item.availability,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isToday) colors.forest else colors.harvestText
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onEnquire)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("enquire_${item.id}"),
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
                        text = "Enquire",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
                }
            }
        }
    }
}

@Composable
private fun LabourCrewCard(
    item: FarmServiceItem,
    onCall: () -> Unit,
    onChat: () -> Unit
) {
    val colors = LocalThulirColors.current
    val isToday = item.availability.equals("Today", ignoreCase = true)

    ThulirCard(
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("labour_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PhotoAsset(
                    imageKey = item.imageKey,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${item.subtitle} · ${item.distanceKm} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = HarvestYellow, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${item.rating}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.rateDisplay,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Surface(
                    shape = CircleShape,
                    color = if (isToday) colors.selectedCard else colors.harvestSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isToday) colors.forest else colors.harvestText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = item.availability,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isToday) colors.forest else colors.harvestText
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThulirOutlinedPillButton(
                    text = "Call",
                    onClick = onCall,
                    icon = Icons.Rounded.Call,
                    modifier = Modifier.weight(1f),
                    testTag = "labour_call_${item.id}"
                )
                ThulirPrimaryPillButton(
                    text = "Chat",
                    onClick = onChat,
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    modifier = Modifier.weight(1f),
                    testTag = "labour_chat_${item.id}"
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 26 & S1 — Weather & Mandi (+ Offline Cached Data Mode)
// -----------------------------------------------------------------------------
@Composable
fun WeatherAndMandiScreen(
    profile: UserProfile,
    isOffline: Boolean,
    lastSyncLabel: String,
    priceAlertEnabled: Boolean,
    onBack: () -> Unit,
    onRetrySync: () -> Unit,
    onTogglePriceAlert: () -> Unit,
    onOpenOfflineData: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    var selectedMandiIndex by remember { mutableIntStateOf(0) }
    var selectedMandiMarket by remember { mutableStateOf("${profile.district} mandi") }
    val mandiMarkets = listOf("Thanjavur mandi", "Kumbakonam mandi", "Tiruvarur mandi")
    val commodity = SeedCatalog.mandiCommodities[selectedMandiIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (lang == "ta") "வானிலை & மண்டி" else "Weather & mandi",
            onBack = onBack,
            listenText = if (lang == "ta") {
                "${profile.village} 28 டிகிரி. மாலை 4 மணிக்கு மேல் மழை வாய்ப்பு. தஞ்சாவூர் நெல் விலை குவிண்டாலுக்கு 2350 ரூபாய்."
            } else {
                "${profile.village} 28 degrees. Rain likely after 4 pm. Cover harvested grain. Thanjavur paddy mandi price is 2,350 rupees per quintal, up 50 rupees today."
            },
            trailing = if (!isOffline) {
                {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                val nextIdx = (mandiMarkets.indexOf(selectedMandiMarket) + 1) % mandiMarkets.size
                                selectedMandiMarket = mandiMarkets[nextIdx]
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(profile.village, style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                    }
                }
            } else null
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

            // Hero Weather Card matching Home organic paddy weather hero
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(OrganicWaveBandShape(topWaveDp = 12.dp, bottomWaveDp = 16.dp))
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
                                        DeepGreen.copy(alpha = 0.88f),
                                        DeepGreen.copy(alpha = 0.62f),
                                        DeepGreen.copy(alpha = 0.28f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                if (isOffline) {
                                    Surface(shape = CircleShape, color = LimeAccent) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextCharcoal, modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "Saved · $lastSyncLabel",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextCharcoal
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "28°C",
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontSize = 38.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = CanvasWhite
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    AnimatedRainCloudIcon(modifier = Modifier.size(38.dp), tint = CanvasWhite)
                                }
                            }
                        }
                        Column {
                            Text(
                                text = if (isOffline) {
                                    "${profile.village} · Last available forecast"
                                } else {
                                    if (lang == "ta") "மாலை 4 மணிக்கு மேல் மழை வாய்ப்பு" else "Rain likely after 4 pm"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CanvasWhite
                            )
                            if (!isOffline) {
                                Text(
                                    text = if (lang == "ta") "70% வாய்ப்பு · அறுவடை தானியங்களை மூடி வைக்கவும்." else "70% chance · Cover harvested grain.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CanvasWhite.copy(alpha = 0.90f)
                                )
                            }
                        }
                    }
                }
            }

            // 5-day forecast strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeedCatalog.weather5Day.forEachIndexed { idx, day ->
                        val today = idx == 0
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (today) colors.selectedCard else colors.card,
                            border = BorderStroke(1.dp, if (today) colors.forest.copy(alpha = 0.35f) else colors.cardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (today) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (today) colors.forest else colors.textSecondary
                                )
                                Spacer(Modifier.height(8.dp))
                                Icon(
                                    imageVector = weatherIconFor(day.condition),
                                    contentDescription = day.condition,
                                    tint = if (day.condition == "SUNNY") HarvestYellow else colors.textPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${day.tempC}°",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // S1 Offline saved mandi prices list OR live Mandi chart card
            if (isOffline) {
                item {
                    Text(
                        text = "Saved mandi prices",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
                item {
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SeedCatalog.mandiCommodities.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.cropName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = item.priceDisplay.replace("quintal", "q"),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary
                                    )
                                }
                                if (index < SeedCatalog.mandiCommodities.lastIndex) {
                                    HorizontalDivider(color = colors.cardBorder)
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "Prices may have changed. Reconnect to refresh before selling.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenOfflineData)
                            .padding(vertical = 8.dp)
                            .testTag("weather_view_saved_data"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "View saved data",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.forest
                        )
                    }
                }
            } else {
                // Mandi header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedMandiMarket,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    val nextIdx = (mandiMarkets.indexOf(selectedMandiMarket) + 1) % mandiMarkets.size
                                    selectedMandiMarket = mandiMarkets[nextIdx]
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("change_mandi_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Change", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.forest)
                        }
                    }
                }

                // Commodity selector pills
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SeedCatalog.mandiCommodities.forEachIndexed { idx, item ->
                            ThulirBadgeChip(
                                text = item.cropName,
                                selected = selectedMandiIndex == idx,
                                onClick = { selectedMandiIndex = idx },
                                testTag = "mandi_crop_${item.cropName.lowercase()}"
                            )
                        }
                    }
                }

                // Mandi Price & 7-day smooth line trend chart
                item {
                    MandiTrendCard(commodity = commodity)
                }

                // Set a price alert action
                item {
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
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (priceAlertEnabled) "Price alert active for ${commodity.cropName}" else "Set a price alert",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.forest
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MandiTrendCard(commodity: MandiCommodity) {
    val colors = LocalThulirColors.current
    val forestColor = colors.forest
    val limeSoftColor = colors.limeSoft

    ThulirCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "${commodity.cropName} · ${commodity.variety}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = commodity.priceDisplay,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Surface(shape = CircleShape, color = colors.selectedCard) {
                        Text(
                            text = "7 days",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.forest,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Surface(shape = CircleShape, color = colors.limeSoft) {
                        Text(
                            text = commodity.changeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.forest,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Smooth green trend line chart using Compose Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                val points = commodity.trendPoints
                if (points.size < 2) return@Canvas
                val minVal = (points.minOrNull() ?: 0f) * 0.985f
                val maxVal = (points.maxOrNull() ?: 1f) * 1.015f
                val span = (maxVal - minVal).coerceAtLeast(1f)
                val stepX = size.width / (points.size - 1)
                val padTop = 10.dp.toPx()
                val padBottom = 10.dp.toPx()
                val chartH = size.height - padTop - padBottom

                val offsets = points.mapIndexed { idx, v ->
                    val x = idx * stepX
                    val norm = (v - minVal) / span
                    val y = padTop + chartH * (1f - norm)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(offsets.first().x, offsets.first().y)
                    for (i in 1 until offsets.size) {
                        val prev = offsets[i - 1]
                        val curr = offsets[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(offsets.last().x, size.height)
                    lineTo(offsets.first().x, size.height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(forestColor.copy(alpha = 0.24f), limeSoftColor.copy(alpha = 0.02f))
                    )
                )
                drawPath(
                    path = linePath,
                    color = forestColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val last = offsets.last()
                drawCircle(color = CanvasWhite, radius = 6.dp.toPx(), center = last)
                drawCircle(color = forestColor, radius = 4.5.dp.toPx(), center = last)
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Tue", "Thu", "Sat", "Today").forEach { lbl ->
                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.cardBorder)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = colors.forest,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Thinking of selling now? Compare today's offers before you decide.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

private fun weatherIconFor(condition: String) = when (condition) {
    "RAIN" -> Icons.Rounded.WaterDrop
    "DRIZZLE" -> Icons.Rounded.Grain
    "SUNNY" -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.Cloud
}

// -----------------------------------------------------------------------------
// 27 — Crop Calendar
// -----------------------------------------------------------------------------
@Composable
fun CropCalendarScreen(
    profile: UserProfile,
    tasks: List<CropTask>,
    onBack: () -> Unit,
    onToggleTaskDone: (CropTask) -> Unit,
    onAddTask: (title: String, subtitle: String, dateLabel: String) -> Unit,
    onRemindClick: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newSubtitle by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf("28 Sep") }

    val sortedTasks = remember(tasks) { tasks.sortedBy { it.orderIndex } }
    val activeTask = remember(sortedTasks) { sortedTasks.firstOrNull { !it.completed } ?: sortedTasks.lastOrNull() }
    val completedCount = sortedTasks.count { it.completed }
    val progressFraction = if (sortedTasks.isEmpty()) 0.33f else (completedCount.toFloat() / sortedTasks.size).coerceIn(0.15f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (lang == "ta") "பயிர் நாட்காட்டி" else "Crop calendar",
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onRemindClick)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("crop_calendar_alerts"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.NotificationsNone, contentDescription = "Alerts", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Alerts", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Photographic Samba season hero card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    PhotoAsset(
                        imageKey = "paddy_field",
                        contentDescription = "Samba season paddy",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ForestGreenDeep.copy(alpha = 0.92f),
                                        ForestGreenDeep.copy(alpha = 0.65f),
                                        Color.Transparent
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
                        Surface(shape = CircleShape, color = LimeAccent) {
                            Text(
                                text = "Samba season",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextCharcoal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "${profile.crops.firstOrNull() ?: "Paddy"} · ${profile.landSizeAcres.toInt()} acres",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = CanvasWhite
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Day 45 of 135 · $completedCount of ${sortedTasks.size} stages done",
                                style = MaterialTheme.typography.bodySmall,
                                color = CanvasWhite.copy(alpha = 0.88f)
                            )
                            Spacer(Modifier.height(10.dp))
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
                    }
                }
            }

            // Timeline Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == "ta") "பயிர் கால அட்டவணை" else "Your crop timeline",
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
                        Text("Add task", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                    }
                }
            }

            // Timeline Card
            item {
                ThulirCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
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
                                // Step badge (check / amber bell / numbered circle)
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
                                        task.completed -> Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Done",
                                            tint = colors.forest,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        isCurrent -> Icon(
                                            Icons.Rounded.NotificationsActive,
                                            contentDescription = "Current stage",
                                            tint = TextCharcoal,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        else -> Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.stageTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = task.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = task.dateLabel.substringBefore(" · "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textSecondary
                                    )
                                    if (isCurrent) {
                                        Spacer(Modifier.height(3.dp))
                                        Surface(shape = CircleShape, color = colors.harvestSoft) {
                                            Text(
                                                text = "Today",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.harvestText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (idx < sortedTasks.lastIndex) {
                                HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(start = 46.dp))
                            }
                        }
                    }
                }
            }

            // Bottom action pair: Remind me & Mark done
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThulirOutlinedPillButton(
                        text = "Remind me",
                        onClick = onRemindClick,
                        icon = Icons.Rounded.NotificationsNone,
                        modifier = Modifier.weight(1f),
                        testTag = "crop_calendar_remind"
                    )
                    ThulirPrimaryPillButton(
                        text = "Mark done",
                        onClick = { activeTask?.let(onToggleTaskDone) },
                        icon = Icons.Rounded.Check,
                        modifier = Modifier.weight(1f),
                        testTag = "crop_calendar_mark_done"
                    )
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Add crop task") },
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
                        label = { Text("Target date (e.g. 28 Sep)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            onAddTask(newTitle.trim(), newSubtitle.trim().ifBlank { "Scheduled farm check" }, newDate.trim().ifBlank { "Upcoming" })
                            newTitle = ""
                            newSubtitle = ""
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
