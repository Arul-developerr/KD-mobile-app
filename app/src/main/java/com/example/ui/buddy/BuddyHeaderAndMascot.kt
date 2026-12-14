package com.example.ui.buddy

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.ui.components.PhotoAsset
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal
import kotlinx.coroutines.delay

enum class BuddyMode {
    TEXT,
    VOICE
}

/**
 * Shared Thulir Buddy top header across Welcome, Chat, and Voice screens.
 * Left: Back arrow | Centre-left: "Thulir Buddy" | Right: Language dropdown + History icon.
 */
@Composable
fun AssistantHeader(
    language: String,
    onSelectLanguage: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
    hasHistory: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    var showLangMenu by remember { mutableStateOf(false) }

    val pillBg = if (colors.isDark) colors.selectedCard else Color(0xFFEAF3D7)
    val titleColor = if (colors.isDark) colors.textPrimary else Color(0xFF15271A)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("buddy_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = Bilingual.pick(language, "Back to Home", "முகப்பிற்குத் திரும்பு"),
                tint = titleColor
            )
        }

        Text(
            text = "Thulir Buddy",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 2.dp)
        )

        // Language dropdown pill: தமிழ் ▾ / English ▾
        Box {
            Surface(
                shape = CircleShape,
                color = pillBg,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (colors.isDark) colors.cardBorder else ForestGreen.copy(alpha = 0.14f)
                ),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { showLangMenu = true }
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("buddy_language_dropdown")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == "ta") "தமிழ்" else "English",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (colors.isDark) colors.lime else DeepGreen,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = Bilingual.pick(language, "Change language", "மொழியை மாற்று"),
                        tint = if (colors.isDark) colors.lime else DeepGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showLangMenu,
                onDismissRequest = { showLangMenu = false },
                containerColor = colors.card
            ) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "தமிழ் (Tamil)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (language == "ta") {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    onClick = {
                        showLangMenu = false
                        onSelectLanguage("ta")
                    },
                    modifier = Modifier.testTag("buddy_lang_ta")
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "English",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (language == "en") {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    onClick = {
                        showLangMenu = false
                        onSelectLanguage("en")
                    },
                    modifier = Modifier.testTag("buddy_lang_en")
                )
            }
        }

        Spacer(Modifier.width(4.dp))

        // Conversation history icon button
        Box {
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("buddy_history_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = Bilingual.pick(language, "Conversation history", "உரையாடல் வரலாறு"),
                    tint = if (colors.isDark) colors.textPrimary else DeepGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            if (hasHistory) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 11.dp, end = 11.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                )
            }
        }
    }
}

/**
 * Full-width animated segmented control switching cleanly between Text and Voice modes.
 * Active: Deep forest-green filled pill with white icon & label.
 * Inactive: Soft light-lime background with dark-green icon & label.
 */
@Composable
fun AssistantModeSwitcher(
    mode: BuddyMode,
    language: String,
    onSelectMode: (BuddyMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()

    val trackBg = if (colors.isDark) colors.selectedCard else Color(0xFFEAF3D7)
    val inactiveFg = if (colors.isDark) colors.textPrimary.copy(alpha = 0.85f) else DeepGreen

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp)
            .height(50.dp)
            .clip(CircleShape)
            .background(trackBg)
            .padding(3.dp)
            .testTag("buddy_mode_switcher")
    ) {
        val segmentWidth = maxWidth / 2f
        val pillOffset by animateDpAsState(
            targetValue = if (mode == BuddyMode.TEXT) 0.dp else segmentWidth,
            animationSpec = if (reducedMotion) {
                tween(0)
            } else {
                spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
            },
            label = "buddy_mode_pill_offset"
        )

        // Sliding Deep Forest-Green active pill
        Box(
            modifier = Modifier
                .offset(x = pillOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(ForestGreen, DeepGreen)
                    )
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            val textSelected = mode == BuddyMode.TEXT
            val voiceSelected = mode == BuddyMode.VOICE

            val textTint by animateColorAsState(
                targetValue = if (textSelected) CanvasWhite else inactiveFg,
                animationSpec = tween(180),
                label = "text_tab_tint"
            )
            val voiceTint by animateColorAsState(
                targetValue = if (voiceSelected) CanvasWhite else inactiveFg,
                animationSpec = tween(180),
                label = "voice_tab_tint"
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!textSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectMode(BuddyMode.TEXT)
                        }
                    }
                    .testTag("buddy_mode_text"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Keyboard,
                    contentDescription = null,
                    tint = textTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = Bilingual.pick(language, "Text", "உரை"),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (textSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = textTint,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!voiceSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectMode(BuddyMode.VOICE)
                        }
                    }
                    .testTag("buddy_mode_voice"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = null,
                    tint = voiceTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = Bilingual.pick(language, "Voice", "குரல்"),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (voiceSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = voiceTint,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Original 3D-shaded animated Thulir Buddy sprout mascot:
 * - Rounded vibrant green body with radial 3D lighting
 * - Two fresh veined leaves swaying softly on head
 * - Expressive blinking eyes & warm welcoming smile
 * - Traditional white Tamil veshti with gold border trim
 * - Subtle waving hand gesture & gentle floating movement (respects reduced motion)
 */
@Composable
fun BuddyMascot(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    waving: Boolean = true
) {
    val reducedMotion = rememberReducedMotion()
    val shouldAnimate = animate && !reducedMotion

    val infinite = rememberInfiniteTransition(label = "buddy_mascot_loop")
    val floatY by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_float_y"
    )
    val leafSway by infinite.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_leaf_sway"
    )
    val waveAngle by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_wave"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(shouldAnimate) {
        if (!shouldAnimate) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3600)
            isBlinking = true
            delay(140)
            isBlinking = false
        }
    }

    val yOffset = if (shouldAnimate) floatY.dp else 0.dp
    val leafDeg = if (shouldAnimate) leafSway else 0f
    val handDeg = if (shouldAnimate && waving) waveAngle else 0f

    Canvas(
        modifier = modifier.offset(y = yOffset)
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.48f

        // Soft ambient ground shadow
        drawOval(
            color = Color(0x2E1D211B),
            topLeft = Offset(cx - w * 0.27f, h * 0.87f),
            size = Size(w * 0.54f, h * 0.085f)
        )

        // Sprout stem + swaying twin leaves on head
        rotate(degrees = leafDeg, pivot = Offset(cx, h * 0.27f)) {
            drawLine(
                color = Color(0xFF3E8E22),
                start = Offset(cx, h * 0.30f),
                end = Offset(cx, h * 0.16f),
                strokeWidth = w * 0.042f,
                cap = StrokeCap.Round
            )

            // Left lush leaf
            val leftLeaf = Path().apply {
                moveTo(cx, h * 0.22f)
                cubicTo(cx - w * 0.17f, h * 0.25f, cx - w * 0.34f, h * 0.13f, cx - w * 0.28f, h * 0.05f)
                cubicTo(cx - w * 0.11f, h * 0.04f, cx - w * 0.01f, h * 0.13f, cx, h * 0.22f)
                close()
            }
            drawPath(
                path = leftLeaf,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFC5EE53), Color(0xFF66B926)),
                    start = Offset(cx - w * 0.28f, h * 0.06f),
                    end = Offset(cx, h * 0.22f)
                )
            )
            // Center vein on left leaf
            drawLine(
                color = Color(0x88E7F99C),
                start = Offset(cx - w * 0.02f, h * 0.20f),
                end = Offset(cx - w * 0.22f, h * 0.09f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )

            // Right lush leaf (slightly higher)
            val rightLeaf = Path().apply {
                moveTo(cx, h * 0.21f)
                cubicTo(cx + w * 0.01f, h * 0.06f, cx + w * 0.17f, h * 0.00f, cx + w * 0.24f, h * 0.04f)
                cubicTo(cx + w * 0.25f, h * 0.16f, cx + w * 0.13f, h * 0.22f, cx, h * 0.21f)
                close()
            }
            drawPath(
                path = rightLeaf,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFB3E645), Color(0xFF479D21)),
                    start = Offset(cx + w * 0.22f, h * 0.04f),
                    end = Offset(cx, h * 0.21f)
                )
            )
            drawLine(
                color = Color(0x88E7F99C),
                start = Offset(cx + w * 0.02f, h * 0.19f),
                end = Offset(cx + w * 0.19f, h * 0.07f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )
        }

        // Cute little green feet peeking beneath veshti
        drawOval(
            color = Color(0xFF5DA924),
            topLeft = Offset(cx - w * 0.15f, h * 0.80f),
            size = Size(w * 0.12f, h * 0.09f)
        )
        drawOval(
            color = Color(0xFF5DA924),
            topLeft = Offset(cx + w * 0.03f, h * 0.80f),
            size = Size(w * 0.12f, h * 0.09f)
        )

        // Left resting arm
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFBCE84D), Color(0xFF53A322)),
                center = Offset(cx - w * 0.27f, h * 0.56f),
                radius = w * 0.12f
            ),
            topLeft = Offset(cx - w * 0.33f, h * 0.51f),
            size = Size(w * 0.12f, h * 0.17f)
        )

        // Right waving arm + open welcoming hand
        if (waving) {
            rotate(degrees = handDeg, pivot = Offset(cx + w * 0.22f, h * 0.53f)) {
                val armPath = Path().apply {
                    moveTo(cx + w * 0.21f, h * 0.54f)
                    quadraticTo(cx + w * 0.34f, h * 0.49f, cx + w * 0.37f, h * 0.36f)
                }
                drawPath(
                    path = armPath,
                    color = Color(0xFF72BF27),
                    style = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
                )
                // Friendly raised hand palm + finger silhouette
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFCFF25E), Color(0xFF66B824)),
                        center = Offset(cx + w * 0.36f, h * 0.33f),
                        radius = w * 0.09f
                    ),
                    radius = w * 0.068f,
                    center = Offset(cx + w * 0.37f, h * 0.34f)
                )
            }
        }

        // Main rounded 3D-shaded sprout head & torso
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD8F76B), Color(0xFF8BD42F), Color(0xFF499C21)),
                center = Offset(cx - w * 0.09f, h * 0.38f),
                radius = w * 0.38f
            ),
            radius = w * 0.28f,
            center = Offset(cx, h * 0.48f)
        )

        // Soft top-left specular highlight for 3D depth
        drawOval(
            color = Color(0x44FFFFFF),
            topLeft = Offset(cx - w * 0.17f, h * 0.26f),
            size = Size(w * 0.14f, h * 0.08f)
        )

        // Traditional white Tamil veshti wrap with subtle folds & gold border trim
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF2EFE5)),
                startY = h * 0.62f,
                endY = h * 0.84f
            ),
            topLeft = Offset(cx - w * 0.22f, h * 0.62f),
            size = Size(w * 0.44f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Veshti waist band
        drawRoundRect(
            color = Color(0xFFE7E2D3),
            topLeft = Offset(cx - w * 0.225f, h * 0.615f),
            size = Size(w * 0.45f, h * 0.032f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Veshti golden zari hem stripes
        drawLine(
            color = HarvestYellow,
            start = Offset(cx - w * 0.21f, h * 0.79f),
            end = Offset(cx + w * 0.21f, h * 0.79f),
            strokeWidth = w * 0.022f
        )
        drawLine(
            color = Color(0xFFD1931D),
            start = Offset(cx - w * 0.21f, h * 0.815f),
            end = Offset(cx + w * 0.21f, h * 0.815f),
            strokeWidth = w * 0.01f
        )
        // Subtle vertical pleat crease
        drawLine(
            color = Color(0x28555B51),
            start = Offset(cx - w * 0.03f, h * 0.645f),
            end = Offset(cx - w * 0.05f, h * 0.835f),
            strokeWidth = w * 0.012f
        )

        // Expressive eyes (open with catchlights or happy blink arcs)
        val eyeY = h * 0.445f
        val leftEyeX = cx - w * 0.095f
        val rightEyeX = cx + w * 0.095f

        if (isBlinking) {
            val leftArc = Path().apply {
                moveTo(leftEyeX - w * 0.042f, eyeY)
                quadraticTo(leftEyeX, eyeY - h * 0.028f, leftEyeX + w * 0.042f, eyeY)
            }
            val rightArc = Path().apply {
                moveTo(rightEyeX - w * 0.042f, eyeY)
                quadraticTo(rightEyeX, eyeY - h * 0.028f, rightEyeX + w * 0.042f, eyeY)
            }
            drawPath(leftArc, Color(0xFF15271A), style = Stroke(w * 0.024f, cap = StrokeCap.Round))
            drawPath(rightArc, Color(0xFF15271A), style = Stroke(w * 0.024f, cap = StrokeCap.Round))
        } else {
            drawOval(
                color = Color(0xFF15271A),
                topLeft = Offset(leftEyeX - w * 0.038f, eyeY - h * 0.042f),
                size = Size(w * 0.076f, h * 0.082f)
            )
            drawOval(
                color = Color(0xFF15271A),
                topLeft = Offset(rightEyeX - w * 0.038f, eyeY - h * 0.042f),
                size = Size(w * 0.076f, h * 0.082f)
            )
            // Bright eye specular reflections
            drawCircle(CanvasWhite, radius = w * 0.017f, center = Offset(leftEyeX - w * 0.012f, eyeY - h * 0.016f))
            drawCircle(CanvasWhite, radius = w * 0.017f, center = Offset(rightEyeX - w * 0.012f, eyeY - h * 0.016f))
            drawCircle(CanvasWhite.copy(alpha = 0.7f), radius = w * 0.008f, center = Offset(leftEyeX + w * 0.014f, eyeY + h * 0.014f))
            drawCircle(CanvasWhite.copy(alpha = 0.7f), radius = w * 0.008f, center = Offset(rightEyeX + w * 0.014f, eyeY + h * 0.014f))
        }

        // Warm rosy cheeks
        drawOval(
            color = Color(0x48FF7868),
            topLeft = Offset(cx - w * 0.20f, h * 0.495f),
            size = Size(w * 0.082f, h * 0.045f)
        )
        drawOval(
            color = Color(0x48FF7868),
            topLeft = Offset(cx + w * 0.118f, h * 0.495f),
            size = Size(w * 0.082f, h * 0.045f)
        )

        // Cheerful open smile
        val mouthPath = Path().apply {
            moveTo(cx - w * 0.078f, h * 0.515f)
            quadraticTo(cx, h * 0.53f, cx + w * 0.078f, h * 0.515f)
            quadraticTo(cx, h * 0.61f, cx - w * 0.078f, h * 0.515f)
            close()
        }
        drawPath(mouthPath, Color(0xFF1F3816))
        // Small warm coral tongue highlight
        drawOval(
            color = Color(0xFFE9705E),
            topLeft = Offset(cx - w * 0.036f, h * 0.548f),
            size = Size(w * 0.072f, h * 0.032f)
        )
    }
}

/**
 * Compact circular Thulir Buddy avatar shown beside assistant response cards in Chat mode.
 */
@Composable
fun BuddyChatAvatar(
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = CircleShape,
        color = if (colors.isDark) colors.selectedCard else Color(0xFFEAF3D7),
        border = BorderStroke(1.dp, FreshLime.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        BuddyMascot(
            animate = false,
            waving = false,
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
        )
    }
}

/**
 * Scenic Tamil Nadu paddy fields hero with warm morning light, distant hills,
 * soft fade into the warm cream background, and animated Thulir Buddy mascot in foreground.
 */
@Composable
fun BuddyLandscapeHero(
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val fadeTarget = colors.warmSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(212.dp)
    ) {
        // Lush sunlit Tamil Nadu paddy fields & palm trees photography
        PhotoAsset(
            imageKey = "splash_sunrise",
            contentDescription = "Tamil Nadu green paddy fields and village morning",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp)
        )

        // Subtle warm morning light top mist & seamless bottom cream fade
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to fadeTarget.copy(alpha = 0.82f),
                        0.22f to Color.Transparent,
                        0.68f to Color.Transparent,
                        0.90f to fadeTarget.copy(alpha = 0.88f),
                        1.0f to fadeTarget
                    )
                )
        )

        // Subtle distant temple gopuram silhouette on the far-right horizon
        Canvas(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 22.dp)
                .size(width = 48.dp, height = 56.dp)
        ) {
            val gopuramColor = if (colors.isDark) Color(0x55B6E04B) else Color(0x456A7858)
            val w = size.width
            val h = size.height
            val tower = Path().apply {
                moveTo(w * 0.16f, h)
                lineTo(w * 0.28f, h * 0.24f)
                lineTo(w * 0.42f, h * 0.14f)
                lineTo(w * 0.58f, h * 0.14f)
                lineTo(w * 0.72f, h * 0.24f)
                lineTo(w * 0.84f, h)
                close()
            }
            drawPath(tower, gopuramColor)
            // Tiered horizontal ledges
            listOf(0.36f, 0.52f, 0.68f, 0.84f).forEach { y ->
                drawLine(
                    color = fadeTarget.copy(alpha = 0.35f),
                    start = Offset(w * 0.22f, h * y),
                    end = Offset(w * 0.78f, h * y),
                    strokeWidth = 1.5f
                )
            }
        }

        // Animated 3D Thulir Buddy mascot positioned naturally in the foreground left-of-center
        BuddyMascot(
            animate = true,
            waving = true,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 4.dp)
                .size(width = 162.dp, height = 176.dp)
        )
    }
}
