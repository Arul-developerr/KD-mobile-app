package com.example.ui.buddy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.BuddyConversationSession
import com.example.ai.SystemIntent
import com.example.ai.VoiceAiState
import com.example.ai.VoiceConversationTurn
import com.example.data.Bilingual
import com.example.data.CropTask
import com.example.data.EligibilityInput
import com.example.data.EligibilityMatch
import com.example.data.ExpenseEntry
import com.example.data.MandiCommodity
import com.example.data.SeedCatalog
import com.example.data.UserProfile
import com.example.ui.components.AnimatedRainCloudIcon
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestSoft
import com.example.ui.theme.HarvestText
import com.example.ui.theme.LocalThulirColors
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BuddyLiveContext(
    val profile: UserProfile,
    val expenses: List<ExpenseEntry>,
    val cropTasks: List<CropTask>,
    val eligibilityInput: EligibilityInput,
    val isOffline: Boolean,
    val lastSyncLabel: String
)

private fun formatInr(amount: Double): String {
    val nf = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${nf.format(amount.toLong())}"
}

private fun currentShortTime(): String =
    SimpleDateFormat("h:mm a", Locale.US).format(Date())

private fun inferCardIntent(query: String, parsedIntent: SystemIntent?): SystemIntent {
    if (parsedIntent != null && parsedIntent != SystemIntent.GENERAL_AGRI) {
        return parsedIntent
    }
    val q = query.lowercase()
    return when {
        q.contains("price") || q.contains("mandi") || q.contains("rate") || q.contains("விலை") || q.contains("மண்டி") ->
            SystemIntent.MANDI_PRICES
        q.contains("rain") || q.contains("weather") || q.contains("forecast") || q.contains("மழை") || q.contains("வானிலை") ->
            SystemIntent.WEATHER_ALERT
        q.contains("scheme") || q.contains("subsidy") || q.contains("acre") || q.contains("pm-kisan") || q.contains("திட்ட") || q.contains("மானியம்") ->
            SystemIntent.GOVT_SCHEMES
        q.contains("expense") || q.contains("profit") || q.contains("income") || q.contains("balance") || q.contains("செலவு") || q.contains("லாபம்") ->
            SystemIntent.FARM_FINANCES
        q.contains("calendar") || q.contains("stage") || q.contains("harvest") || q.contains("நாட்காட்டி") || q.contains("அறுவடை") ->
            SystemIntent.CROP_CALENDAR
        else -> parsedIntent ?: SystemIntent.GENERAL_AGRI
    }
}

private fun matchCommodityForQuery(query: String, profile: UserProfile): MandiCommodity? {
    val q = query.lowercase()
    return when {
        q.contains("tomato") || q.contains("தக்காளி") -> SeedCatalog.mandiCommodities.firstOrNull { it.cropName.equals("Tomato", true) }
        q.contains("banana") || q.contains("வாழை") -> SeedCatalog.mandiCommodities.firstOrNull { it.cropName.equals("Banana", true) }
        q.contains("paddy") || q.contains("rice") || q.contains("samba") || q.contains("நெல்") -> SeedCatalog.mandiCommodities.firstOrNull { it.cropName.equals("Paddy", true) }
        else -> {
            val primary = profile.crops.firstOrNull().orEmpty()
            SeedCatalog.mandiCommodities.firstOrNull { it.cropName.equals(primary, true) }
                ?: SeedCatalog.mandiCommodities.firstOrNull()
        }
    }
}

/**
 * Screen 2 — AI Text Conversation (Reference Image 2, Middle Screen).
 * Displays continuous multi-turn messages, rich contextual cards (Mandi, Weather, Schemes, Farm),
 * live streaming answers, animated typing indicator, Copy/Listen/Retry controls, and auto-scroll.
 */
@Composable
fun ChatConversation(
    turns: List<VoiceConversationTurn>,
    aiState: VoiceAiState,
    pendingQuery: String?,
    liveContext: BuddyLiveContext,
    language: String,
    speakingTurnId: String?,
    onToggleSpeak: (turnId: String, text: String) -> Unit,
    onRetry: (query: String) -> Unit,
    onCopiedToast: (String) -> Unit,
    onOpenComparePrices: () -> Unit,
    onOpenWeatherMandi: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenSchemesTab: () -> Unit,
    onOpenFarmTab: () -> Unit,
    onOpenCropCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val isLoading = aiState is VoiceAiState.Loading
    val streamingState = aiState as? VoiceAiState.Streaming
    val errorState = aiState as? VoiceAiState.Error

    val totalScrollItems = turns.size +
        (if (isLoading || streamingState != null || errorState != null) 2 else 0)

    LaunchedEffect(totalScrollItems, streamingState?.answer?.length) {
        val targetIndex = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
        if (targetIndex > 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("buddy_chat_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(turns, key = { it.id }) { turn ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UserMessageBubble(
                    text = turn.query,
                    timestamp = turn.timestampLabel.ifBlank { currentShortTime() }
                )
                ContextualResponseCard(
                    turnId = turn.id,
                    query = turn.query,
                    answerText = turn.answer,
                    intent = inferCardIntent(turn.query, turn.interpretation?.intent),
                    liveContext = liveContext,
                    language = language,
                    isSpeaking = speakingTurnId == turn.id,
                    onToggleSpeak = { onToggleSpeak(turn.id, turn.answer) },
                    onCopiedToast = onCopiedToast,
                    onOpenComparePrices = onOpenComparePrices,
                    onOpenWeatherMandi = onOpenWeatherMandi,
                    onOpenSchemeDetail = onOpenSchemeDetail,
                    onOpenSchemesTab = onOpenSchemesTab,
                    onOpenFarmTab = onOpenFarmTab,
                    onOpenCropCalendar = onOpenCropCalendar
                )
            }
        }

        // In-flight Loading / Streaming / Error turn
        val activeQuery = when {
            streamingState != null -> streamingState.query
            errorState != null -> errorState.query
            isLoading && !pendingQuery.isNullOrBlank() -> pendingQuery
            else -> null
        }

        if (!activeQuery.isNullOrBlank()) {
            item(key = "active_user_query") {
                UserMessageBubble(
                    text = activeQuery,
                    timestamp = currentShortTime()
                )
            }
        }

        if (isLoading) {
            item(key = "buddy_typing_indicator") {
                BuddyTypingIndicator(language = language)
            }
        } else if (streamingState != null) {
            item(key = "buddy_streaming_card") {
                ContextualResponseCard(
                    turnId = "streaming",
                    query = streamingState.query,
                    answerText = streamingState.answer,
                    intent = inferCardIntent(streamingState.query, null),
                    liveContext = liveContext,
                    language = language,
                    isSpeaking = false,
                    onToggleSpeak = { onToggleSpeak("streaming", streamingState.answer) },
                    onCopiedToast = onCopiedToast,
                    onOpenComparePrices = onOpenComparePrices,
                    onOpenWeatherMandi = onOpenWeatherMandi,
                    onOpenSchemeDetail = onOpenSchemeDetail,
                    onOpenSchemesTab = onOpenSchemesTab,
                    onOpenFarmTab = onOpenFarmTab,
                    onOpenCropCalendar = onOpenCropCalendar
                )
            }
        } else if (errorState != null) {
            item(key = "buddy_error_card") {
                BuddyErrorBubble(
                    message = errorState.message,
                    language = language,
                    onRetry = {
                        if (errorState.query.isNotBlank()) onRetry(errorState.query)
                    }
                )
            }
        }
    }
}

/**
 * Right-aligned Forest Green user message bubble with timestamp and double checkmarks.
 */
@Composable
fun UserMessageBubble(
    text: String,
    timestamp: String,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(if (reducedMotion) 0 else 200)) + slideInVertically(
            tween(if (reducedMotion) 0 else 200),
            initialOffsetY = { it / 5 }
        )
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = 20.dp,
                    bottomEnd = 6.dp
                ),
                color = ForestGreen,
                shadowElevation = 2.dp,
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp
                        ),
                        color = CanvasWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = timestamp,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CanvasWhite.copy(alpha = 0.80f)
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            tint = CanvasWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Intelligent contextual response card pairing BuddyChatAvatar with live farm data cards
 * (Mandi Price, Weather, Schemes, Farm Management) and Gemini's natural bilingual reply.
 */
@Composable
fun ContextualResponseCard(
    turnId: String,
    query: String,
    answerText: String,
    intent: SystemIntent,
    liveContext: BuddyLiveContext,
    language: String,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onCopiedToast: (String) -> Unit,
    onOpenComparePrices: () -> Unit,
    onOpenWeatherMandi: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenSchemesTab: () -> Unit,
    onOpenFarmTab: () -> Unit,
    onOpenCropCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val clipboard = LocalClipboardManager.current
    val lightLimeBg = if (colors.isDark) colors.selectedCard else Color(0xFFEAF3D7)
    val darkLabelColor = if (colors.isDark) colors.textPrimary else Color(0xFF15271A)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        BuddyChatAvatar(size = 38.dp)
        Spacer(Modifier.width(10.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (intent) {
                SystemIntent.MANDI_PRICES, SystemIntent.INPUT_PRICES -> {
                    val commodity = remember(query, liveContext.profile) {
                        matchCommodityForQuery(query, liveContext.profile)
                    }
                    ThulirElevatedCard(
                        cornerRadius = 22.dp,
                        elevation = 7.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buddy_card_mandi")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${liveContext.profile.district} ${Bilingual.pick(language, "mandi", "மண்டி")}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = darkLabelColor,
                                    modifier = Modifier.weight(1f)
                                )
                                DataStatusBadge(
                                    isOffline = liveContext.isOffline,
                                    label = if (liveContext.isOffline) {
                                        Bilingual.pick(language, "Cached", "சேமிப்பு")
                                    } else {
                                        liveContext.lastSyncLabel.ifBlank { Bilingual.pick(language, "Today", "இன்று") }
                                    }
                                )
                            }

                            if (commodity != null) {
                                Spacer(Modifier.height(10.dp))
                                PhotoAsset(
                                    imageKey = cropImageKey(commodity.cropName),
                                    contentDescription = commodity.cropName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(114.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                )
                                Spacer(Modifier.height(12.dp))
                                val priceParts = commodity.priceDisplay.split("/")
                                val unitLabel = priceParts.getOrNull(1)?.trim()
                                    ?: commodity.unit.takeIf { it.isNotBlank() }
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = priceParts.firstOrNull()?.trim() ?: commodity.priceDisplay,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = darkLabelColor
                                    )
                                    if (!unitLabel.isNullOrBlank()) {
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "/ $unitLabel",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                            color = colors.textSecondary,
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${commodity.variety} ${commodity.cropName.lowercase()}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.textSecondary
                                    )
                                    Surface(shape = CircleShape, color = lightLimeBg) {
                                        Text(
                                            text = commodity.changeLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (colors.isDark) colors.lime else ForestGreen,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            } else {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = Bilingual.pick(
                                        language,
                                        "Live mandi feed is currently unavailable. Showing assistant guidance below.",
                                        "நேரடி மண்டி விலை தற்போது கிடைக்கவில்லை."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            if (answerText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = answerText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 15.5.sp,
                                        lineHeight = 22.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            CardListenAndCopyBar(
                                language = language,
                                isSpeaking = isSpeaking,
                                onToggleSpeak = onToggleSpeak,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(answerText))
                                    onCopiedToast(Bilingual.pick(language, "Copied response", "பதில் நகலெடுக்கப்பட்டது"))
                                }
                            )
                        }
                    }

                    ContextualFollowUpActionBar(
                        icon = Icons.Outlined.BarChart,
                        label = Bilingual.pick(language, "Compare nearby markets", "அருகிலுள்ள சந்தைகளை ஒப்பிடு"),
                        onClick = onOpenComparePrices,
                        testTag = "buddy_action_compare_markets"
                    )
                }

                SystemIntent.WEATHER_ALERT -> {
                    val today = remember { SeedCatalog.weather5Day.firstOrNull() }
                    ThulirElevatedCard(
                        cornerRadius = 22.dp,
                        elevation = 7.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buddy_card_weather")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${liveContext.profile.village}, ${liveContext.profile.district}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = darkLabelColor
                                    )
                                    Text(
                                        text = if (liveContext.isOffline) {
                                            Bilingual.pick(language, "Cached forecast · ${liveContext.lastSyncLabel}", "சேமித்த வானிலை")
                                        } else {
                                            Bilingual.pick(language, "Local agricultural weather", "உள்ளூர் வேளாண் வானிலை")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                                AnimatedRainCloudIcon(
                                    tint = ForestGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            if (today != null) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "${today.tempC}°C",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = darkLabelColor
                                    )
                                    Surface(shape = CircleShape, color = lightLimeBg) {
                                        Text(
                                            text = Bilingual.pick(language, "Rain likely · 70%", "மழை வாய்ப்பு · 70%"),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (colors.isDark) colors.lime else DeepGreen,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            if (answerText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = answerText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 15.5.sp,
                                        lineHeight = 22.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            CardListenAndCopyBar(
                                language = language,
                                isSpeaking = isSpeaking,
                                onToggleSpeak = onToggleSpeak,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(answerText))
                                    onCopiedToast(Bilingual.pick(language, "Copied response", "பதில் நகலெடுக்கப்பட்டது"))
                                }
                            )
                        }
                    }

                    ContextualFollowUpActionBar(
                        icon = Icons.Outlined.WbCloudy,
                        label = Bilingual.pick(language, "View full forecast", "முழு வானிலை முன்னறிவிப்பு"),
                        onClick = onOpenWeatherMandi,
                        testTag = "buddy_action_weather_forecast"
                    )
                }

                SystemIntent.GOVT_SCHEMES -> {
                    val matchedScheme = remember(liveContext.eligibilityInput) {
                        SeedCatalog.schemes.firstOrNull {
                            SeedCatalog.evaluateEligibility(it, liveContext.eligibilityInput) == EligibilityMatch.ELIGIBLE
                        } ?: SeedCatalog.schemes.firstOrNull()
                    }
                    ThulirElevatedCard(
                        cornerRadius = 22.dp,
                        elevation = 7.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buddy_card_scheme")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (matchedScheme != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = CircleShape, color = lightLimeBg) {
                                        Text(
                                            text = if (matchedScheme.level.equals("STATE", true)) {
                                                Bilingual.pick(language, "State scheme", "மாநில திட்டம்")
                                            } else {
                                                Bilingual.pick(language, "Central scheme", "மத்திய திட்டம்")
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (colors.isDark) colors.lime else DeepGreen,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(shape = CircleShape, color = if (colors.isDark) colors.harvestSoft else HarvestSoft) {
                                        Text(
                                            text = Bilingual.pick(
                                                language,
                                                "${matchedScheme.daysLeft} days left",
                                                "${matchedScheme.daysLeft} நாட்கள்"
                                            ),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (colors.isDark) colors.harvestText else HarvestText,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (language == "ta") matchedScheme.titleTa else matchedScheme.titleEn,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = darkLabelColor
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (language == "ta") matchedScheme.shortBenefitTa else matchedScheme.shortBenefitEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ForestGreen
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = Bilingual.pick(
                                            language,
                                            "Eligible for ${formatAcres(liveContext.profile.landSizeAcres, "en")} · Docs: ${matchedScheme.requiredDocs.take(2).joinToString(", ")}",
                                            "${formatAcres(liveContext.profile.landSizeAcres, "ta")} தகுதி · ஆவணங்கள்: ${matchedScheme.requiredDocs.take(2).joinToString(", ")}"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            if (answerText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = answerText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 15.5.sp,
                                        lineHeight = 22.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            CardListenAndCopyBar(
                                language = language,
                                isSpeaking = isSpeaking,
                                onToggleSpeak = onToggleSpeak,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(answerText))
                                    onCopiedToast(Bilingual.pick(language, "Copied response", "பதில் நகலெடுக்கப்பட்டது"))
                                }
                            )
                        }
                    }

                    ContextualFollowUpActionBar(
                        icon = Icons.Outlined.AccountBalance,
                        label = Bilingual.pick(language, "View scheme details", "திட்ட விவரங்களைப் பார்"),
                        onClick = {
                            if (matchedScheme != null) onOpenSchemeDetail(matchedScheme.id) else onOpenSchemesTab()
                        },
                        testTag = "buddy_action_view_scheme"
                    )
                }

                SystemIntent.FARM_FINANCES, SystemIntent.CROP_CALENDAR -> {
                    val totalIncome = remember(liveContext.expenses) {
                        liveContext.expenses.filter { it.entryType == "INCOME" }.sumOf { it.amount }
                    }
                    val totalExpense = remember(liveContext.expenses) {
                        liveContext.expenses.filter { it.entryType == "EXPENSE" }.sumOf { it.amount }
                    }
                    val profit = totalIncome - totalExpense
                    val nextTask = remember(liveContext.cropTasks) {
                        liveContext.cropTasks.sortedBy { it.orderIndex }.firstOrNull { !it.completed }
                    }

                    ThulirElevatedCard(
                        cornerRadius = 22.dp,
                        elevation = 7.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buddy_card_farm")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = Bilingual.pick(language, "My farm snapshot", "என் பண்ணை சுருக்கம்"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = darkLabelColor
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FarmMiniMetric(
                                    label = Bilingual.pick(language, "Profit", "லாபம்"),
                                    value = formatInr(profit),
                                    highlight = ForestGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                FarmMiniMetric(
                                    label = Bilingual.pick(language, "Income", "வருமானம்"),
                                    value = formatInr(totalIncome),
                                    highlight = darkLabelColor,
                                    modifier = Modifier.weight(1f)
                                )
                                FarmMiniMetric(
                                    label = Bilingual.pick(language, "Expenses", "செலவு"),
                                    value = formatInr(totalExpense),
                                    highlight = Color(0xFFC47D12),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (nextTask != null) {
                                Spacer(Modifier.height(10.dp))
                                Surface(shape = RoundedCornerShape(14.dp), color = lightLimeBg, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "${nextTask.stageTitle}: ${nextTask.subtitle} (${nextTask.dateLabel})",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = darkLabelColor,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (answerText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = answerText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 15.5.sp,
                                        lineHeight = 22.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            CardListenAndCopyBar(
                                language = language,
                                isSpeaking = isSpeaking,
                                onToggleSpeak = onToggleSpeak,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(answerText))
                                    onCopiedToast(Bilingual.pick(language, "Copied response", "பதில் நகலெடுக்கப்பட்டது"))
                                }
                            )
                        }
                    }

                    ContextualFollowUpActionBar(
                        icon = if (intent == SystemIntent.CROP_CALENDAR) Icons.Outlined.CalendarMonth else Icons.Outlined.Eco,
                        label = if (intent == SystemIntent.CROP_CALENDAR) {
                            Bilingual.pick(language, "Open crop calendar", "பயிர் நாட்காட்டியைத் திற")
                        } else {
                            Bilingual.pick(language, "Open season finances", "பருவ கணக்கைத் திற")
                        },
                        onClick = if (intent == SystemIntent.CROP_CALENDAR) onOpenCropCalendar else onOpenFarmTab,
                        testTag = "buddy_action_farm"
                    )
                }

                else -> {
                    ThulirElevatedCard(
                        cornerRadius = 22.dp,
                        elevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buddy_card_general")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = answerText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 23.sp
                                ),
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(12.dp))
                            CardListenAndCopyBar(
                                language = language,
                                isSpeaking = isSpeaking,
                                onToggleSpeak = onToggleSpeak,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(answerText))
                                    onCopiedToast(Bilingual.pick(language, "Copied response", "பதில் நகலெடுக்கப்பட்டது"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DataStatusBadge(
    isOffline: Boolean,
    label: String
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = CircleShape,
        color = if (isOffline) colors.harvestSoft else colors.selectedCard
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isOffline) colors.harvestText else colors.forest,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun FarmMiniMetric(
    label: String,
    value: String,
    highlight: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.warmSurface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = highlight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CardListenAndCopyBar(
    language: String,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalThulirColors.current
    val pillColor = if (colors.isDark) colors.selectedCard else Color(0xFFEAF3D7)
    val fgColor = if (colors.isDark) colors.lime else DeepGreen

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isSpeaking) ForestGreen else pillColor,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 44.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleSpeak)
                .testTag("buddy_listen_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = if (isSpeaking) CanvasWhite else fgColor,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isSpeaking) {
                        Bilingual.pick(language, "Stop audio", "நிறுத்து")
                    } else {
                        Bilingual.pick(language, "Listen", "கேளுங்கள்")
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isSpeaking) CanvasWhite else fgColor
                )
            }
        }

        IconButton(
            onClick = onCopy,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.warmSurface)
                .testTag("buddy_copy_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = Bilingual.pick(language, "Copy response", "நகலெடு"),
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ContextualFollowUpActionBar(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (colors.isDark) colors.selectedCard else Color(0xFFEAF3D7),
        border = BorderStroke(1.dp, if (colors.isDark) colors.cardBorder else ForestGreen.copy(alpha = 0.14f)),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (colors.isDark) colors.lime else ForestGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                ),
                color = if (colors.isDark) colors.textPrimary else DeepGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = if (colors.isDark) colors.lime else ForestGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Animated typing indicator shown while Thulir Buddy is thinking/connecting to Gemini.
 */
@Composable
fun BuddyTypingIndicator(
    language: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val reducedMotion = rememberReducedMotion()
    val infinite = rememberInfiniteTransition(label = "buddy_typing")

    val dotAlphas = (0..2).map { index ->
        if (reducedMotion) {
            0.8f
        } else {
            val anim by infinite.animateFloat(
                initialValue = 0.25f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(560, delayMillis = index * 140, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "typing_dot_$index"
            )
            anim
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BuddyChatAvatar(size = 38.dp)
        Spacer(Modifier.width(10.dp))
        ThulirElevatedCard(
            cornerRadius = 20.dp,
            elevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                dotAlphas.forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .alpha(alpha)
                            .clip(CircleShape)
                            .background(ForestGreen)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = Bilingual.pick(language, "Thinking...", "யோசிக்கிறேன்..."),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun BuddyErrorBubble(
    message: String,
    language: String,
    onRetry: () -> Unit
) {
    val colors = LocalThulirColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        BuddyChatAvatar(size = 38.dp)
        Spacer(Modifier.width(10.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.errorSoft,
            border = BorderStroke(1.dp, colors.error.copy(alpha = 0.35f)),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = Bilingual.pick(
                        language,
                        "Couldn't fetch a live response right now.",
                        "இப்போது பதிலைப் பெற முடியவில்லை."
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.error
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = CircleShape,
                    color = ForestGreen,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onRetry)
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("buddy_retry_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, tint = CanvasWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = Bilingual.pick(language, "Retry", "மீண்டும் முயற்சி"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CanvasWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Conversation History modal bottom sheet allowing users to start a fresh chat
 * or revisit earlier Thulir Buddy conversations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationHistorySheet(
    sessions: List<BuddyConversationSession>,
    activeSessionId: String,
    language: String,
    onSelectSession: (String) -> Unit,
    onStartNewConversation: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalThulirColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Bilingual.pick(language, "Conversation history", "உரையாடல் வரலாறு"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textSecondary)
                }
            }

            ThulirPrimaryPillButton(
                text = Bilingual.pick(language, "New conversation", "புதிய உரையாடல்"),
                icon = Icons.Outlined.Add,
                onClick = {
                    onStartNewConversation()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "buddy_new_conversation_button"
            )

            if (sessions.isEmpty()) {
                Text(
                    text = Bilingual.pick(
                        language,
                        "Your conversations with Thulir Buddy will appear here.",
                        "துளிர் தோழருடனான உங்கள் உரையாடல்கள் இங்கே காட்டப்படும்."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                HorizontalDivider(color = colors.cardBorder)
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sessions, key = { it.id }) { session ->
                        val isActive = session.id == activeSessionId
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isActive) colors.selectedCard else colors.warmSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isActive) ForestGreen.copy(alpha = 0.5f) else colors.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    onSelectSession(session.id)
                                    onDismiss()
                                }
                                .testTag("buddy_history_item_${session.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = if (isActive) ForestGreen else colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${session.turns.size} ${Bilingual.pick(language, "messages", "செய்திகள்")} · ${session.updatedAtLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
