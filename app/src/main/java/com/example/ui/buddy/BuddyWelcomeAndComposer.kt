package com.example.ui.buddy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.UserProfile
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LocalThulirColors
import kotlinx.coroutines.delay

data class BuddySuggestionItem(
    val id: String,
    val imageKey: String,
    val question: String
)

private val INVALID_USER_NAMES = setOf(
    "noaccount",
    "no",
    "null",
    "undefined",
    "unknown",
    "anonymous",
    "guest",
    "user",
    "n/a"
)

/**
 * Safely extracts the logged-in farmer's first name for greetings.
 * Never returns Noaccount, undefined, null, or blank strings.
 */
fun safeFarmerFirstName(fullName: String?): String? {
    val cleaned = fullName?.trim().orEmpty()
    if (cleaned.isBlank()) return null
    val lowerFull = cleaned.lowercase()
    if (lowerFull in INVALID_USER_NAMES || lowerFull.startsWith("noaccount") || lowerFull.startsWith("no account")) {
        return null
    }
    val firstToken = cleaned.split(Regex("\\s+")).firstOrNull()?.trim().orEmpty()
    if (firstToken.length < 2 || firstToken.lowercase() in INVALID_USER_NAMES) {
        return null
    }
    return firstToken
}

internal fun formatAcres(acres: Double, language: String): String {
    val num = if (acres <= 0.0) 2.0 else acres
    val formatted = if (num % 1.0 == 0.0) num.toInt().toString() else String.format("%.1f", num)
    return if (language == "ta") "$formatted ஏக்கர்" else "$formatted ${if (formatted == "1") "acre" else "acres"}"
}

private fun cropToTamil(crop: String): String = when (crop.trim().lowercase()) {
    "paddy", "rice" -> "நெல்"
    "banana" -> "வாழை"
    "tomato", "tomatoes" -> "தக்காளி"
    "coconut" -> "தென்னை"
    "sugarcane" -> "கரும்பு"
    "vegetables" -> "காய்கறி"
    else -> crop
}

internal fun cropImageKey(crop: String): String = when (crop.trim().lowercase()) {
    "banana" -> "banana"
    "coconut" -> "coconut"
    "tomato", "tomatoes" -> "tomatoes"
    "vegetables" -> "vegetables"
    else -> "paddy_seeds"
}

/**
 * Screen 1 — Thulir Buddy AI Welcome Page (Reference Image 2, Left Screen).
 * Displays the Tamil Nadu paddy landscape hero + animated 3D Thulir Buddy mascot,
 * personalized bilingual greeting, and 3 staggered quick suggestion cards.
 */
@Composable
fun AssistantWelcome(
    profile: UserProfile,
    language: String,
    onSelectSuggestion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val reducedMotion = rememberReducedMotion()
    val firstName = remember(profile.fullName) { safeFarmerFirstName(profile.fullName) }
    val primaryCrop = remember(profile.crops) { profile.crops.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Paddy" }
    val acresLabel = remember(profile.landSizeAcres, language) { formatAcres(profile.landSizeAcres, language) }

    val suggestions = remember(primaryCrop, acresLabel, language) {
        val cropLower = primaryCrop.lowercase()
        val cropTa = cropToTamil(primaryCrop)
        listOf(
            BuddySuggestionItem(
                id = "price",
                imageKey = cropImageKey(primaryCrop),
                question = if (language == "ta") {
                    "இன்றைய $cropTa விலை என்ன?"
                } else {
                    "Today's $cropLower price?"
                }
            ),
            BuddySuggestionItem(
                id = "weather",
                imageKey = "weather_hills",
                question = if (language == "ta") {
                    "இன்று மழை பெய்யுமா?"
                } else {
                    "Will it rain today?"
                }
            ),
            BuddySuggestionItem(
                id = "schemes",
                imageKey = "welcome_schemes",
                question = if (language == "ta") {
                    "$acresLabel அரசு திட்டங்கள்?"
                } else {
                    "Schemes for $acresLabel?"
                }
            )
        )
    }

    var cardsVisible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            delay(60)
            cardsVisible = true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("buddy_welcome_screen"),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Landscape + Animated 3D Mascot
        item(key = "buddy_hero") {
            BuddyLandscapeHero()
        }

        // Personalized Tamil Greeting + Helper Prompt
        item(key = "buddy_greeting") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
            ) {
                Text(
                    text = if (firstName != null) "வணக்கம், $firstName!" else "வணக்கம்!",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 35.sp
                    ),
                    color = if (colors.isDark) colors.textPrimary else Color(0xFF15271A),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = Bilingual.pick(
                        language,
                        "How can I help your farm?",
                        "உங்கள் பண்ணைக்கு எப்படி உதவலாம்?"
                    ),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary
                )
            }
        }

        item(key = "buddy_gap") {
            Spacer(Modifier.height(2.dp))
        }

        // Three vertically stacked interactive suggestion cards with staggered entrance
        itemsIndexed(suggestions, key = { _, item -> item.id }) { index, item ->
            AnimatedVisibility(
                visible = cardsVisible,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = if (reducedMotion) 0 else 240,
                        delayMillis = if (reducedMotion) 0 else index * 65,
                        easing = FastOutSlowInEasing
                    )
                ) + slideInVertically(
                    animationSpec = tween(
                        durationMillis = if (reducedMotion) 0 else 240,
                        delayMillis = if (reducedMotion) 0 else index * 65,
                        easing = FastOutSlowInEasing
                    ),
                    initialOffsetY = { it / 4 }
                )
            ) {
                SuggestedQuestionCard(
                    item = item,
                    onClick = { onSelectSuggestion(item.question) },
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }
    }
}

/**
 * Interactive suggestion card with photographic thumbnail, readable bold question, and right chevron.
 */
@Composable
fun SuggestedQuestionCard(
    item: BuddySuggestionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        elevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
            .testTag("buddy_suggestion_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PhotoAsset(
                imageKey = item.imageKey,
                contentDescription = item.question,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 78.dp, height = 56.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = item.question,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                ),
                color = if (colors.isDark) colors.textPrimary else Color(0xFF15271A),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Sticky bottom message composer with rounded white input, Forest Green border,
 * and circular 48dp green send button. Respects device keyboard & navigation bar insets.
 */
@Composable
fun MessageComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    language: String,
    isSending: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val focusManager = LocalFocusManager.current
    val canSend = value.trim().isNotEmpty() && !isSending

    Surface(
        color = colors.warmSurface,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = colors.card,
                border = BorderStroke(
                    width = 1.25.dp,
                    color = if (colors.isDark) colors.forest.copy(alpha = 0.7f) else ForestGreen.copy(alpha = 0.65f)
                ),
                shadowElevation = if (colors.isDark) 0.dp else 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 50.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 13.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = Bilingual.pick(
                                language,
                                "Type your question...",
                                "உங்கள் கேள்வியை உள்ளிடுங்கள்..."
                            ),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = colors.textSecondary.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(ForestGreen),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (canSend) {
                                    focusManager.clearFocus()
                                    onSend()
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buddy_composer_input")
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            IconButton(
                onClick = {
                    if (canSend) {
                        focusManager.clearFocus()
                        onSend()
                    }
                },
                enabled = canSend,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (canSend) ForestGreen else ForestGreen.copy(alpha = 0.35f))
                    .testTag("buddy_composer_send")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = Bilingual.pick(language, "Send", "அனுப்பு"),
                    tint = CanvasWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
