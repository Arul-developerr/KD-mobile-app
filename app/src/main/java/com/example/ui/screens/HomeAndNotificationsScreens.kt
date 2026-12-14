package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Bilingual
import com.example.data.CropTask
import com.example.data.EligibilityInput
import com.example.data.EligibilityMatch
import com.example.data.LiveWeatherReport
import com.example.data.LiveWeatherService
import com.example.data.MandiFieldData
import com.example.data.NotificationRecord
import com.example.data.SchemeProgress
import com.example.data.SeedCatalog
import com.example.data.UserProfile
import com.example.ui.buddy.safeFarmerFirstName
import com.example.ui.components.AnimatedRainCloudIcon
import com.example.ui.components.HarvestDeadlineBadge
import com.example.ui.components.MandiSparklineChart
import com.example.ui.components.OfflineBanner
import com.example.ui.components.OrganicWaveBandShape
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirLimePillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.photoResForKey
import com.example.ui.components.rememberReducedMotion
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.NotoSansTamilFontFamily

// --- 08 & 08D Reconstructed Premium Home Farm Dashboard ---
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
    cropTasks: List<CropTask> = emptyList(),
    liveWeather: LiveWeatherReport = LiveWeatherService.imdFallbackBulletin(profile.district.ifBlank { "Nagapattinam" }),
    isWeatherRefreshing: Boolean = false,
    onRefreshWeather: () -> Unit = {},
    bottomDockPadding: Dp = 104.dp
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val reducedMotion = rememberReducedMotion()

    // Strictly sanitize account/profile name — never displays "Noaccount!", "null", etc.
    val validFirstName = remember(profile.fullName) {
        safeFarmerFirstName(profile.fullName)
    }
    val greetingDisplayName = remember(validFirstName, lang) {
        when {
            validFirstName == null -> null
            lang == "ta" && validFirstName.equals("Arulselvan", ignoreCase = true) -> "அருள்"
            validFirstName.equals("Arulselvan", ignoreCase = true) -> "Arul"
            else -> validFirstName
        }
    }

    val featuredScheme = remember { SeedCatalog.schemes.first() }
    val totalDocs = featuredScheme.requiredDocs.size.coerceAtLeast(1)
    // Store readiness flags only; never assume "2 of 3" or "3 of 3" before the user checks items.
    val checkedDocsCount = (schemeProgress?.checkedDocs?.size ?: 0).coerceIn(0, totalDocs)
    val targetProgress = checkedDocsCount.toFloat() / totalDocs.toFloat()

    var progressStarted by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) progressStarted = true
    }
    val animatedDocProgress by animateFloatAsState(
        targetValue = if (progressStarted) targetProgress else 0f,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else 560,
            easing = FastOutSlowInEasing
        ),
        label = "home_doc_progress"
    )

    // Verified Home market reference (Source R7: Nagapattinam Uzhavar Sandhai Tomato, Deshi)
    val homeMandiRef = remember { MandiFieldData.homeTomatoReference }
    val compactMandiPrice = remember(homeMandiRef) { "₹28/kg" }
    val homeMandiChange = remember(homeMandiRef) {
        homeMandiRef.verifiedDailyChangeLabel() ?: "14 Dec · R7"
    }
    val homeMandiTrend = remember { listOf(30.5f, 28.0f) }

    val matchingSchemesCount = remember(eligibilityInput) {
        SeedCatalog.schemes.count {
            SeedCatalog.evaluateEligibility(it, eligibilityInput) == EligibilityMatch.ELIGIBLE
        }
    }
    val completedTasksCount = remember(cropTasks) { cropTasks.count { it.completed } }
    val locationLabel = remember(profile.village, profile.district) {
        val v = profile.village.trim()
        val d = profile.district.trim().ifBlank { "Nagapattinam" }
        if (v.isBlank() || v.equals(d, ignoreCase = true)) d else "$v · $d"
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .testTag("home_dashboard_root")
    ) {
        val isCompactWidth = maxWidth < 360.dp
        val pagePadding = 16.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .testTag("home_scroll_list"),
            contentPadding = PaddingValues(
                top = 10.dp,
                bottom = bottomDockPadding + 104.dp
            )
        ) {
            // 1. Premium Personalized Profile Header
            item(key = "home_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = pagePadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 48dp circular farmer portrait with thin premium Forest Green border
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = Color(0x3614271A),
                                spotColor = Color(0x5214271A)
                            )
                            .clip(CircleShape)
                            .background(CanvasWhite)
                            .border(1.75.dp, ForestGreen.copy(alpha = 0.78f), CircleShape)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .thulirPressScale(onClick = onOpenProfile)
                            .testTag("home_profile_avatar")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_farmer_portrait),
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
                        // Mixed Tamil + English ExtraBold (800) Greeting — never shows "Noaccount!"
                        val greetingAnnotated = remember(greetingDisplayName) {
                            buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontFamily = NotoSansTamilFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                ) {
                                    append("வணக்கம்")
                                }
                                if (greetingDisplayName != null) {
                                    val isTamilName = greetingDisplayName.any { it in '\u0B80'..'\u0BFF' }
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = if (isTamilName) NotoSansTamilFontFamily else ManropeFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append(", $greetingDisplayName!")
                                    }
                                } else {
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append("!")
                                    }
                                }
                            }
                        }

                        Text(
                            text = greetingAnnotated,
                            fontSize = if (isCompactWidth) 21.sp else 24.sp,
                            lineHeight = if (isCompactWidth) 27.sp else 30.sp,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("home_greeting_text")
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = locationLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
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
                                tint = ForestGreen,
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
                                    .size(10.dp)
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
                    Spacer(Modifier.height(10.dp))
                    OfflineBanner(
                        onRetry = onRetrySync,
                        modifier = Modifier.padding(horizontal = pagePadding)
                    )
                }
            }

            // 2. Immersive Full-Width Sunrise Paddy Weather Hero (Crisp Unblurred Photography)
            item(key = "home_weather") {
                Spacer(Modifier.height(10.dp))
                StaggeredEntrance(index = 0) {
                    val heroShape = remember {
                        OrganicWaveBandShape(topWaveDp = 20.dp, bottomWaveDp = 24.dp)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(228.dp)
                            .clip(heroShape)
                            .thulirPressScale(scaleDown = 0.985f, onClick = onOpenWeatherMandi)
                            .testTag("home_weather_hero")
                    ) {
                        // High-resolution unblurred Tamil Nadu paddy fields & morning sunrise photo
                        Image(
                            painter = painterResource(id = R.drawable.img_home_weather_hero),
                            contentDescription = Bilingual.pick(
                                lang,
                                "Tamil Nadu paddy field weather",
                                "வானிலை முன்னறிவிப்பு"
                            ),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Left-only dark emerald gradient overlay — keeps right sunrise & palms vivid
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.00f to Color(0xE0042B18),
                                        0.34f to Color(0xA8064D2B),
                                        0.56f to Color(0x36064D2B),
                                        0.74f to Color.Transparent,
                                        1.00f to Color.Transparent
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 24.dp,
                                    bottom = 28.dp
                                ),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = liveWeather.primaryTempDisplay(),
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontSize = if (liveWeather.isLive) {
                                                if (isCompactWidth) 42.sp else 48.sp
                                            } else {
                                                if (isCompactWidth) 32.sp else 38.sp
                                            },
                                            lineHeight = if (isCompactWidth) 42.sp else 50.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            shadow = Shadow(
                                                color = Color(0x66021A0E),
                                                offset = Offset(0f, 2f),
                                                blurRadius = 6f
                                            )
                                        ),
                                        color = CanvasWhite,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.testTag("home_weather_temp")
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    AnimatedRainCloudIcon(
                                        tint = CanvasWhite,
                                        modifier = Modifier.size(if (isCompactWidth) 36.dp else 44.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0x99042B18))
                                        .clickable(onClick = onRefreshWeather)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("home_weather_status_pill")
                                ) {
                                    Text(
                                        text = when {
                                            isWeatherRefreshing -> Bilingual.pick(lang, "Updating…", "புதுப்பிக்கிறது…")
                                            liveWeather.isLive -> Bilingual.pick(lang, "Live · ${liveWeather.retrievedAtLabel}", "நேரலை · ${liveWeather.retrievedAtLabel}")
                                            else -> Bilingual.pick(lang, "IMD 43347 · 13 Dec", "IMD 43347 · 13 டிச")
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FreshLime,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    liveWeather.conditionEn,
                                    liveWeather.conditionTa
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = if (isCompactWidth) 16.sp else 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    shadow = Shadow(
                                        color = Color(0x66021A0E),
                                        offset = Offset(0f, 1.5f),
                                        blurRadius = 4f
                                    )
                                ),
                                color = CanvasWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    liveWeather.advisoryEn,
                                    liveWeather.advisoryTa
                                ),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    shadow = Shadow(
                                        color = Color(0x55021A0E),
                                        offset = Offset(0f, 1f),
                                        blurRadius = 3f
                                    )
                                ),
                                color = CanvasWhite.copy(alpha = 0.94f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Today for you — Elevated White Card + Realistic Transparent Golden Paddy Cutout
            item(key = "home_today_scheme") {
                Spacer(Modifier.height(14.dp))
                StaggeredEntrance(index = 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = pagePadding)
                    ) {
                        Text(
                            text = Bilingual.pick(lang, "Today for you", "இன்று உங்களுக்கானது"),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(12.dp))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            ThulirElevatedCard(
                                cornerRadius = 24.dp,
                                elevation = 12.dp,
                                onClick = { onOpenSchemeDetail(featuredScheme.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_today_scheme_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(if (isCompactWidth) 0.68f else 0.66f)
                                        .padding(
                                            start = 16.dp,
                                            top = 16.dp,
                                            bottom = 18.dp,
                                            end = 8.dp
                                        )
                                ) {
                                    HarvestDeadlineBadge(
                                        text = Bilingual.pick(
                                            lang,
                                            featuredScheme.noticeStatusEn,
                                            featuredScheme.noticeStatusTa
                                        )
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            featuredScheme.titleEn,
                                            featuredScheme.titleTa
                                        ),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 19.sp,
                                            lineHeight = 24.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            "$checkedDocsCount of $totalDocs documents ready",
                                            "$totalDocs ஆவணங்களில் $checkedDocsCount தயார்"
                                        ),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    // Thick rounded animated progress bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (colors.isDark) colors.cardBorder else Color(0xFFEBE8DE)
                                            )
                                    ) {
                                        if (animatedDocProgress > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(animatedDocProgress.coerceIn(0.06f, 1f))
                                                    .fillMaxHeight()
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(ForestGreen, Color(0xFF56B038), FreshLime)
                                                        )
                                                    )
                                            )
                                        }
                                    }
                                }
                            }

                            // Realistic photographed transparent golden paddy ear cutout overlapping right edge
                            Image(
                                painter = painterResource(id = R.drawable.img_home_paddy_cutout),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(
                                        x = if (isCompactWidth) 10.dp else 14.dp,
                                        y = (-4).dp
                                    )
                                    .size(
                                        width = if (isCompactWidth) 124.dp else 148.dp,
                                        height = if (isCompactWidth) 142.dp else 166.dp
                                    )
                            )
                        }
                    }
                }
            }

            // 4. Two Equal-Width, Equal-Height Elevated Bento Cards: Mandi Price & Schemes
            item(key = "home_bento_row") {
                Spacer(Modifier.height(14.dp))
                StaggeredEntrance(index = 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = pagePadding)
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // MANDI PRICE BENTO CARD
                        ThulirElevatedCard(
                            onClick = onOpenWeatherMandi,
                            cornerRadius = 24.dp,
                            elevation = 10.dp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .defaultMinSize(minHeight = 140.dp)
                                .testTag("home_mandi_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = Bilingual.pick(lang, "Tomato · R7", "தக்காளி · R7"),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = compactMandiPrice,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = if (isCompactWidth) 21.sp else 26.sp,
                                        lineHeight = if (isCompactWidth) 26.sp else 30.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = homeMandiChange,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.harvestText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MandiSparklineChart(
                                        points = homeMandiTrend,
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(30.dp)
                                    )
                                }
                            }
                        }

                        // SCHEMES BENTO CARD
                        ThulirElevatedCard(
                            onClick = onOpenSchemesTab,
                            cornerRadius = 24.dp,
                            elevation = 10.dp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .defaultMinSize(minHeight = 140.dp)
                                .testTag("home_schemes_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Layers,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = Bilingual.tabSchemes(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            "$matchingSchemesCount topics",
                                            "$matchingSchemesCount தலைப்புகள்"
                                        ),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = if (isCompactWidth) 19.sp else 24.sp,
                                            lineHeight = if (isCompactWidth) 24.sp else 28.sp,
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
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(HarvestYellow)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = Bilingual.pick(
                                            lang,
                                            "Verify notice locally",
                                            "அறிவிப்பைச் சரிபார்க்கவும்"
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = ForestGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Quick Actions — 4 Equally Sized Realistic Photographic Tiles
            item(key = "home_quick_actions") {
                Spacer(Modifier.height(24.dp))
                StaggeredEntrance(index = 3) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = pagePadding)
                    ) {
                        Text(
                            text = Bilingual.pick(lang, "Quick actions", "விரைவு செயல்கள்"),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionPhotoCard(
                                imageKey = "qa_price",
                                label = Bilingual.pick(lang, "Price", "விலை"),
                                isCompact = isCompactWidth,
                                onClick = onOpenPriceCompare,
                                modifier = Modifier.weight(1f),
                                testTag = "qa_price"
                            )
                            QuickActionPhotoCard(
                                imageKey = "qa_sell",
                                label = Bilingual.pick(lang, "Sell", "விற்க"),
                                isCompact = isCompactWidth,
                                onClick = onOpenCreateListing,
                                modifier = Modifier.weight(1f),
                                testTag = "qa_sell"
                            )
                            QuickActionPhotoCard(
                                imageKey = "qa_cattle",
                                label = Bilingual.pick(lang, "Cattle", "கால்நடை"),
                                isCompact = isCompactWidth,
                                onClick = { onOpenMarketCategory("CATTLE") },
                                modifier = Modifier.weight(1f),
                                testTag = "qa_cattle"
                            )
                            QuickActionPhotoCard(
                                imageKey = "qa_seeds",
                                label = Bilingual.pick(lang, "Seeds", "விதை"),
                                isCompact = isCompactWidth,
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
                Spacer(Modifier.height(24.dp))
                StaggeredEntrance(index = 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = pagePadding)
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThulirElevatedCard(
                            onClick = onOpenCropCalendar,
                            cornerRadius = 24.dp,
                            elevation = 8.dp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("home_calendar_shortcut")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 68.dp)
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colors.selectedCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Bilingual.pick(lang, "Crop calendar", "பயிர் அட்டவணை"),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (cropTasks.isEmpty()) {
                                            Bilingual.pick(lang, "Set sowing date", "விதைப்பு தேதி அமை")
                                        } else {
                                            Bilingual.pick(
                                                lang,
                                                "$completedTasksCount/${cropTasks.size} stages done",
                                                "$completedTasksCount/${cropTasks.size} நிலைகள்"
                                            )
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        ThulirElevatedCard(
                            onClick = onOpenFarmServices,
                            cornerRadius = 24.dp,
                            elevation = 8.dp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("home_services_shortcut")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 68.dp)
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colors.selectedCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Agriculture,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Bilingual.pick(lang, "Farm services", "பண்ணை சேவைகள்"),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = Bilingual.pick(lang, "Tractors & crews", "டிராக்டர் & குழு"),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Extra safe-area clearance so all content scrolls cleanly above Speak button & floating dock
            item(key = "home_bottom_safe_spacer") {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(16.dp)
                )
            }
        }

        // Centered Fresh Lime "Speak" Pill Button floating cleanly above the floating navigation dock
        ThulirLimePillButton(
            text = Bilingual.speak(lang),
            icon = Icons.Outlined.Mic,
            onClick = onOpenVoiceAssistant,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = bottomDockPadding + 10.dp),
            testTag = "home_speak_fab"
        )
    }
}

@Composable
private fun QuickActionPhotoCard(
    imageKey: String,
    label: String,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        elevation = 8.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 112.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = photoResForKey(imageKey)),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (isCompact) 12.5.sp else 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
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
