package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ai.BuddyConversationSession
import com.example.ai.VoiceAiState
import com.example.ai.VoiceConversationTurn
import com.example.ui.buddy.AssistantHeader
import com.example.ui.buddy.AssistantModeSwitcher
import com.example.ui.buddy.AssistantWelcome
import com.example.ui.buddy.BuddyLiveContext
import com.example.ui.buddy.BuddyMode
import com.example.ui.buddy.ChatConversation
import com.example.ui.buddy.ConversationHistorySheet
import com.example.ui.buddy.MessageComposer
import com.example.ui.buddy.VoiceAssistant
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.LocalThulirColors

private enum class BuddyViewportState {
    WELCOME,
    CHAT,
    VOICE
}

/**
 * Thulir Buddy AI Assistant — Unified 3-state full-viewport mobile experience:
 * 1. Welcome (Text default when conversation is empty)
 * 2. Chat Conversation (Text mode with active multi-turn contextual cards)
 * 3. Voice Assistant (Opened ONLY when user selects Voice tab)
 *
 * Strictly opens in Text mode by default without requesting microphone permissions
 * or starting audio capture on entry.
 */
@Composable
fun ThulirBuddyScreen(
    liveContext: BuddyLiveContext,
    language: String,
    draftText: String,
    voiceTranscript: String,
    pendingQuery: String?,
    aiState: VoiceAiState,
    turns: List<VoiceConversationTurn>,
    sessions: List<BuddyConversationSession>,
    activeSessionId: String,
    onSelectLanguage: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onVoiceTranscriptChange: (String) -> Unit,
    onSendMessage: (query: String, autoSpeak: Boolean) -> Unit,
    onStartNewConversation: () -> Unit,
    onSelectSession: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopTts: () -> Unit,
    onShowToast: (String) -> Unit,
    onOpenComparePrices: () -> Unit,
    onOpenWeatherMandi: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenSchemesTab: () -> Unit,
    onOpenFarmTab: () -> Unit,
    onOpenCropCalendar: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalThulirColors.current
    val reducedMotion = rememberReducedMotion()

    // Always open in Text mode by default — never auto-activate microphone on entry
    var mode by remember { mutableStateOf(BuddyMode.TEXT) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var speakingTurnId by remember { mutableStateOf<String?>(null) }

    val hasActiveConversation = turns.isNotEmpty() ||
        !pendingQuery.isNullOrBlank() ||
        aiState is VoiceAiState.Loading ||
        aiState is VoiceAiState.Streaming ||
        aiState is VoiceAiState.Error

    val viewportState = when {
        mode == BuddyMode.VOICE -> BuddyViewportState.VOICE
        hasActiveConversation -> BuddyViewportState.CHAT
        else -> BuddyViewportState.WELCOME
    }

    val isSending = aiState is VoiceAiState.Loading || aiState is VoiceAiState.Streaming

    DisposableEffect(Unit) {
        onDispose {
            onStopTts()
        }
    }

    BackHandler {
        if (showHistorySheet) {
            showHistorySheet = false
        } else if (mode == BuddyMode.VOICE) {
            onStopTts()
            speakingTurnId = null
            mode = BuddyMode.TEXT
        } else {
            onStopTts()
            speakingTurnId = null
            onBack()
        }
    }

    fun submitTextQuery(rawQuery: String, autoSpeak: Boolean = false) {
        val cleaned = rawQuery.trim()
        if (cleaned.isEmpty() || isSending) return
        onStopTts()
        speakingTurnId = null
        mode = BuddyMode.TEXT
        onDraftChange("")
        onSendMessage(cleaned, autoSpeak)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .testTag("thulir_buddy_screen")
    ) {
        // Shared top header across Welcome, Chat, and Voice screens
        AssistantHeader(
            language = language,
            onSelectLanguage = { newLang ->
                onStopTts()
                speakingTurnId = null
                onSelectLanguage(newLang)
            },
            onOpenHistory = {
                showHistorySheet = true
            },
            onBack = {
                onStopTts()
                speakingTurnId = null
                onBack()
            },
            hasHistory = sessions.isNotEmpty() || turns.isNotEmpty()
        )

        // Shared animated segmented control: [Text | Voice]
        AssistantModeSwitcher(
            mode = mode,
            language = language,
            onSelectMode = { nextMode ->
                if (nextMode != mode) {
                    onStopTts()
                    speakingTurnId = null
                    mode = nextMode
                }
            }
        )

        // Full-viewport single-state content area
        AnimatedContent(
            targetState = viewportState,
            transitionSpec = {
                val duration = if (reducedMotion) 0 else 240
                val slideDir = if (targetState == BuddyViewportState.VOICE) 1 else -1
                (fadeIn(tween(duration, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(duration, easing = FastOutSlowInEasing)) { width ->
                        if (reducedMotion) 0 else (width * 0.08f * slideDir).toInt()
                    }) togetherWith
                    (fadeOut(tween((duration * 0.75f).toInt(), easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(duration, easing = FastOutSlowInEasing)) { width ->
                            if (reducedMotion) 0 else (-width * 0.06f * slideDir).toInt()
                        })
            },
            label = "buddy_viewport_transition",
            modifier = Modifier.weight(1f)
        ) { state ->
            when (state) {
                BuddyViewportState.WELCOME -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AssistantWelcome(
                            profile = liveContext.profile,
                            language = language,
                            onSelectSuggestion = { question ->
                                submitTextQuery(question, autoSpeak = false)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MessageComposer(
                            value = draftText,
                            onValueChange = onDraftChange,
                            onSend = { submitTextQuery(draftText, autoSpeak = false) },
                            language = language,
                            isSending = isSending
                        )
                    }
                }

                BuddyViewportState.CHAT -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ChatConversation(
                            turns = turns,
                            aiState = aiState,
                            pendingQuery = pendingQuery,
                            liveContext = liveContext,
                            language = language,
                            speakingTurnId = speakingTurnId,
                            onToggleSpeak = { turnId, answerText ->
                                if (speakingTurnId == turnId) {
                                    onStopTts()
                                    speakingTurnId = null
                                } else {
                                    speakingTurnId = turnId
                                    onSpeakText(answerText)
                                }
                            },
                            onRetry = { failedQuery ->
                                submitTextQuery(failedQuery, autoSpeak = false)
                            },
                            onCopiedToast = onShowToast,
                            onOpenComparePrices = {
                                onStopTts()
                                speakingTurnId = null
                                onOpenComparePrices()
                            },
                            onOpenWeatherMandi = {
                                onStopTts()
                                speakingTurnId = null
                                onOpenWeatherMandi()
                            },
                            onOpenSchemeDetail = { schemeId ->
                                onStopTts()
                                speakingTurnId = null
                                onOpenSchemeDetail(schemeId)
                            },
                            onOpenSchemesTab = {
                                onStopTts()
                                speakingTurnId = null
                                onOpenSchemesTab()
                            },
                            onOpenFarmTab = {
                                onStopTts()
                                speakingTurnId = null
                                onOpenFarmTab()
                            },
                            onOpenCropCalendar = {
                                onStopTts()
                                speakingTurnId = null
                                onOpenCropCalendar()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MessageComposer(
                            value = draftText,
                            onValueChange = onDraftChange,
                            onSend = { submitTextQuery(draftText, autoSpeak = false) },
                            language = language,
                            isSending = isSending
                        )
                    }
                }

                BuddyViewportState.VOICE -> {
                    VoiceAssistant(
                        language = language,
                        initialTranscript = voiceTranscript,
                        onTranscriptChanged = onVoiceTranscriptChange,
                        onConfirmSendQuestion = { confirmedSpeech ->
                            onVoiceTranscriptChange("")
                            submitTextQuery(confirmedSpeech, autoSpeak = true)
                        },
                        onBackToText = {
                            onStopTts()
                            speakingTurnId = null
                            mode = BuddyMode.TEXT
                        },
                        onStopTts = {
                            onStopTts()
                            speakingTurnId = null
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    if (showHistorySheet) {
        ConversationHistorySheet(
            sessions = sessions,
            activeSessionId = activeSessionId,
            language = language,
            onSelectSession = { sessionId ->
                showHistorySheet = false
                onStopTts()
                speakingTurnId = null
                onSelectSession(sessionId)
                mode = BuddyMode.TEXT
            },
            onStartNewConversation = {
                showHistorySheet = false
                onStopTts()
                speakingTurnId = null
                onStartNewConversation()
                mode = BuddyMode.TEXT
            },
            onDismiss = { showHistorySheet = false }
        )
    }
}
