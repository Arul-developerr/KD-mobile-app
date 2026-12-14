package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.CropTask
import com.example.data.EligibilityInput
import com.example.data.EligibilityMatch
import com.example.data.NotificationRecord
import com.example.data.SchemeProgress
import com.example.data.SeedCatalog
import com.example.data.UserProfile
import com.example.ui.components.AnimatedRainCloudIcon
import com.example.ui.components.GoldenPaddyStalkArt
import com.example.ui.components.HarvestDeadlineBadge
import com.example.ui.components.MandiSparklineChart
import com.example.ui.components.OfflineBanner
import com.example.ui.components.OrganicWaveBandShape
import com.example.ui.components.PhotoAsset
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirLimePillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.rememberReducedMotion
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors

// --- 08 & 08D Redesigned Home Farm Dashboard (Reference 1, Screen 1) ---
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
    onOpenVoiceAssistant: () -> Unit,
    eligibilityInput: EligibilityInput = EligibilityInput(),
    cropTasks: List<CropTask> = SeedCatalog.defaultCropTasks,
    bottomDockPadding: Dp = 84.dp
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val reducedMotion = rememberReducedMotion()

    val rawFirstName = profile.fullName.substringBefore(" ").ifBlank { "Arul" }
    val greetingName = remember(rawFirstName, lang) {
        when {
            lang == "ta" && rawFirstName.equals("Arulselvan", ignoreCase = true) -> "அருள்"
            rawFirstName.equals("Arulselvan", ignoreCase = true) -> "Arul"
            else -> rawFirstName
        }
    }

    val featuredScheme = remember { SeedCatalog.schemes.first() }
    val totalDocs = featuredScheme.requiredDocs.size.coerceAtLeast(1)
    val checkedDocsCount = (schemeProgress?.checkedDocs?.size ?: 2).coerceIn(0, totalDocs)
    val targetProgress = checkedDocsCount.toFloat() / totalDocs.toFloat()

    var progressStarted by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) progressStarted = true
    }
    val animatedDocProgress by animateFloatAsState(
        targetValue = if (progressStarted) targetProgress else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 550, easing = FastOutSlowInEasing),
        label = "home_doc_progress"
    )

    val todayWeather = remember { SeedCatalog.weather5Day.first() }
    val paddyMandi = remember { SeedCatalog.mandiCommodities.first() }
    val compactMandiPrice = remember(paddyMandi.priceDisplay) {
        paddyMandi.priceDisplay.replace(" / quintal", "/q").replace(" / ", "/")
    }
    val matchingSchemesCount = remember(eligibilityInput) {
        SeedCatalog.schemes.count {
            SeedCatalog.evaluateEligibility(it, eligibilityInput) == EligibilityMatch.ELIGIBLE
        }
    }
    val closingSoonCount = remember {
        SeedCatalog.schemes.count { it.daysLeft <= 7 }
    }
    val completedTasksCount = remember(cropTasks) { cropTasks.count { it.completed } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 10.dp, bottom = bottomDockPadding + 86.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Personalized Tamil Greeting Header
            item(key = "home_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Circular farmer profile photograph with crisp white frame & shadow
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = colors.shadowColor,
                                spotColor = colors.shadowColor
                            )
                            .clip(CircleShape)
                            .background(colors.card)
                            .border(2.dp, CanvasWhite, CircleShape)
                            .thulirPressScale(onClick = onOpenProfile)
                            .testTag("home_profile_avatar")
                    ) {
                        PhotoAsset(
                            imageKey = "avatar_arulselvan",
                            contentDescription = Bilingual.pick(lang, "Farmer profile", "விவசாயி சுயவிவரம்"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenProfile)
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = Bilingual.greeting(lang, greetingName),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = colors.forest,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${profile.village} · ${profile.district}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = Bilingual.pick(lang, "Admin dashboard", "நிர்வாகப் பலகை"),
                                tint = colors.forest,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Box(contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = Bilingual.pick(lang, "Notifications", "அறிவிப்புகள்"),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen)
                                    .border(1.5.dp, colors.warmSurface, CircleShape)
                            )
                        }
                    }
                }
            }

            if (isOffline) {
                item(key = "home_offline") {
                    OfflineBanner(
                        onRetry = onRetrySync,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // 2. Immersive Full-Width Organic Wave Weather Hero
            item(key = "home_weather") {
                StaggeredEntrance(index = 0) {
                    val heroShape = remember { OrganicWaveBandShape(topWaveDp = 18.dp, bottomWaveDp = 22.dp) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(heroShape)
                            .thulirPressScale(scaleDown = 0.985f, onClick = onOpenWeatherMandi)
                            .testTag("home_weather_hero")
                    ) {
                        // Full-width Tamil Nadu paddy field & palm sunrise photograph
                        PhotoAsset(
                            imageKey = "splash_sunrise",
                            contentDescription = Bilingual.pick(lang, "Tamil Nadu paddy field weather", "வானிலை முன்னறிவிப்பு"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Natural deep-green readability gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.00f to DeepGreen.copy(alpha = 0.90f),
                                        0.52f to DeepGreen.copy(alpha = 0.62f),
                                        0.85f to ForestGreen.copy(alpha = 0.22f),
                                        1.00f to Color.Transparent
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.68f to DeepGreen.copy(alpha = 0.30f),
                                        1.0f to DeepGreen.copy(alpha = 0.68f)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 30.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${todayWeather.tempC}°C",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 42.sp,
                                        lineHeight = 46.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = CanvasWhite
                                )
                                Spacer(Modifier.width(14.dp))
                                AnimatedRainCloudIcon(
                                    tint = CanvasWhite,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "Rain likely after 4 pm",
                                    "மாலை 4 மணிக்கு மேல் மழை வாய்ப்பு"
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CanvasWhite
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "Cover harvested grain",
                                    "அறுவடை செய்த நெல்லை மூடி வைக்கவும்"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CanvasWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // 3. Today for you — Elevated white card with overlapping golden paddy stalks
            item(key = "home_today_scheme") {
                StaggeredEntrance(index = 1) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = Bilingual.pick(lang, "Today for you", "இன்று உங்களுக்கானது"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(10.dp))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            ThulirElevatedCard(
                                cornerRadius = 24.dp,
                                elevation = 10.dp,
                                onClick = { onOpenSchemeDetail(featuredScheme.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_today_scheme_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .padding(start = 18.dp, top = 16.dp, bottom = 18.dp, end = 6.dp)
                                ) {
                                    HarvestDeadlineBadge(
                                        text = Bilingual.pick(
                                            lang,
                                            "${featuredScheme.daysLeft} days left",
                                            "${featuredScheme.daysLeft} நாட்கள்"
                                        )
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = Bilingual.pick(lang, featuredScheme.titleEn, featuredScheme.titleTa),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            "$checkedDocsCount of $totalDocs documents ready",
                                            "$totalDocs ஆவணங்களில் $checkedDocsCount தயார்"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    // Smooth animated pill progress bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(colors.cardBorder.copy(alpha = 0.65f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedDocProgress.coerceIn(0.05f, 1f))
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(ForestGreen, Color(0xFF4CA944), FreshLime)
                                                    )
                                                )
                                        )
                                    }
                                }
                            }

                            // Overlapping realistic golden paddy cutout emerging along the right card edge
                            GoldenPaddyStalkArt(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 10.dp, y = (-4).dp)
                                    .size(width = 132.dp, height = 162.dp)
                            )
                        }
                    }
                }
            }

            // 4. Two-Column Bento Dashboard: Mandi Price Sparkline + Matching Schemes Count
            item(key = "home_bento_row") {
                StaggeredEntrance(index = 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mandi Price Bento Card with Green Sparkline
                        ThulirElevatedCard(
                            onClick = onOpenWeatherMandi,
                            cornerRadius = 22.dp,
                            elevation = 8.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(122.dp)
                                .testTag("home_mandi_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 15.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = colors.forest,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = Bilingual.pick(lang, "Mandi price", "மண்டி விலை"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = compactMandiPrice,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )

                                MandiSparklineChart(
                                    points = paddyMandi.trendPoints,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp)
                                )
                            }
                        }

                        // Matching Schemes Count Bento Card
                        ThulirElevatedCard(
                            onClick = onOpenSchemesTab,
                            cornerRadius = 22.dp,
                            elevation = 8.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(122.dp)
                                .testTag("home_schemes_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 15.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Layers,
                                        contentDescription = null,
                                        tint = colors.forest,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = Bilingual.tabSchemes(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            "$matchingSchemesCount matches",
                                            "$matchingSchemesCount பொருத்தம்"
                                        ),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "$closingSoonCount closing soon",
                                        "$closingSoonCount விரைவில் முடிவு"
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.forest,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 5. Quick Actions — 4-Column Realistic Photographic Cards
            item(key = "home_quick_actions") {
                StaggeredEntrance(index = 3) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = Bilingual.pick(lang, "Quick actions", "விரைவு செயல்கள்"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionPhotoCard(
                                imageKey = "agro_shop",
                                label = Bilingual.pick(lang, "Price", "விலை"),
                                onClick = onOpenPriceCompare,
                                modifier = Modifier.weight(1f),
                                testTag = "qa_price"
                            )
                            QuickActionPhotoCard(
                                imageKey = "tomatoes",
                                label = Bilingual.pick(lang, "Sell", "விற்க"),
                                onClick = onOpenCreateListing,
                                modifier = Modifier.weight(1f),
                                testTag = "qa_sell"
                            )
                            QuickActionPhotoCard(
                                imageKey = "dairy_cow",
                                label = Bilingual.pick(lang, "Cattle", "கால்நடை"),
                                onClick = { onOpenMarketCategory("CATTLE") },
                                modifier = Modifier.weight(1f),
                                testTag = "qa_cattle"
                            )
                            QuickActionPhotoCard(
                                imageKey = "paddy_seeds",
                                label = Bilingual.pick(lang, "Seeds", "விதை"),
                                onClick = { onOpenMarketCategory("SEEDS") },
                                modifier = Modifier.weight(1f),
                                testTag = "qa_seeds"
                            )
                        }
                    }
                }
            }

            // 6. Preserved Crop Calendar & Farm Services Shortcuts
            item(key = "home_farm_shortcuts") {
                StaggeredEntrance(index = 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThulirElevatedCard(
                            onClick = onOpenCropCalendar,
                            cornerRadius = 20.dp,
                            elevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_calendar_shortcut")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.selectedCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = colors.forest,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Bilingual.pick(lang, "Crop calendar", "பயிர் அட்டவணை"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            "$completedTasksCount/${cropTasks.size} stages done",
                                            "$completedTasksCount/${cropTasks.size} நிலைகள்"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        ThulirElevatedCard(
                            onClick = onOpenFarmServices,
                            cornerRadius = 20.dp,
                            elevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_services_shortcut")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.selectedCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Agriculture,
                                        contentDescription = null,
                                        tint = colors.forest,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Bilingual.pick(lang, "Farm services", "பண்ணை சேவைகள்"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = Bilingual.pick(lang, "Tractors & crews", "டிராக்டர் & குழு"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Centered Fresh Lime "Speak" Pill Button floating cleanly above the bottom dock (Reference 1, Screen 1)
        ThulirLimePillButton(
            text = Bilingual.speak(lang),
            icon = Icons.Outlined.Mic,
            onClick = onOpenVoiceAssistant,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomDockPadding + 10.dp),
            testTag = "home_speak_fab"
        )
    }
}

@Composable
private fun QuickActionPhotoCard(
    imageKey: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        elevation = 6.dp,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PhotoAsset(
                imageKey = imageKey,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
                    Text(
                        Bilingual.pick(lang, "Read all", "அனைத்தும் படித்தது"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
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
                Text(
                    Bilingual.pick(lang, "Today", "இன்று"),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textSecondary
                )
            }
            items(filtered.take(3)) { notif ->
                NotificationRowCard(notif)
            }
            if (filtered.size > 3) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        Bilingual.pick(lang, "Earlier", "முந்தையவை"),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textSecondary
                    )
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
                    Text(
                        Bilingual.pick(lang, "Notification settings", "அறிவிப்பு அமைப்புகள்"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.forest
                    )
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
