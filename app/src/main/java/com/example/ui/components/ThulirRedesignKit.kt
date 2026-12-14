package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal
import kotlinx.coroutines.delay

/**
 * Checks Android system reduced-motion / animator duration scale.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Press-scale micro-interaction (scales down to 0.96f on press with optional subtle haptic).
 */
fun Modifier.thulirPressScale(
    enabled: Boolean = true,
    scaleDown: Float = 0.96f,
    haptic: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val hapticFeedback = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "press_scale"
    )
    this
        .scale(scale)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = {
                if (haptic) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
        )
}

/**
 * Subtle staggered fade + upward entrance animation (180–260ms, skipped if reduced motion is on).
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    var visible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            delay((index.coerceAtMost(6) * 45L))
            visible = true
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing),
        label = "stagger_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 18f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 260, easing = FastOutSlowInEasing),
        label = "stagger_y"
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetY
        }
    ) {
        content()
    }
}

/**
 * Organic dual-wave shape (curved top & bottom edges) matching the Weather Hero,
 * Eligibility Banner, and Season Profit hero bands in the Thulir redesign.
 */
class OrganicWaveBandShape(
    private val topWaveDp: Dp = 18.dp,
    private val bottomWaveDp: Dp = 20.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val topAmp = with(density) { topWaveDp.toPx() }.coerceAtMost(size.height * 0.22f)
        val bottomAmp = with(density) { bottomWaveDp.toPx() }.coerceAtMost(size.height * 0.22f)
        val w = size.width
        val h = size.height

        val path = Path().apply {
            // Top organic gentle wave (rising gently toward right)
            moveTo(0f, topAmp * 0.72f)
            cubicTo(
                w * 0.30f, topAmp * 1.15f,
                w * 0.65f, 0f,
                w, topAmp * 0.35f
            )
            lineTo(w, h - bottomAmp * 0.78f)
            // Bottom organic gentle wave (sweeping gracefully down-left to up-right)
            cubicTo(
                w * 0.72f, h - bottomAmp * 0.05f,
                w * 0.32f, h - bottomAmp * 1.15f,
                0f, h - bottomAmp * 0.45f
            )
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Flat top with an organic curved bottom wave (Marketplace header & Profile landscape cover).
 */
class OrganicBottomWaveShape(
    private val waveDepthDp: Dp = 24.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val amp = with(density) { waveDepthDp.toPx() }.coerceAtMost(size.height * 0.30f)
        val w = size.width
        val h = size.height

        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h - amp * 0.65f)
            cubicTo(
                w * 0.70f, h + amp * 0.22f,
                w * 0.32f, h - amp * 1.25f,
                0f, h - amp * 0.35f
            )
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Elevated rounded white card with soft natural shadow and press-scale interaction.
 */
@Composable
fun ThulirElevatedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 10.dp,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = LocalThulirColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (selected) colors.selectedCard else colors.card
    val borderColor = if (selected) colors.forest else colors.cardBorder
    val ambientTint = if (colors.isDark) Color(0x66000000) else Color(0x3814271A)
    val spotTint = if (colors.isDark) Color(0x88000000) else Color(0x5C14271A)

    val baseModifier = modifier
        .shadow(
            elevation = if (colors.isDark) 6.dp else elevation,
            shape = shape,
            ambientColor = ambientTint,
            spotColor = spotTint
        )
        .clip(shape)
        .background(bg)
        .border(BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor), shape)
        .let { m ->
            if (onClick != null) m.thulirPressScale(onClick = onClick) else m
        }

    Box(modifier = baseModifier) {
        content()
    }
}

/**
 * Harvest Yellow deadline badge matching Reference 1 ("3 days left").
 */
@Composable
fun HarvestDeadlineBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(HarvestYellow)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = TextCharcoal,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextCharcoal,
            maxLines = 1
        )
    }
}

/**
 * Outlined rain-cloud weather icon with subtle falling droplet animation.
 */
@Composable
fun AnimatedRainCloudIcon(
    modifier: Modifier = Modifier,
    tint: Color = CanvasWhite
) {
    val reducedMotion = rememberReducedMotion()
    val phase = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "rain_cloud")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rain_drop_phase"
        )
        anim
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Cloud outline path
        val cloudPath = Path().apply {
            moveTo(w * 0.25f, h * 0.62f)
            lineTo(w * 0.74f, h * 0.62f)
            cubicTo(w * 0.89f, h * 0.62f, w * 0.93f, h * 0.42f, w * 0.79f, h * 0.36f)
            cubicTo(w * 0.78f, h * 0.14f, w * 0.50f, h * 0.08f, w * 0.40f, h * 0.25f)
            cubicTo(w * 0.24f, h * 0.22f, w * 0.10f, h * 0.37f, w * 0.14f, h * 0.52f)
            cubicTo(w * 0.16f, h * 0.58f, w * 0.20f, h * 0.62f, w * 0.25f, h * 0.62f)
        }
        drawPath(cloudPath, color = tint, style = stroke)

        // Three diagonal falling rain streaks
        val dropsX = listOf(0.32f, 0.50f, 0.68f)
        dropsX.forEachIndexed { idx, xFrac ->
            val offsetPhase = (phase + idx * 0.33f) % 1f
            val yStart = h * (0.70f + offsetPhase * 0.14f)
            val yEnd = yStart + h * 0.11f
            val xStart = w * xFrac
            val xEnd = xStart - w * 0.05f
            val dropAlpha = (1f - kotlin.math.abs(offsetPhase - 0.5f) * 1.4f).coerceIn(0.35f, 1f)
            drawLine(
                color = tint.copy(alpha = dropAlpha),
                start = Offset(xStart, yStart),
                end = Offset(xEnd, yEnd),
                strokeWidth = w * 0.06f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Animated green sparkline chart with soft lime area gradient (used in Mandi Price bento card).
 */
@Composable
fun MandiSparklineChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = ForestGreen,
    fillTopColor: Color = FreshLime.copy(alpha = 0.45f)
) {
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) started = true
    }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 550, easing = FastOutSlowInEasing),
        label = "sparkline_draw"
    )

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 1f
        val span = (maxVal - minVal).takeIf { it > 0.001f } ?: 1f

        val padY = size.height * 0.14f
        val usableH = size.height - padY * 2f
        val stepX = size.width / (points.size - 1)

        val coords = points.mapIndexed { idx, value ->
            val norm = (value - minVal) / span
            Offset(
                x = idx * stepX,
                y = size.height - padY - norm * usableH
            )
        }

        val visibleCount = (coords.size * progress).coerceAtLeast(1f)
        val fullIndex = visibleCount.toInt().coerceIn(1, coords.size - 1)

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1..fullIndex) {
                lineTo(coords[i].x, coords[i].y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            val last = coords[fullIndex]
            lineTo(last.x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillTopColor, Color.Transparent),
                startY = 0f,
                endY = size.height
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Subtle live dot on final point once drawn
        if (progress > 0.92f) {
            val tip = coords.last()
            drawCircle(color = CanvasWhite, radius = 4.6.dp.toPx(), center = tip)
            drawCircle(color = lineColor, radius = 2.8.dp.toPx(), center = tip)
        }
    }
}

/**
 * Rich, layered golden paddy stalk botanical artwork designed to overlap the right edge
 * of the "Today for you" card and Season Profit hero, faithfully echoing the reference design.
 */
@Composable
fun GoldenPaddyStalkArt(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Deep green supporting paddy leaves
        val leafBack = Path().apply {
            moveTo(w * 0.78f, h * 0.98f)
            quadraticTo(w * 0.92f, h * 0.48f, w * 0.72f, h * 0.04f)
            quadraticTo(w * 0.84f, h * 0.45f, w * 0.64f, h * 0.98f)
            close()
        }
        drawPath(
            path = leafBack,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF498D32), ForestGreen, DeepGreen),
                start = Offset(w * 0.75f, 0f),
                end = Offset(w * 0.75f, h)
            )
        )

        val leafFront = Path().apply {
            moveTo(w * 0.64f, h * 0.98f)
            quadraticTo(w * 0.56f, h * 0.56f, w * 0.28f, h * 0.30f)
            quadraticTo(w * 0.60f, h * 0.50f, w * 0.74f, h * 0.98f)
            close()
        }
        drawPath(
            path = leafFront,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF7CB63E), ForestGreen),
                start = Offset(w * 0.30f, h * 0.30f),
                end = Offset(w * 0.74f, h)
            )
        )

        // Helper to draw an arching golden panicle with plump rice grains
        fun drawPanicle(
            startX: Float,
            startY: Float,
            ctrlX: Float,
            ctrlY: Float,
            endX: Float,
            endY: Float,
            grainCount: Int,
            grainScale: Float
        ) {
            val stemPath = Path().apply {
                moveTo(startX, startY)
                quadraticTo(ctrlX, ctrlY, endX, endY)
            }
            drawPath(
                path = stemPath,
                color = Color(0xFFB57C16),
                style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
            )

            for (i in 1..grainCount) {
                val t = i.toFloat() / (grainCount + 1)
                val inv = 1f - t
                val px = inv * inv * startX + 2f * inv * t * ctrlX + t * t * endX
                val py = inv * inv * startY + 2f * inv * t * ctrlY + t * t * endY
                val dx = 2f * inv * (ctrlX - startX) + 2f * t * (endX - ctrlX)
                val dy = 2f * inv * (ctrlY - startY) + 2f * t * (endY - ctrlY)
                val angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat()

                val gw = w * 0.135f * grainScale * (0.78f + 0.25f * kotlin.math.sin(t * Math.PI).toFloat())
                val gh = w * 0.058f * grainScale

                // Two staggered golden rice grains per node
                listOf(-26f, 24f).forEachIndexed { sideIdx, offsetAngle ->
                    val grainColor = if (sideIdx == 0) Color(0xFFF3B735) else Color(0xFFD9931B)
                    val highlightColor = Color(0xFFFFE082)
                    rotate(degrees = angleDeg + offsetAngle, pivot = Offset(px, py)) {
                        drawOval(
                            color = grainColor,
                            topLeft = Offset(px - gw * 0.15f, py - gh * 0.5f),
                            size = Size(gw, gh)
                        )
                        drawOval(
                            color = highlightColor.copy(alpha = 0.65f),
                            topLeft = Offset(px + gw * 0.05f, py - gh * 0.34f),
                            size = Size(gw * 0.52f, gh * 0.32f)
                        )
                    }
                }
            }
        }

        // Three lush arching golden panicles fanning left from the right margin
        drawPanicle(
            startX = w * 0.88f, startY = h * 0.90f,
            ctrlX = w * 0.66f, ctrlY = h * 0.16f,
            endX = w * 0.10f, endY = h * 0.36f,
            grainCount = 9,
            grainScale = 1.04f
        )
        drawPanicle(
            startX = w * 0.92f, startY = h * 0.94f,
            ctrlX = w * 0.78f, ctrlY = h * 0.34f,
            endX = w * 0.24f, endY = h * 0.60f,
            grainCount = 8,
            grainScale = 0.94f
        )
        drawPanicle(
            startX = w * 0.96f, startY = h * 0.96f,
            ctrlX = w * 0.88f, ctrlY = h * 0.46f,
            endX = w * 0.44f, endY = h * 0.84f,
            grainCount = 6,
            grainScale = 0.86f
        )
    }
}

/**
 * Friendly Thulir Buddy sprout mascot with optional gentle floating animation
 * (shared component for Schemes Eligibility Banner and Profile Achievements).
 */
@Composable
fun ThulirBuddyMascot(
    modifier: Modifier = Modifier,
    holdingTrophy: Boolean = false,
    holdingChecklist: Boolean = false
) {
    val reducedMotion = rememberReducedMotion()
    val floatOffsetDp = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "mascot_float")
        val y by transition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_y"
        )
        y
    }

    Canvas(
        modifier = modifier.offset(y = floatOffsetDp.dp)
    ) {
        val w = size.width
        val h = size.height
        val cx = if (holdingChecklist) w * 0.62f else w * 0.50f

        // Soft ground shadow
        drawOval(
            color = Color(0x33000000),
            topLeft = Offset(cx - w * 0.25f, h * 0.88f),
            size = Size(w * 0.50f, h * 0.09f)
        )

        // Sprout stem on head
        drawLine(
            color = ForestGreen,
            start = Offset(cx, h * 0.30f),
            end = Offset(cx, h * 0.14f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )

        // Left sprout leaf
        val leftLeaf = Path().apply {
            moveTo(cx, h * 0.20f)
            cubicTo(cx - w * 0.19f, h * 0.22f, cx - w * 0.29f, h * 0.08f, cx - w * 0.22f, h * 0.02f)
            cubicTo(cx - w * 0.08f, h * 0.02f, cx, h * 0.12f, cx, h * 0.20f)
            close()
        }
        drawPath(leftLeaf, color = FreshLime)

        // Right sprout leaf
        val rightLeaf = Path().apply {
            moveTo(cx, h * 0.18f)
            cubicTo(cx + w * 0.04f, h * 0.04f, cx + w * 0.21f, h * 0.00f, cx + w * 0.27f, h * 0.08f)
            cubicTo(cx + w * 0.25f, h * 0.20f, cx + w * 0.12f, h * 0.22f, cx, h * 0.18f)
            close()
        }
        drawPath(rightLeaf, color = Color(0xFF8CD236))

        // Rounded vibrant green sprout body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFCFF063), Color(0xFF79C42B), Color(0xFF429224)),
                center = Offset(cx - w * 0.07f, h * 0.42f),
                radius = w * 0.36f
            ),
            radius = w * 0.27f,
            center = Offset(cx, h * 0.52f)
        )

        // Traditional white Tamil veshti wrap around lower torso
        drawRoundRect(
            color = Color(0xFFF6F4EC),
            topLeft = Offset(cx - w * 0.21f, h * 0.64f),
            size = Size(w * 0.42f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Gold border trim on veshti
        drawLine(
            color = HarvestYellow,
            start = Offset(cx - w * 0.20f, h * 0.80f),
            end = Offset(cx + w * 0.20f, h * 0.80f),
            strokeWidth = w * 0.024f
        )

        // Friendly eyes & rosy cheeks
        drawCircle(color = TextCharcoal, radius = w * 0.036f, center = Offset(cx - w * 0.09f, h * 0.48f))
        drawCircle(color = TextCharcoal, radius = w * 0.036f, center = Offset(cx + w * 0.09f, h * 0.48f))
        drawCircle(color = CanvasWhite, radius = w * 0.013f, center = Offset(cx - w * 0.078f, h * 0.466f))
        drawCircle(color = CanvasWhite, radius = w * 0.013f, center = Offset(cx + w * 0.102f, h * 0.466f))

        drawOval(
            color = Color(0x55FF8070),
            topLeft = Offset(cx - w * 0.18f, h * 0.52f),
            size = Size(w * 0.08f, h * 0.05f)
        )
        drawOval(
            color = Color(0x55FF8070),
            topLeft = Offset(cx + w * 0.10f, h * 0.52f),
            size = Size(w * 0.08f, h * 0.05f)
        )

        // Warm smile
        val smilePath = Path().apply {
            moveTo(cx - w * 0.065f, h * 0.56f)
            quadraticTo(cx, h * 0.63f, cx + w * 0.065f, h * 0.56f)
        }
        drawPath(
            path = smilePath,
            color = TextCharcoal,
            style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
        )

        // Optional eligibility checklist clipboard on the left + cheerful raised hand on the right
        if (holdingChecklist) {
            val boardLeft = w * 0.08f
            val boardTop = h * 0.40f
            val boardW = w * 0.30f
            val boardH = h * 0.38f
            drawRoundRect(
                color = Color(0xFFD5DCD3),
                topLeft = Offset(boardLeft, boardTop),
                size = Size(boardW, boardH),
                cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
            )
            drawRoundRect(
                color = CanvasWhite,
                topLeft = Offset(boardLeft + w * 0.025f, boardTop + h * 0.03f),
                size = Size(boardW - w * 0.05f, boardH - h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            // Clipboard clip
            drawRoundRect(
                color = Color(0xFF7B8578),
                topLeft = Offset(boardLeft + boardW * 0.28f, boardTop - h * 0.02f),
                size = Size(boardW * 0.44f, h * 0.05f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
            )
            // Three green check marks + lines
            listOf(0.50f, 0.59f, 0.68f).forEach { rowY ->
                drawCircle(
                    color = ForestGreen,
                    radius = w * 0.022f,
                    center = Offset(boardLeft + w * 0.075f, h * rowY)
                )
                drawLine(
                    color = Color(0xFFB7C2B4),
                    start = Offset(boardLeft + w * 0.12f, h * rowY),
                    end = Offset(boardLeft + boardW - w * 0.05f, h * rowY),
                    strokeWidth = w * 0.022f,
                    cap = StrokeCap.Round
                )
            }
            // Cheerful green raised arm / thumbs-up on right
            drawCircle(
                color = Color(0xFF8CD236),
                radius = w * 0.055f,
                center = Offset(cx + w * 0.29f, h * 0.52f)
            )
        }

        // Optional golden trophy cup on the right side
        if (holdingTrophy) {
            drawRoundRect(
                color = HarvestYellow,
                topLeft = Offset(cx + w * 0.22f, h * 0.42f),
                size = Size(w * 0.22f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRect(
                color = Color(0xFFD6931B),
                topLeft = Offset(cx + w * 0.30f, h * 0.62f),
                size = Size(w * 0.06f, h * 0.09f)
            )
            drawRoundRect(
                color = Color(0xFFB57A12),
                topLeft = Offset(cx + w * 0.25f, h * 0.70f),
                size = Size(w * 0.16f, h * 0.05f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
            )
        }
    }
}

/**
 * Rounded pill filter chip with Fresh Lime active state matching References 1 & 2.
 */
@Composable
fun ThulirLimeFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val colors = LocalThulirColors.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.lime else colors.card,
        animationSpec = tween(180),
        label = "filter_chip_bg"
    )
    Surface(
        shape = CircleShape,
        color = bgColor,
        shadowElevation = if (selected || colors.isDark) 0.dp else 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colors.lime else colors.cardBorder
        ),
        modifier = modifier
            .clip(CircleShape)
            .thulirPressScale(onClick = onClick)
            .defaultMinSize(minHeight = 42.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) TextCharcoal else colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

/**
 * Detached, floating frosted-glass capsule bottom navigation dock matching References 1 & 2.
 * - Zero rectangular navigation background behind it.
 * - Lime pill active indicator with a small Forest Green dot centered at the bottom edge.
 * - Consistent outlined icon family, spring tab transition, light haptic feedback,
 *   and strict Android gesture navigation safe-area padding.
 */
@Composable
fun ThulirFloatingDock(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()

    val items = listOf(
        Triple(MainTab.HOME, Bilingual.tabHome(lang), Icons.Outlined.Home),
        Triple(MainTab.SCHEMES, Bilingual.tabSchemes(lang), Icons.Outlined.Layers),
        Triple(MainTab.MARKET, Bilingual.tabMarket(lang), Icons.Outlined.Storefront),
        Triple(MainTab.COMMUNITY, Bilingual.tabCommunity(lang), Icons.Outlined.Groups),
        Triple(MainTab.FARM, Bilingual.tabFarm(lang), Icons.Outlined.Eco)
    )

    val dockShape = RoundedCornerShape(38.dp)
    val ambientTint = if (colors.isDark) Color(0x88000000) else Color(0x4014271A)
    val spotTint = if (colors.isDark) Color(0xAA000000) else Color(0x6614271A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 76.dp)
                .shadow(
                    elevation = if (colors.isDark) 12.dp else 18.dp,
                    shape = dockShape,
                    ambientColor = ambientTint,
                    spotColor = spotTint
                )
                .clip(dockShape)
                .background(colors.glassDock)
                .border(BorderStroke(1.dp, colors.glassDockBorder), dockShape)
                .testTag("floating_bottom_dock"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (tab, label, icon) ->
                    val selected = tab == selectedTab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) colors.lime else Color.Transparent,
                        animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dock_pill_color"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.07f else 1.0f,
                        animationSpec = if (reducedMotion) tween(0) else spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dock_icon_scale"
                    )
                    val dotScale by animateFloatAsState(
                        targetValue = if (selected) 1f else 0f,
                        animationSpec = if (reducedMotion) tween(0) else spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dock_dot_scale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tab)
                                }
                            }
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(pillColor)
                                .padding(vertical = 7.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) TextCharcoal else colors.textPrimary.copy(alpha = 0.82f),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .scale(iconScale)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) TextCharcoal else colors.textSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .scale(dotScale)
                                .clip(CircleShape)
                                .background(if (selected) ForestGreen else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Outlined filter chip with leading icon and trailing dropdown chevron (Marketplace Reference 1 Screen 3).
 */
@Composable
fun ThulirOutlinedDropdownChip(
    text: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = true,
    testTag: String? = null
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = CircleShape,
        color = if (selected) colors.selectedCard else colors.card,
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colors.forest else colors.cardBorder
        ),
        modifier = modifier
            .clip(CircleShape)
            .thulirPressScale(onClick = onClick)
            .defaultMinSize(minHeight = 42.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (selected) colors.forest else colors.textPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) colors.forest else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showChevron) {
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (selected) colors.forest else colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

data class MonthlyFinanceBar(
    val monthLabel: String,
    val incomeAmount: Double,
    val expenseAmount: Double
)

/**
 * Animated grouped monthly vertical bar chart matching Reference 2 Screen 2 (My Farm — Season balance).
 * Income bars render in Forest-to-Lime green; Expense bars render in Harvest Yellow.
 */
@Composable
fun SeasonMonthlyBarChart(
    bars: List<MonthlyFinanceBar>,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(bars, reducedMotion) {
        if (!reducedMotion) started = true
    }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "monthly_bar_anim"
    )

    val maxRaw = remember(bars) {
        bars.maxOfOrNull { maxOf(it.incomeAmount, it.expenseAmount) }?.coerceAtLeast(4000.0) ?: 16000.0
    }
    // Round up nicely to nearest 4,000 for clean Y-axis ticks
    val yAxisMax = remember(maxRaw) {
        val step = 4000.0
        (kotlin.math.ceil(maxRaw / step) * step).coerceAtLeast(16000.0)
    }
    val yTicks = remember(yAxisMax) {
        listOf(yAxisMax, yAxisMax * 0.75, yAxisMax * 0.50, yAxisMax * 0.25, 0.0)
    }
    val gridColor = colors.cardBorder.copy(alpha = 0.65f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Y-axis tick labels
            Column(
                modifier = Modifier
                    .width(34.dp)
                    .height(144.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                yTicks.forEach { tick ->
                    val label = if (tick <= 0.0) "0" else "${(tick / 1000.0).toInt()}K"
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            // Grouped bars Canvas
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(136.dp)
            ) {
                val w = size.width
                val h = size.height
                // 4 subtle horizontal guide lines + baseline
                for (i in 0..4) {
                    val y = h * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                if (bars.isEmpty()) return@Canvas
                val groupWidth = w / bars.size
                val barWidth = (groupWidth * 0.27f).coerceIn(10.dp.toPx(), 18.dp.toPx())
                val gap = 4.dp.toPx()
                val corner = CornerRadius(barWidth * 0.35f, barWidth * 0.35f)

                bars.forEachIndexed { idx, item ->
                    val cx = groupWidth * idx + groupWidth / 2f
                    val incFrac = ((item.incomeAmount / yAxisMax).toFloat().coerceIn(0f, 1f)) * progress
                    val expFrac = ((item.expenseAmount / yAxisMax).toFloat().coerceIn(0f, 1f)) * progress

                    val incH = (h * incFrac).coerceAtLeast(if (item.incomeAmount > 0) 4.dp.toPx() else 0f)
                    val expH = (h * expFrac).coerceAtLeast(if (item.expenseAmount > 0) 4.dp.toPx() else 0f)

                    if (incH > 0f) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF72BC3A), ForestGreen),
                                startY = h - incH,
                                endY = h
                            ),
                            topLeft = Offset(cx - barWidth - gap / 2f, h - incH),
                            size = Size(barWidth, incH),
                            cornerRadius = corner
                        )
                    }
                    if (expH > 0f) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFBD15B), HarvestYellow),
                                startY = h - expH,
                                endY = h
                            ),
                            topLeft = Offset(cx + gap / 2f, h - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 42.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.monthLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

data class DonutSegment(
    val label: String,
    val amount: Double,
    val color: Color
)

/**
 * Animated Expense Breakdown Donut Chart with centered total matching Reference 2 Screen 2.
 */
@Composable
fun ExpenseDonutChart(
    segments: List<DonutSegment>,
    totalDisplay: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(segments, reducedMotion) {
        if (!reducedMotion) started = true
    }
    val sweepProgress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 720, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )
    val total = remember(segments) { segments.sumOf { it.amount }.coerceAtLeast(1.0) }
    val trackColor = colors.cardBorder.copy(alpha = 0.45f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 22.dp.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Base track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
            )

            var startAngle = -90f
            val gapDeg = if (segments.size > 1) 3.5f else 0f
            segments.forEach { seg ->
                val rawSweep = (seg.amount / total).toFloat() * 360f * sweepProgress
                val drawSweep = (rawSweep - gapDeg).coerceAtLeast(0f)
                if (drawSweep > 0.5f) {
                    drawArc(
                        color = seg.color,
                        startAngle = startAngle,
                        sweepAngle = drawSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                    )
                }
                startAngle += rawSweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = totalDisplay,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Animated Farm Health Score circular ring matching Reference 2 Screen 3 (Profile).
 */
@Composable
fun FarmHealthRing(
    score: Int,
    modifier: Modifier = Modifier
) {
    val clamped = score.coerceIn(0, 100)
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(clamped, reducedMotion) {
        if (!reducedMotion) started = true
    }
    val progress by animateFloatAsState(
        targetValue = if (started) clamped / 100f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 750, easing = FastOutSlowInEasing),
        label = "health_ring"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 10.dp.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = CanvasWhite.copy(alpha = 0.20f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(FreshLime, Color(0xFFD2F366), FreshLime)
                ),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "$clamped",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp
                ),
                color = CanvasWhite
            )
            Text(
                text = "/100",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CanvasWhite.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

