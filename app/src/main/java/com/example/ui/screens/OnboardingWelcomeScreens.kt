package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalTtsSpeaker
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.NotoSansTamilFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Exact approved onboarding design tokens
private val OnboardingCream = Color(0xFFFFF9ED)
private val OnboardingPrimaryGreen = Color(0xFF004D25)
private val OnboardingHeadingGreen = Color(0xFF003D20)
private val OnboardingLogoBg = Color(0xFF00552A)
private val OnboardingLimeAccent = Color(0xFFC6ED43)
private val OnboardingWaveHighlight = Color(0xFFD9F45B)
private val OnboardingInactiveDot = Color(0xFFD3E69B)
private val OnboardingBodyText = Color(0xFF171A16)
private val OnboardingWhite = Color(0xFFFFFFFF)

private data class OnboardingSlideSpec(
    val id: String,
    @DrawableRes val heroRes: Int,
    @DrawableRes val cutoutRes: Int,
    val heroAlignment: Alignment,
    val cutoutWidthFraction: Float,
    val cutoutHeightDp: Dp,
    val cutoutOffsetX: Dp,
    val cutoutOffsetY: Dp,
    val headingEn: String,
    val headingTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val ctaEn: String,
    val ctaTa: String,
    val heroContentDescEn: String,
    val heroContentDescTa: String
)

private val OnboardingSlides = listOf(
    OnboardingSlideSpec(
        id = "schemes",
        heroRes = R.drawable.img_welcome_schemes,
        cutoutRes = R.drawable.img_home_paddy_cutout,
        heroAlignment = BiasAlignment(-0.06f, -0.34f),
        cutoutWidthFraction = 0.44f,
        cutoutHeightDp = 152.dp,
        cutoutOffsetX = (-8).dp,
        cutoutOffsetY = 0.dp,
        headingEn = "Find support\nfor your farm",
        headingTa = "உங்கள் விவசாயத்திற்கு\nஆதரவு பெறுங்கள்",
        descriptionEn = "See schemes that match your farm and get deadline reminders.",
        descriptionTa = "உங்களுக்கான அரசு திட்டங்களை அறிந்து, கடைசித் தேதிக்கு முன் நினைவூட்டல் பெறுங்கள்.",
        ctaEn = "Continue",
        ctaTa = "தொடரவும்",
        heroContentDescEn = "Tamil Nadu farmer checking government schemes on smartphone in green paddy field",
        heroContentDescTa = "பசுமை நெல் வயலில் கைபேசியில் அரசு திட்டங்களைப் பார்க்கும் தமிழ்நாடு விவசாயி"
    ),
    OnboardingSlideSpec(
        id = "community",
        heroRes = R.drawable.img_welcome_community,
        cutoutRes = R.drawable.img_onboarding_leaves_cutout,
        heroAlignment = BiasAlignment(0.0f, -0.30f),
        cutoutWidthFraction = 0.43f,
        cutoutHeightDp = 132.dp,
        cutoutOffsetX = 6.dp,
        cutoutOffsetY = (-4).dp,
        headingEn = "Learn from\nother farmers",
        headingTa = "மற்ற விவசாயிகளிடம்\nகற்றுக்கொள்ளுங்கள்",
        descriptionEn = "Share crop photos, ask questions and get advice from growers.",
        descriptionTa = "பயிர்களின் படங்களைப் பகிர்ந்து, கேள்விகள் கேட்டு அனுபவமுள்ள விவசாயிகளின் ஆலோசனைகளைப் பெறுங்கள்.",
        ctaEn = "Continue",
        ctaTa = "தொடரவும்",
        heroContentDescEn = "Young Tamil woman farmer and senior Tamil farmer inspecting green crop together",
        heroContentDescTa = "பசுமைப் பயிரை ஒன்றாகப் பார்வையிடும் தமிழ் விவசாயிகள்"
    ),
    OnboardingSlideSpec(
        id = "marketplace",
        heroRes = R.drawable.img_welcome_market,
        cutoutRes = R.drawable.img_onboarding_tomatoes_cutout,
        heroAlignment = BiasAlignment(-0.04f, -0.28f),
        cutoutWidthFraction = 0.46f,
        cutoutHeightDp = 104.dp,
        cutoutOffsetX = 6.dp,
        cutoutOffsetY = (-12).dp,
        headingEn = "Sell directly\nto buyers",
        headingTa = "வாங்குபவர்களிடம்\nநேரடியாக விற்பனை செய்யுங்கள்",
        descriptionEn = "Compare local prices, list your harvest and talk to buyers.",
        descriptionTa = "உள்ளூர் விலைகளை ஒப்பிட்டு, விளைபொருட்களைப் பட்டியலிட்டு வாங்குபவர்களுடன் பேசுங்கள்.",
        ctaEn = "Get started",
        ctaTa = "தொடங்கலாம்",
        heroContentDescEn = "Smiling Tamil woman farmer handing a basket of fresh red tomatoes to a buyer at a local market",
        heroContentDescTa = "உள்ளூர் சந்தையில் வாங்குபவரிடம் தக்காளி கூடையை வழங்கும் தமிழ் விவசாயப் பெண்"
    )
)

@Composable
fun ThulirOnboardingCarouselScreen(
    onFinish: () -> Unit,
    onBackToLanguage: () -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    initialPage: Int = 0
) {
    val lang = LocalLanguage.current
    val speak = LocalTtsSpeaker.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, OnboardingSlides.lastIndex),
        pageCount = { OnboardingSlides.size }
    )
    var isNarrating by remember { mutableStateOf(false) }

    // Stop previous TTS narration immediately whenever the slide changes or screen exits
    LaunchedEffect(pagerState.currentPage) {
        if (isNarrating) {
            onStopSpeaking()
            isNarrating = false
        }
    }
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevStatusLight = controller?.isAppearanceLightStatusBars
        val prevNavLight = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = true
        controller?.isAppearanceLightNavigationBars = true
        onDispose {
            onStopSpeaking()
            if (prevStatusLight != null) controller.isAppearanceLightStatusBars = prevStatusLight
            if (prevNavLight != null) controller.isAppearanceLightNavigationBars = prevNavLight
        }
    }

    // Android Back: go to previous slide, or back to Language Selection from Slide 1
    BackHandler {
        onStopSpeaking()
        isNarrating = false
        if (pagerState.currentPage > 0) {
            scope.launch {
                pagerState.animateScrollToPage(
                    page = pagerState.currentPage - 1,
                    animationSpec = tween(
                        durationMillis = if (reducedMotion) 0 else 340,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        } else {
            onBackToLanguage()
        }
    }

    val currentSlide = OnboardingSlides[pagerState.currentPage]
    val isTamil = lang == "ta"

    // Reset speaking indicator automatically after approximate narration duration
    LaunchedEffect(isNarrating, pagerState.currentPage) {
        if (isNarrating) {
            delay(6500L)
            isNarrating = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingCream)
            .testTag("onboarding_carousel_root")
    ) {
        val viewportWidth = maxWidth
        val viewportHeight = maxHeight
        val isCompactWidth = viewportWidth < 345.dp
        val isShortViewport = viewportHeight < 650.dp
        val isWideViewport = viewportWidth >= 560.dp

        // Proportional hero photo height + dedicated unclipped cream overhang band for Layer 3 crop cutouts
        val heroPhotoHeight: Dp = when {
            isShortViewport -> (viewportHeight * 0.46f).coerceIn(240.dp, 320.dp)
            isWideViewport -> (viewportHeight * 0.53f).coerceIn(340.dp, 510.dp)
            else -> (viewportHeight * 0.54f).coerceIn(330.dp, 490.dp)
        }
        val cutoutOverhangHeight: Dp = if (isShortViewport || isCompactWidth) 14.dp else 20.dp
        val heroContainerHeight: Dp = heroPhotoHeight + cutoutOverhangHeight
        val waveBandHeight = if (isCompactWidth) 54.dp else 64.dp
        val contentHorizontalPadding = if (isCompactWidth) 20.dp else 26.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OnboardingCream)
        ) {
            // Main scrollable body on small screens / large accessibility fonts; zero scroll needed on standard phones
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                // HERO + ORGANIC WAVE + FOREGROUND DEPTH CUTOUT + STABLE OVERLAID HEADER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroContainerHeight)
                        .testTag("onboarding_hero_container")
                ) {
                    // HorizontalPager with beyondViewportPageCount = 2 preloads all 3 slides to eliminate white flashes
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 2,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("onboarding_horizontal_pager")
                    ) { page ->
                        val slide = OnboardingSlides[page]
                        val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

                        OnboardingHeroSlideLayer(
                            slide = slide,
                            pageIndex = page,
                            pageOffset = pageOffset,
                            heroPhotoHeight = heroPhotoHeight,
                            waveBandHeight = waveBandHeight,
                            viewportWidth = viewportWidth,
                            isTamil = isTamil,
                            reducedMotion = reducedMotion
                        )
                    }

                    // Transparent Overlaid Header — visually stable while swiping slides
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(
                                start = if (isCompactWidth) 16.dp else 20.dp,
                                end = if (isCompactWidth) 16.dp else 20.dp,
                                top = 12.dp
                            )
                            .testTag("onboarding_header"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("onboarding_brand_logo")
                        ) {
                            OnboardingBrandMark(size = if (isCompactWidth) 38.dp else 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Thulir",
                                style = TextStyle(
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isCompactWidth) 26.sp else 28.sp,
                                    lineHeight = 32.sp,
                                    letterSpacing = (-0.6).sp
                                ),
                                color = OnboardingHeadingGreen,
                                maxLines = 1
                            )
                        }

                        // Skip button shown ONLY on Screens 1 & 2, hidden on Screen 3
                        AnimatedVisibility(
                            visible = pagerState.currentPage < OnboardingSlides.lastIndex,
                            enter = fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 3 },
                            exit = fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 3 }
                        ) {
                            OnboardingSkipPill(
                                label = if (isTamil) "தவிர்க்கவும்" else "Skip",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStopSpeaking()
                                    isNarrating = false
                                    onFinish()
                                }
                            )
                        }
                    }
                }

                // WARM CREAM CONTENT AREA (Progress Dots + Listen, Headline, Description)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = contentHorizontalPadding)
                ) {
                    Spacer(Modifier.height(if (isCompactWidth) 4.dp else 8.dp))

                    // Control Row: 3 Progress Indicators (Left) + Outlined Speaker & Listen (Right)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("onboarding_controls_row"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("onboarding_progress_indicators")
                        ) {
                            repeat(OnboardingSlides.size) { index ->
                                val active = index == pagerState.currentPage
                                val indicatorWidth by animateDpAsState(
                                    targetValue = if (active) 34.dp else 9.dp,
                                    animationSpec = tween(
                                        durationMillis = if (reducedMotion) 0 else 300,
                                        easing = FastOutSlowInEasing
                                    ),
                                    label = "onboarding_dot_width_$index"
                                )
                                val indicatorColor by animateColorAsState(
                                    targetValue = if (active) OnboardingPrimaryGreen else OnboardingInactiveDot,
                                    animationSpec = tween(durationMillis = if (reducedMotion) 0 else 260),
                                    label = "onboarding_dot_color_$index"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(9.dp)
                                        .width(indicatorWidth)
                                        .clip(CircleShape)
                                        .background(indicatorColor)
                                        .testTag("onboarding_indicator_$index")
                                )
                            }
                        }

                        OnboardingListenAction(
                            label = if (isTamil) "கேளுங்கள்" else "Listen",
                            isSpeaking = isNarrating,
                            reducedMotion = reducedMotion,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isNarrating) {
                                    onStopSpeaking()
                                    isNarrating = false
                                } else {
                                    val spokenHeading = if (isTamil) currentSlide.headingTa else currentSlide.headingEn
                                    val spokenDesc = if (isTamil) currentSlide.descriptionTa else currentSlide.descriptionEn
                                    val fullUtterance = "${spokenHeading.replace('\n', ' ')}. $spokenDesc"
                                    isNarrating = true
                                    speak(fullUtterance)
                                }
                            }
                        )
                    }

                    Spacer(Modifier.height(if (isCompactWidth) 10.dp else 14.dp))

                    // Animated Headline & Staggered Description entrance on slide change
                    OnboardingSlideCopyBlock(
                        slide = currentSlide,
                        isTamil = isTamil,
                        isCompactWidth = isCompactWidth,
                        reducedMotion = reducedMotion
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }

            // FIXED BOTTOM PRIMARY FOREST-GREEN PILL BUTTON (Consistent across all 3 slides)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OnboardingCream)
                    .navigationBarsPadding()
                    .padding(
                        start = if (isCompactWidth) 18.dp else 20.dp,
                        end = if (isCompactWidth) 18.dp else 20.dp,
                        top = 6.dp,
                        bottom = 20.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                OnboardingPrimaryCtaButton(
                    text = if (isTamil) currentSlide.ctaTa else currentSlide.ctaEn,
                    isTamil = isTamil,
                    reducedMotion = reducedMotion,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onStopSpeaking()
                        isNarrating = false
                        if (pagerState.currentPage < OnboardingSlides.lastIndex) {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = tween(
                                        durationMillis = if (reducedMotion) 0 else 360,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                )
            }
        }
    }
}

@Composable
private fun OnboardingHeroSlideLayer(
    slide: OnboardingSlideSpec,
    pageIndex: Int,
    pageOffset: Float,
    heroPhotoHeight: Dp,
    waveBandHeight: Dp,
    viewportWidth: Dp,
    isTamil: Boolean,
    reducedMotion: Boolean
) {
    val density = LocalDensity.current
    val widthPx = with(density) { viewportWidth.toPx() }
    val parallaxX = if (reducedMotion) 0f else pageOffset * widthPx * 0.14f
    val foregroundParallaxX = if (reducedMotion) 0f else -pageOffset * widthPx * 0.10f
    val foregroundAlpha = (1f - kotlin.math.abs(pageOffset) * 0.65f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingCream)
            .testTag("onboarding_slide_${slide.id}")
    ) {
        // LAYER 1: Full-width crisp photographic hero (no dark full-screen overlay)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroPhotoHeight)
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(0.dp))
        ) {
            Image(
                painter = painterResource(id = slide.heroRes),
                contentDescription = if (isTamil) slide.heroContentDescTa else slide.heroContentDescEn,
                contentScale = ContentScale.Crop,
                alignment = slide.heroAlignment,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Slight overscan (1.06x) ensures horizontal parallax never reveals empty edges
                        val scale = if (reducedMotion) 1f else 1.06f
                        scaleX = scale
                        scaleY = scale
                        translationX = parallaxX
                    }
            )

            // Subtle sunlit top airiness so status icons & overlaid header stay effortlessly legible
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to OnboardingCream.copy(alpha = 0.42f),
                            0.55f to OnboardingCream.copy(alpha = 0.12f),
                            1.0f to Color.Transparent
                        )
                    )
            )

            // LAYER 2: Organic flowing wave transition into warm cream (#FFF9ED) with fresh-lime edge (#D9F45B)
            OrganicOnboardingWaveCanvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(waveBandHeight)
                    .align(Alignment.BottomCenter)
                    .testTag("onboarding_wave_$pageIndex")
            )
        }

        // LAYER 3: Transparent foreground crop cutout extending organically across the lower-right curved boundary
        val cutoutWidth = (viewportWidth * slide.cutoutWidthFraction).coerceIn(136.dp, 210.dp)
        Image(
            painter = painterResource(id = slide.cutoutRes),
            contentDescription = null, // Decorative foreground botanical depth layer
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomEnd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(cutoutWidth)
                .height(slide.cutoutHeightDp)
                .offset(x = slide.cutoutOffsetX, y = slide.cutoutOffsetY)
                .graphicsLayer {
                    translationX = foregroundParallaxX
                    alpha = foregroundAlpha
                }
                .testTag("onboarding_cutout_${slide.id}")
        )
    }
}

/**
 * Draws the signature asymmetric agricultural wave at the bottom of every onboarding hero:
 * starts higher on the left, sweeps smoothly down toward center-right, and rises gently
 * toward the right edge, traced with a crisp fresh-lime highlight (#D9F45B).
 */
@Composable
private fun OrganicOnboardingWaveCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 4.5.dp.toPx()

        val curvePath = Path().apply {
            moveTo(-strokePx, h * 0.14f)
            cubicTo(
                w * 0.24f, h * 0.12f,
                w * 0.36f, h * 0.90f,
                w * 0.62f, h * 0.86f
            )
            cubicTo(
                w * 0.78f, h * 0.84f,
                w * 0.89f, h * 0.44f,
                w + strokePx, h * 0.34f
            )
        }

        // Cream fill extending 2px below bottom edge to prevent any sub-pixel seam
        val fillPath = Path().apply {
            addPath(curvePath)
            lineTo(w + strokePx, h + 2f)
            lineTo(-strokePx, h + 2f)
            close()
        }

        drawPath(path = fillPath, color = OnboardingCream)
        drawPath(
            path = curvePath,
            color = OnboardingWaveHighlight,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Exact reference Thulir top-left brand emblem: #00552A rounded square (10dp radius)
 * with crisp symmetrical white sprout glyph.
 */
@Composable
private fun OnboardingBrandMark(size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(OnboardingLogoBg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height

            // Stem curving slightly into base
            drawLine(
                color = OnboardingWhite,
                start = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.90f),
                end = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.46f),
                strokeWidth = w * 0.11f,
                cap = StrokeCap.Round
            )

            // Left crisp white leaf
            val leftLeaf = Path().apply {
                moveTo(w * 0.50f, h * 0.64f)
                cubicTo(w * 0.18f, h * 0.64f, w * 0.04f, h * 0.42f, w * 0.08f, h * 0.16f)
                cubicTo(w * 0.34f, h * 0.16f, w * 0.50f, h * 0.36f, w * 0.50f, h * 0.64f)
                close()
            }
            drawPath(leftLeaf, color = OnboardingWhite)

            // Right crisp white leaf (matching solid white sprout in reference header)
            val rightLeaf = Path().apply {
                moveTo(w * 0.50f, h * 0.60f)
                cubicTo(w * 0.50f, h * 0.32f, w * 0.66f, h * 0.12f, w * 0.92f, h * 0.12f)
                cubicTo(w * 0.96f, h * 0.38f, w * 0.82f, h * 0.60f, w * 0.50f, h * 0.60f)
                close()
            }
            drawPath(rightLeaf, color = OnboardingWhite)
        }
    }
}

@Composable
private fun OnboardingSkipPill(
    label: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(110),
        label = "skip_pill_scale"
    )
    val fontFamily = if (label.any { it in '\u0B80'..'\u0BFF' }) NotoSansTamilFontFamily else ManropeFontFamily

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .testTag("welcome_skip_button"),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = CircleShape,
            color = OnboardingWhite,
            shadowElevation = 4.dp,
            modifier = Modifier.scale(scale)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = OnboardingHeadingGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp
                    ),
                    color = OnboardingHeadingGreen,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OnboardingListenAction(
    label: String,
    isSpeaking: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val fontFamily = if (label.any { it in '\u0B80'..'\u0BFF' }) NotoSansTamilFontFamily else ManropeFontFamily
    val pulseScale = if (isSpeaking && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "listen_speaker_pulse")
        val animated by infinite.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "listen_speaker_scale"
        )
        animated
    } else {
        1.0f
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .semantics { contentDescription = label }
            .testTag("onboarding_listen_button"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
            contentDescription = null,
            tint = OnboardingPrimaryGreen,
            modifier = Modifier
                .size(22.dp)
                .scale(pulseScale)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 20.sp
            ),
            color = OnboardingPrimaryGreen,
            maxLines = 1
        )
    }
}

@Composable
private fun OnboardingSlideCopyBlock(
    slide: OnboardingSlideSpec,
    isTamil: Boolean,
    isCompactWidth: Boolean,
    reducedMotion: Boolean
) {
    var headingVisible by remember(slide.id) { mutableStateOf(reducedMotion) }
    var descriptionVisible by remember(slide.id) { mutableStateOf(reducedMotion) }

    LaunchedEffect(slide.id, reducedMotion) {
        if (reducedMotion) {
            headingVisible = true
            descriptionVisible = true
        } else {
            headingVisible = false
            descriptionVisible = false
            delay(35L)
            headingVisible = true
            delay(85L)
            descriptionVisible = true
        }
    }

    val headingAlpha by animateFloatAsState(
        targetValue = if (headingVisible) 1f else 0f,
        animationSpec = tween(if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "heading_alpha"
    )
    val headingOffsetY by animateFloatAsState(
        targetValue = if (headingVisible) 0f else 18f,
        animationSpec = tween(if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "heading_offset"
    )
    val descAlpha by animateFloatAsState(
        targetValue = if (descriptionVisible) 1f else 0f,
        animationSpec = tween(if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "desc_alpha"
    )
    val descOffsetY by animateFloatAsState(
        targetValue = if (descriptionVisible) 0f else 16f,
        animationSpec = tween(if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "desc_offset"
    )

    val activeFont = if (isTamil) NotoSansTamilFontFamily else ManropeFontFamily
    val headingSize = when {
        isTamil && isCompactWidth -> 24.sp
        isTamil -> 27.sp
        isCompactWidth -> 33.sp
        else -> 36.sp
    }
    val headingLineHeight = when {
        isTamil && isCompactWidth -> 33.sp
        isTamil -> 36.sp
        isCompactWidth -> 37.sp
        else -> 40.sp
    }
    val descSize = when {
        isTamil -> 16.5.sp
        isCompactWidth -> 16.5.sp
        else -> 18.sp
    }
    val descLineHeight = when {
        isTamil -> 25.sp
        else -> 26.sp
    }

    Text(
        text = if (isTamil) slide.headingTa else slide.headingEn,
        style = TextStyle(
            fontFamily = activeFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = headingSize,
            lineHeight = headingLineHeight,
            letterSpacing = if (isTamil) 0.sp else (-0.9).sp
        ),
        color = OnboardingHeadingGreen,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = headingAlpha
                translationY = headingOffsetY
            }
            .testTag("onboarding_heading_text")
    )

    Spacer(Modifier.height(12.dp))

    Text(
        text = if (isTamil) slide.descriptionTa else slide.descriptionEn,
        style = TextStyle(
            fontFamily = activeFont,
            fontWeight = FontWeight.Medium,
            fontSize = descSize,
            lineHeight = descLineHeight
        ),
        color = OnboardingBodyText,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = descAlpha
                translationY = descOffsetY
            }
            .testTag("onboarding_description_text")
    )
}

@Composable
private fun OnboardingPrimaryCtaButton(
    text: String,
    isTamil: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.97f else 1f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "onboarding_cta_scale"
    )
    val activeFont = if (isTamil) NotoSansTamilFontFamily else ManropeFontFamily

    Surface(
        shape = CircleShape,
        color = OnboardingPrimaryGreen,
        shadowElevation = 4.dp,
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 58.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = OnboardingWhite),
                role = Role.Button,
                onClick = onClick
            )
            .testTag("welcome_next_button")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 58.dp)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Centered button text independent of arrow placement
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = activeFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isTamil) 18.sp else 20.sp,
                    lineHeight = 24.sp
                ),
                color = OnboardingWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 36.dp)
            )

            // Bright lime arrow positioned independently near right edge
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = OnboardingLimeAccent,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(24.dp)
            )
        }
    }
}
