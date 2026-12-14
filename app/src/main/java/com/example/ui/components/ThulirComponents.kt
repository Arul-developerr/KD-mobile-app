package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Bilingual
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.LocalTtsSpeaker
import com.example.ui.theme.TextCharcoal

enum class MainTab {
    HOME, SCHEMES, MARKET, COMMUNITY, FARM
}

@DrawableRes
fun photoResForKey(imageKey: String): Int = when (imageKey) {
    "splash_sunrise" -> R.drawable.img_splash_sunrise
    "welcome_schemes" -> R.drawable.img_welcome_schemes
    "welcome_community" -> R.drawable.img_welcome_community
    "welcome_market" -> R.drawable.img_welcome_market
    "tomatoes" -> R.drawable.img_tomatoes
    "paddy_seeds" -> R.drawable.img_paddy_seeds
    "dairy_cow" -> R.drawable.img_dairy_cow
    "paddy_field" -> R.drawable.img_paddy_field
    "agro_shop" -> R.drawable.img_agro_shop
    // img_farm_banner.jpg has a baked-in circular avatar; use clean sunlit sunrise landscape instead
    "farm_banner" -> R.drawable.img_splash_sunrise
    "weather_hills" -> R.drawable.img_weather_hills
    "tractor" -> R.drawable.img_tractor
    "banana" -> R.drawable.img_banana
    "coconut" -> R.drawable.img_coconut
    "vegetables" -> R.drawable.img_vegetables
    "avatar_arulselvan" -> R.drawable.img_avatar_arulselvan
    "avatar_ravi" -> R.drawable.img_avatar_ravi
    // img_avatar_kumar.jpg has an empty white upper half; use clean elder farmer portrait
    "avatar_kumar" -> R.drawable.img_avatar_ravi
    else -> R.drawable.img_paddy_field
}

@Composable
fun PhotoAsset(
    imageKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Box(modifier = modifier.clip(androidx.compose.ui.graphics.RectangleShape)) {
        Image(
            painter = painterResource(id = photoResForKey(imageKey)),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier
                .matchParentSize()
                .let { base ->
                    base.then(
                        Modifier.graphicsLayer {
                            when (imageKey) {
                                "splash_sunrise", "farm_banner" -> {
                                    scaleX = 1.15f
                                    scaleY = 1.15f
                                    translationY = size.height * 0.06f
                                }
                                "weather_hills" -> {
                                    scaleX = 1.75f
                                    scaleY = 1.75f
                                    translationY = size.height * 0.34f
                                }
                                "tractor" -> {
                                    scaleX = 1.24f
                                    scaleY = 1.24f
                                    translationX = -size.width * 0.09f
                                    translationY = -size.height * 0.09f
                                }
                                "avatar_arulselvan" -> {
                                    scaleX = 2.05f
                                    scaleY = 2.05f
                                    translationX = -size.width * 0.32f
                                    translationY = -size.height * 0.22f
                                }
                                "avatar_ravi" -> {
                                    scaleX = 1.38f
                                    scaleY = 1.38f
                                    translationX = -size.width * 0.14f
                                    translationY = -size.height * 0.14f
                                }
                                "avatar_kumar" -> {
                                    scaleX = 1.48f
                                    scaleY = 1.48f
                                    translationX = -size.width * 0.16f
                                    translationY = -size.height * 0.12f
                                }
                                "banana" -> {
                                    scaleX = 2.15f
                                    scaleY = 2.15f
                                    translationX = -size.width * 0.42f
                                    translationY = -size.height * 0.52f
                                }
                                "coconut" -> {
                                    scaleX = 2.10f
                                    scaleY = 2.10f
                                    translationX = -size.width * 0.34f
                                    translationY = -size.height * 0.50f
                                }
                                "vegetables" -> {
                                    scaleX = 2.15f
                                    scaleY = 2.15f
                                    translationX = size.width * 0.18f
                                    translationY = -size.height * 0.52f
                                }
                                "welcome_schemes", "welcome_community", "welcome_market" -> {
                                    scaleX = 1.24f
                                    scaleY = 1.24f
                                    translationY = -size.height * 0.11f
                                }
                            }
                        }
                    )
                }
        )
    }
}

@Composable
fun ThulirSproutMark(size: Dp = 44.dp, cornerRadius: Dp = 14.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(listOf(Color(0xFF26834F), ForestGreen, ForestGreenDeep))
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.64f)) {
            val w = this.size.width
            val h = this.size.height
            // Stem
            drawLine(
                color = CanvasWhite,
                start = Offset(w * 0.50f, h * 0.85f),
                end = Offset(w * 0.50f, h * 0.45f),
                strokeWidth = w * 0.08f
            )
            // Left white leaf
            val leftLeaf = Path().apply {
                moveTo(w * 0.50f, h * 0.60f)
                cubicTo(w * 0.24f, h * 0.60f, w * 0.10f, h * 0.42f, w * 0.12f, h * 0.20f)
                cubicTo(w * 0.34f, h * 0.20f, w * 0.50f, h * 0.36f, w * 0.50f, h * 0.60f)
                close()
            }
            drawPath(leftLeaf, color = CanvasWhite)
            // Right fresh lime leaf
            val rightLeaf = Path().apply {
                moveTo(w * 0.50f, h * 0.56f)
                cubicTo(w * 0.50f, h * 0.30f, w * 0.68f, h * 0.12f, w * 0.90f, h * 0.12f)
                cubicTo(w * 0.90f, h * 0.38f, w * 0.74f, h * 0.56f, w * 0.50f, h * 0.56f)
                close()
            }
            drawPath(rightLeaf, color = LimeAccent)
        }
    }
}

@Composable
fun ThulirPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String = "primary_pill_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 550f),
        label = "btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ForestGreen,
            contentColor = CanvasWhite,
            disabledContainerColor = Color(0xFFDCDAD1),
            disabledContentColor = Color(0xFF7B8077)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 52.dp)
            .testTag(testTag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ThulirLimePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "lime_pill_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 550f),
        label = "lime_btn_scale"
    )
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 1.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = LimeAccent,
            contentColor = TextCharcoal
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 13.dp),
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun ThulirOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "outlined_pill_button"
) {
    val colors = LocalThulirColors.current
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(1.dp, colors.cardBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.card,
            contentColor = colors.textPrimary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .testTag(testTag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ThulirDestructivePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "destructive_pill_button"
) {
    val colors = LocalThulirColors.current
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.error,
            contentColor = CanvasWhite
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .testTag(testTag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ThulirTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    listenText: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val speak = LocalTtsSpeaker.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_bar_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }

        Text(
            text = title,
            style = if (onBack == null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (trailing != null) {
            trailing()
        } else if (listenText != null) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { speak(listenText) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("top_bar_listen"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = Bilingual.listen(lang),
                    tint = colors.forest,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = Bilingual.listen(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
fun ThulirSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.card,
        shadowElevation = if (colors.isDark) 2.dp else 5.dp,
        border = BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth()
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTag}_mic")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = "Voice search",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(26.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
fun VerifiedPill(label: String? = null) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.selectedCard)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = colors.forest,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label ?: Bilingual.verified(lang),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.forest
        )
    }
}

@Composable
fun MentorPill() {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.harvestSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            tint = colors.harvestText,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = Bilingual.mentor(lang),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.harvestText
        )
    }
}

@Composable
fun DeadlinePill(text: String) {
    val colors = LocalThulirColors.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.harvestSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.Schedule,
            contentDescription = null,
            tint = colors.harvestText,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.harvestText
        )
    }
}

@Composable
fun OfflineBanner(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.harvestSoft)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = colors.harvestText,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = Bilingual.offlineBanner(lang),
            style = MaterialTheme.typography.labelMedium,
            color = colors.harvestText,
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onRetry)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("offline_retry_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Refresh,
                contentDescription = Bilingual.retry(lang),
                tint = colors.forest,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = Bilingual.retry(lang),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.forest
            )
        }
    }
}

@Composable
fun ShimmerListingPlaceholder(modifier: Modifier = Modifier) {
    val colors = LocalThulirColors.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(750, easing = LinearEasing), RepeatMode.Reverse),
        label = "shimmer_alpha"
    )
    val shimmerColor = colors.cardBorder.copy(alpha = alpha)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(shimmerColor)
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(18.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(shimmerColor)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.38f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(shimmerColor)
            )
        }
    }
}

@Composable
fun EmptySavedIllustration(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(colors.limeSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.BookmarkBorder,
                contentDescription = null,
                tint = colors.forest,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(24.dp))
        ThulirPrimaryPillButton(
            text = actionLabel,
            onClick = onAction,
            modifier = Modifier.fillMaxWidth(),
            testTag = "empty_state_action"
        )
    }
}

@Composable
fun ThulirBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    ThulirFloatingDock(
        selectedTab = selectedTab,
        onSelectTab = onSelectTab
    )
}

@Composable
fun ThulirNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val items = listOf(
        Triple(MainTab.HOME, Bilingual.tabHome(lang), Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(MainTab.SCHEMES, Bilingual.tabSchemes(lang), Icons.Rounded.AccountBalance to Icons.Outlined.AccountBalance),
        Triple(MainTab.MARKET, Bilingual.tabMarket(lang), Icons.Rounded.Storefront to Icons.Outlined.Storefront),
        Triple(MainTab.COMMUNITY, Bilingual.tabCommunity(lang), Icons.Rounded.Group to Icons.Outlined.Group),
        Triple(MainTab.FARM, Bilingual.tabFarm(lang), Icons.Rounded.Eco to Icons.Outlined.Eco)
    )

    NavigationRail(
        containerColor = colors.card,
        header = {
            Spacer(Modifier.height(12.dp))
            ThulirSproutMark(size = 40.dp, cornerRadius = 12.dp)
            Spacer(Modifier.height(12.dp))
        }
    ) {
        items.forEach { (tab, label, iconPair) ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) iconPair.first else iconPair.second,
                        contentDescription = label
                    )
                },
                label = { Text(label, maxLines = 1) }
            )
        }
    }
}

@Composable
fun ThulirCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 22.dp,
    content: @Composable () -> Unit
) {
    val colors = LocalThulirColors.current
    val bg = if (selected) colors.selectedCard else colors.card
    val border = if (selected) colors.forest else colors.cardBorder

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = bg,
        shadowElevation = if (colors.isDark) 2.dp else 4.dp,
        border = BorderStroke(if (selected) 1.5.dp else 0.8.dp, border),
        modifier = if (onClick != null) {
            modifier.clip(RoundedCornerShape(cornerRadius)).thulirPressScale(onClick = onClick)
        } else {
            modifier
        }
    ) {
        content()
    }
}

@Composable
fun ThulirBadgeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    ThulirLimeFilterChip(
        text = text,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        testTag = testTag
    )
}
