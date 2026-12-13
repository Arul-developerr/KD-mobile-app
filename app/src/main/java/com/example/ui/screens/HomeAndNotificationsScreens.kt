package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.NotificationRecord
import com.example.data.SchemeProgress
import com.example.data.UserProfile
import com.example.ui.components.DeadlinePill
import com.example.ui.components.OfflineBanner
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirLimePillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal

// --- 08 & 08D Home Farm Dashboard ---
@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    schemeProgress: SchemeProgress?,
    unreadCount: Int,
    isOffline: Boolean,
    isAdmin: Boolean,
    onRetrySync: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenWeatherMandi: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenSchemesTab: () -> Unit,
    onOpenPriceCompare: () -> Unit,
    onOpenCreateListing: () -> Unit,
    onOpenMarketCategory: (String) -> Unit,
    onOpenFarmServices: () -> Unit,
    onOpenCropCalendar: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenVoiceAssistant: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val firstName = profile.fullName.substringBefore(" ").ifBlank { "அருள்" }
    val checkedDocsCount = schemeProgress?.checkedDocs?.size ?: 2

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Greeting Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhotoAsset(
                        imageKey = "avatar_arulselvan",
                        contentDescription = "Farmer profile",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, colors.lime, CircleShape)
                            .clickable(onClick = onOpenProfile)
                            .testTag("home_profile_avatar")
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenProfile)
                    ) {
                        Text(
                            text = Bilingual.greeting(lang, if (lang == "ta" && firstName == "Arulselvan") "அருள்" else firstName),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profile.village} · ${profile.district}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }

                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.card)
                                .border(1.dp, colors.cardBorder, CircleShape)
                                .testTag("home_admin_button")
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin dashboard", tint = colors.forest)
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    Box {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(colors.card)
                                .border(1.dp, colors.cardBorder, CircleShape)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsNone, contentDescription = "Notifications", tint = colors.textPrimary)
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(colors.forest)
                            )
                        }
                    }
                }
            }

            if (isOffline) {
                item {
                    OfflineBanner(onRetry = onRetrySync)
                }
            }

            // Hero Weather Card matching Sheet 08 / 08D
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .clickable(onClick = onOpenWeatherMandi)
                        .testTag("home_weather_hero")
                ) {
                    PhotoAsset(
                        imageKey = "weather_hills",
                        contentDescription = "Weather forecast",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xEA143724),
                                    0.58f to Color(0xBB193F2B),
                                    1.0f to Color(0x5510291B)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = LimeAccent
                            ) {
                                Text(
                                    text = Bilingual.pick(lang, "Today", "இன்று"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextCharcoal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Thunderstorm,
                                contentDescription = null,
                                tint = CanvasWhite.copy(alpha = 0.92f),
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "28°C",
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                                color = CanvasWhite
                            )
                            Text(
                                text = Bilingual.pick(lang, "Rain likely after 4 pm", "மாலை 4 மணிக்கு மேல் மழை வாய்ப்பு"),
                                style = MaterialTheme.typography.titleSmall,
                                color = CanvasWhite
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = Bilingual.pick(lang, "Cover harvested grain before rain.", "மழைக்கு முன் அறுவடை செய்த நெல்லை மூடி வைக்கவும்."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CanvasWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // TODAY FOR YOU — Paddy seed support progress card
            item {
                ThulirCard(
                    onClick = { onOpenSchemeDetail("paddy_seed_support") },
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_today_scheme_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "TODAY FOR YOU", "இன்று உங்களுக்கானது"),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                                color = colors.textSecondary
                            )
                            DeadlinePill(Bilingual.pick(lang, "3 days left", "3 நாட்கள் உள்ளன்"))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = Bilingual.pick(lang, "Paddy seed support", "நெல் விதை மானியம்"),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "$checkedDocsCount of 3 documents ready", "3 ஆவணங்களில் $checkedDocsCount தயார்"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = colors.forest, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    Bilingual.pick(lang, "Review", "பார்க்க"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (checkedDocsCount / 3f).coerceIn(0f, 1f) },
                            color = colors.forest,
                            trackColor = colors.cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            // Two Side-by-Side Bento Stat Cards: Mandi price & Schemes
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThulirCard(
                        onClick = onOpenWeatherMandi,
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_mandi_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.TrendingUp, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    Bilingual.pick(lang, "Mandi price", "மண்டி விலை"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "₹2,350/q",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Paddy · ↑ ₹50",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.forest
                            )
                        }
                    }

                    ThulirCard(
                        onClick = onOpenSchemesTab,
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_schemes_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AccountBalance, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    Bilingual.tabSchemes(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                Bilingual.pick(lang, "3 matches", "3 திட்டங்கள்"),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                Bilingual.pick(lang, "1 closing soon", "1 விரைவில் முடிவு"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.harvestText
                            )
                        }
                    }
                }
            }

            // Quick actions 4-up Photographic Grid matching Sheet 08 / 08D
            item {
                Text(
                    text = Bilingual.pick(lang, "Quick actions", "விரைவு செயல்கள்"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile("agro_shop", Bilingual.pick(lang, "Price", "விலை"), onOpenPriceCompare, Modifier.weight(1f), "qa_price")
                    QuickActionTile("tomatoes", Bilingual.pick(lang, "Sell", "விற்க"), onOpenCreateListing, Modifier.weight(1f), "qa_sell")
                    QuickActionTile("dairy_cow", Bilingual.pick(lang, "Cattle", "கால்நடை"), { onOpenMarketCategory("CATTLE") }, Modifier.weight(1f), "qa_cattle")
                    QuickActionTile("paddy_seeds", Bilingual.pick(lang, "Seeds", "விதை"), { onOpenMarketCategory("SEEDS") }, Modifier.weight(1f), "qa_seeds")
                }
            }

            // Secondary Farm Shortcuts Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThulirCard(
                        onClick = onOpenCropCalendar,
                        cornerRadius = 18.dp,
                        modifier = Modifier.weight(1f).testTag("home_calendar_shortcut")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, null, tint = colors.forest, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(Bilingual.pick(lang, "Crop calendar", "பயிர் அட்டவணை"), style = MaterialTheme.typography.labelLarge, color = colors.textPrimary, maxLines = 1)
                                Text("Day 45 of 135", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            }
                        }
                    }
                    ThulirCard(
                        onClick = onOpenFarmServices,
                        cornerRadius = 18.dp,
                        modifier = Modifier.weight(1f).testTag("home_services_shortcut")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.TrendingUp, null, tint = colors.forest, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(Bilingual.pick(lang, "Farm services", "பண்ணை சேவைகள்"), style = MaterialTheme.typography.labelLarge, color = colors.textPrimary, maxLines = 1)
                                Text("Tractors & crews", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Floating Lime "Speak" FAB Pill matching Sheet 08 / 08D
        ThulirLimePillButton(
            text = Bilingual.speak(lang),
            icon = Icons.Rounded.Mic,
            onClick = onOpenVoiceAssistant,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp),
            testTag = "home_speak_fab"
        )
    }
}

@Composable
private fun QuickActionTile(
    imageKey: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colors = LocalThulirColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhotoAsset(
            imageKey = imageKey,
            contentDescription = label,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
            maxLines = 1
        )
    }
}

// --- 09 Notifications Screen ---
@Composable
fun NotificationsScreen(
    notifications: List<NotificationRecord>,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filters = listOf(
        "ALL" to Bilingual.pick(lang, "All", "அனைத்தும்"),
        "SCHEMES" to Bilingual.tabSchemes(lang),
        "WEATHER" to Bilingual.pick(lang, "Weather", "வானிலை"),
        "CHAT" to Bilingual.chat(lang)
    )

    val filtered = if (selectedFilter == "ALL") notifications else notifications.filter { it.category == selectedFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Notifications", "அறிவிப்புகள்"),
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onMarkAllRead)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("notifications_read_all"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.DoneAll, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Read all", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { (key, label) ->
                ThulirBadgeChip(
                    text = label,
                    selected = selectedFilter == key,
                    onClick = { selectedFilter = key }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Today", style = MaterialTheme.typography.titleSmall, color = colors.textSecondary)
            }
            items(filtered.take(3)) { notif ->
                NotificationRowCard(notif)
            }
            if (filtered.size > 3) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Earlier", style = MaterialTheme.typography.titleSmall, color = colors.textSecondary)
                }
                items(filtered.drop(3)) { notif ->
                    NotificationRowCard(notif)
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Settings, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Notification settings", style = MaterialTheme.typography.labelLarge, color = colors.forest)
                }
            }
        }
    }
}

@Composable
private fun NotificationRowCard(notif: NotificationRecord) {
    val colors = LocalThulirColors.current
    val icon = when (notif.category) {
        "SCHEMES" -> Icons.Rounded.Schedule
        "WEATHER" -> Icons.Rounded.WaterDrop
        "MARKET" -> Icons.Rounded.TrendingUp
        "CHAT" -> Icons.Rounded.ChatBubbleOutline
        else -> Icons.Rounded.Bookmark
    }
    ThulirCard(
        selected = !notif.read,
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (!notif.read) colors.limeSoft else colors.warmSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = colors.forest, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(notif.title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(notif.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Text(notif.timeLabel, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        }
    }
}
