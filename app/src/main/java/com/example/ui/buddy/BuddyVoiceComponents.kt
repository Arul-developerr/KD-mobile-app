package com.example.ui.buddy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.Bilingual
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.LocalThulirColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private enum class VoiceCapturePhase {
    IDLE,
    LISTENING,
    PROCESSING,
    REVIEWING
}

/**
 * Screen 3 — Thulir Buddy Voice Assistant (Reference Image 2, Right Screen).
 * - Never activates microphone or requests permission until user explicitly interacts.
 * - Concentric animated lime ripple rings + audio-reactive waveform + live "You said" card.
 * - Stop & review transitions into editable TranscriptReview before confirming send.
 * - Automatically stops recording on mode switch, back, cancel, or app backgrounding.
 */
@Composable
fun VoiceAssistant(
    language: String,
    initialTranscript: String,
    onTranscriptChanged: (String) -> Unit,
    onConfirmSendQuestion: (String) -> Unit,
    onBackToText: () -> Unit,
    onStopTts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var phase by remember { mutableStateOf(VoiceCapturePhase.IDLE) }
    var liveTranscript by remember { mutableStateOf(initialTranscript) }
    var rmsLevel by remember { mutableFloatStateOf(0f) }
    var voiceError by remember { mutableStateOf<String?>(null) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    fun stopRecognition(goToReview: Boolean) {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
        } catch (_: Exception) {
            // Safe ignore if recognizer already stopped
        }
        rmsLevel = 0f
        phase = if (goToReview) VoiceCapturePhase.REVIEWING else VoiceCapturePhase.IDLE
    }

    fun launchSpeechRecognizer() {
        voiceError = null
        onStopTts()
        val recognizer = speechRecognizer
        if (recognizer == null) {
            voiceError = Bilingual.pick(
                language,
                "Speech recognition isn't available on this device. You can edit or type your question in Text mode.",
                "இந்த சாதனத்தில் குரல் அறிதல் கிடைக்கவில்லை. உரை பயன்முறையில் கேள்வியை உள்ளிடுங்கள்."
            )
            phase = VoiceCapturePhase.REVIEWING
            return
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                phase = VoiceCapturePhase.LISTENING
                voiceError = null
            }

            override fun onBeginningOfSpeech() {
                phase = VoiceCapturePhase.LISTENING
            }

            override fun onRmsChanged(rmsdB: Float) {
                rmsLevel = ((rmsdB + 2f) / 11f).coerceIn(0f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                rmsLevel = 0f
                if (phase == VoiceCapturePhase.LISTENING) {
                    phase = VoiceCapturePhase.PROCESSING
                }
            }

            override fun onError(error: Int) {
                rmsLevel = 0f
                if (liveTranscript.isNotBlank()) {
                    // Keep captured partial speech ready for user review instead of losing it
                    phase = VoiceCapturePhase.REVIEWING
                    return
                }
                phase = VoiceCapturePhase.IDLE
                voiceError = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> Bilingual.pick(
                        language,
                        "Didn't hear clearly. Tap the mic to speak again or switch to Text.",
                        "தெளிவாகக் கேட்கவில்லை. மீண்டும் பேச மைக்கைத் தட்டவும் அல்லது உரைக்கு மாறவும்."
                    )
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> Bilingual.pick(
                        language,
                        "Network issue during voice recognition. Try again or use Text mode.",
                        "இணைய இணைப்பு சிக்கல். மீண்டும் முயற்சிக்கவும் அல்லது உரை பயன்முறையைப் பயன்படுத்தவும்."
                    )
                    else -> Bilingual.pick(
                        language,
                        "Voice input paused. Tap the mic to try again or switch to Text.",
                        "குரல் உள்ளீடு நின்றது. மீண்டும் முயற்சிக்கவும் அல்லது உரைக்குத் திரும்பவும்."
                    )
                }
            }

            override fun onResults(results: Bundle?) {
                rmsLevel = 0f
                val recognized = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (recognized.isNotBlank()) {
                    liveTranscript = recognized
                    onTranscriptChanged(recognized)
                }
                // Always move to Review state — never auto-submit unconfirmed transcription
                phase = if (liveTranscript.isNotBlank()) VoiceCapturePhase.REVIEWING else VoiceCapturePhase.IDLE
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    liveTranscript = partial
                    onTranscriptChanged(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            val localeTag = if (language == "ta") "ta-IN" else "en-IN"
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            phase = VoiceCapturePhase.LISTENING
            recognizer.startListening(intent)
        } catch (_: Exception) {
            phase = VoiceCapturePhase.IDLE
            voiceError = Bilingual.pick(
                language,
                "Unable to start microphone right now. Please use Text mode.",
                "மைக்ரோஃபோனைத் தொடங்க முடியவில்லை. உரை பயன்முறையைப் பயன்படுத்தவும்."
            )
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSpeechRecognizer()
        } else {
            phase = VoiceCapturePhase.IDLE
            voiceError = Bilingual.pick(
                language,
                "Microphone permission is needed for Voice mode. You can still type your question anytime.",
                "குரல் பயன்முறைக்கு மைக்ரோஃபோன் அனுமதி தேவை. எப்போது வேண்டுமானாலும் உரையாகத் தட்டச்சு செய்யலாம்."
            )
        }
    }

    fun requestAndStartVoice() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchSpeechRecognizer()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Automatically stop recording when app goes to background or Voice screen is disposed
    DisposableEffect(lifecycleOwner, speechRecognizer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (phase == VoiceCapturePhase.LISTENING || phase == VoiceCapturePhase.PROCESSING) {
                    stopRecognition(goToReview = liveTranscript.isNotBlank())
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (_: Exception) {
            }
        }
    }

    // Stop active listening if user changes language mid-recording so locale refreshes cleanly
    LaunchedEffect(language) {
        if (phase == VoiceCapturePhase.LISTENING) {
            stopRecognition(goToReview = false)
        }
    }

    val statusText = when (phase) {
        VoiceCapturePhase.IDLE -> Bilingual.pick(language, "Tap to speak", "பேச தட்டவும்")
        VoiceCapturePhase.LISTENING -> if (language == "ta") "கேட்கிறேன்..." else "Listening in English..."
        VoiceCapturePhase.PROCESSING -> Bilingual.pick(language, "Processing your question...", "உங்கள் கேள்வியை ஆராய்கிறது...")
        VoiceCapturePhase.REVIEWING -> Bilingual.pick(language, "Ready to review", "சரிபார்க்க தயார்")
    }
    val secondaryStatusText = when {
        phase == VoiceCapturePhase.LISTENING && language == "ta" -> "Listening in Tamil..."
        phase == VoiceCapturePhase.IDLE -> Bilingual.pick(
            language,
            "Tap the lime microphone to ask in Tamil or English",
            "தமிழ் அல்லது ஆங்கிலத்தில் கேட்க மைக்கைத் தட்டவும்"
        )
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
            .testTag("buddy_voice_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(8.dp))

            // Large Central Lime Microphone with Translucent Concentric Expanding Ripples
            VoicePulseMicHero(
                isListening = phase == VoiceCapturePhase.LISTENING,
                rmsLevel = rmsLevel,
                onClick = {
                    if (phase == VoiceCapturePhase.LISTENING) {
                        stopRecognition(goToReview = true)
                    } else {
                        requestAndStartVoice()
                    }
                }
            )

            Spacer(Modifier.height(14.dp))

            // Audio-Reactive Symmetrical Waveform
            AudioWaveform(
                isListening = phase == VoiceCapturePhase.LISTENING,
                rmsLevel = rmsLevel,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(54.dp)
            )

            Spacer(Modifier.height(14.dp))

            // Listening / Status Heading
            Text(
                text = statusText,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (colors.isDark) colors.lime else DeepGreen,
                textAlign = TextAlign.Center
            )
            if (secondaryStatusText != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = secondaryStatusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }

            if (voiceError != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorSoft,
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = voiceError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Live Transcription Card OR Editable TranscriptReview Card
            AnimatedContent(
                targetState = phase == VoiceCapturePhase.REVIEWING,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                },
                label = "voice_transcript_mode"
            ) { reviewing ->
                if (reviewing) {
                    TranscriptReview(
                        transcript = liveTranscript,
                        language = language,
                        onTranscriptChange = {
                            liveTranscript = it
                            onTranscriptChanged(it)
                        }
                    )
                } else {
                    LiveTranscriptionCard(
                        transcript = liveTranscript,
                        language = language,
                        onTapToEdit = {
                            stopRecognition(goToReview = true)
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Bottom Action Buttons
        if (phase == VoiceCapturePhase.REVIEWING) {
            val canConfirm = liveTranscript.trim().isNotEmpty()
            Surface(
                shape = CircleShape,
                color = if (canConfirm) ForestGreen else ForestGreen.copy(alpha = 0.4f),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canConfirm) {
                        val confirmed = liveTranscript.trim()
                        if (confirmed.isNotEmpty()) {
                            onConfirmSendQuestion(confirmed)
                        }
                    }
                    .testTag("buddy_voice_confirm_send")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = CanvasWhite, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = Bilingual.pick(language, "Send question", "கேள்வியை அனுப்பு"),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        color = CanvasWhite
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.card,
                    border = BorderStroke(1.25.dp, ForestGreen),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable {
                            liveTranscript = ""
                            onTranscriptChanged("")
                            requestAndStartVoice()
                        }
                        .testTag("buddy_voice_speak_again")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = Bilingual.pick(language, "Speak again", "மீண்டும் பேசுங்கள்"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreen
                        )
                    }
                }

                TextButton(
                    onClick = {
                        stopRecognition(goToReview = false)
                        liveTranscript = ""
                        onTranscriptChanged("")
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("buddy_voice_cancel")
                ) {
                    Text(
                        text = Bilingual.pick(language, "Cancel", "ரத்து"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            // Primary Forest-Green CTA: "Stop & review" (when listening/has text) or "Start speaking" (when idle)
            val isActivelyListening = phase == VoiceCapturePhase.LISTENING || phase == VoiceCapturePhase.PROCESSING
            Surface(
                shape = CircleShape,
                color = ForestGreen,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (isActivelyListening || liveTranscript.isNotBlank()) {
                            stopRecognition(goToReview = true)
                        } else {
                            requestAndStartVoice()
                        }
                    }
                    .testTag("buddy_voice_stop_review")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isActivelyListening || liveTranscript.isNotBlank()) Icons.Rounded.Stop else Icons.Outlined.Mic,
                        contentDescription = null,
                        tint = CanvasWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = if (isActivelyListening || liveTranscript.isNotBlank()) {
                            Bilingual.pick(language, "Stop & review", "நிறுத்தி சரிபார்")
                        } else {
                            Bilingual.pick(language, "Tap to speak", "பேச தட்டவும்")
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        color = CanvasWhite
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Secondary Outlined CTA: "Back to text"
            Surface(
                shape = CircleShape,
                color = colors.card,
                border = BorderStroke(1.25.dp, if (colors.isDark) colors.forest else DeepGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(CircleShape)
                    .clickable {
                        stopRecognition(goToReview = false)
                        onBackToText()
                    }
                    .testTag("buddy_voice_back_to_text")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = null,
                        tint = if (colors.isDark) colors.textPrimary else DeepGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = Bilingual.pick(language, "Back to text", "உரைக்குத் திரும்பு"),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                        color = if (colors.isDark) colors.textPrimary else DeepGreen
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}

/**
 * Large central Fresh Lime circular microphone surrounded by 3 soft translucent concentric ripple rings.
 */
@Composable
private fun VoicePulseMicHero(
    isListening: Boolean,
    rmsLevel: Float,
    onClick: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val infinite = rememberInfiniteTransition(label = "voice_mic_ripples")

    val breathe by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 900 else 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_breathe"
    )
    val outerWave by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 1200 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_outer_wave"
    )
    val reactiveBoost by animateFloatAsState(
        targetValue = if (isListening) (rmsLevel * 0.14f) else 0f,
        animationSpec = tween(110),
        label = "mic_rms_boost"
    )

    val ring3Scale = if (reducedMotion) 1f else outerWave + reactiveBoost
    val ring2Scale = if (reducedMotion) 1f else breathe + reactiveBoost * 0.7f
    val coreScale = if (reducedMotion) 1f else 1f + reactiveBoost * 0.45f

    Box(
        modifier = Modifier.size(230.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outermost soft lime glow ring
        Box(
            modifier = Modifier
                .size(214.dp)
                .scale(ring3Scale)
                .clip(CircleShape)
                .background(FreshLime.copy(alpha = if (isListening) 0.24f else 0.14f))
        )
        // Middle translucent lime ring
        Box(
            modifier = Modifier
                .size(166.dp)
                .scale(ring2Scale)
                .clip(CircleShape)
                .background(FreshLime.copy(alpha = if (isListening) 0.42f else 0.26f))
        )
        // Core bright Fresh Lime clickable microphone button
        Box(
            modifier = Modifier
                .size(116.dp)
                .scale(coreScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFCFF556), FreshLime)
                    )
                )
                .clickable(onClick = onClick)
                .testTag("buddy_voice_mic_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Microphone",
                tint = DeepGreen,
                modifier = Modifier.size(50.dp)
            )
        }
    }
}

/**
 * Symmetrical audio-reactive vertical rounded waveform visualizer matching Reference Image 2.
 */
@Composable
fun AudioWaveform(
    isListening: Boolean,
    rmsLevel: Float,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val infinite = rememberInfiniteTransition(label = "buddy_waveform")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveform_phase"
    )
    val energy by animateFloatAsState(
        targetValue = if (isListening) (0.45f + rmsLevel * 0.55f) else 0.22f,
        animationSpec = tween(140),
        label = "waveform_energy"
    )

    val barCount = 27
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val step = w / barCount
        val strokeW = (step * 0.44f).coerceIn(3.dp.toPx(), 5.5.dp.toPx())
        val centerIdx = (barCount - 1) / 2f

        for (i in 0 until barCount) {
            val distFromCenter = abs(i - centerIdx) / centerIdx
            val envelope = (1f - distFromCenter * distFromCenter).coerceAtLeast(0.14f)
            val wave = if (reducedMotion || !isListening) {
                0.55f + 0.45f * sin(i * 0.85f).let { abs(it) }
            } else {
                0.35f + 0.65f * abs(sin(phase + i * 0.55f))
            }
            val barH = (h * envelope * wave * energy).coerceIn(5.dp.toPx(), h * 0.94f)
            val x = i * step + step / 2f
            val color = if (distFromCenter < 0.36f) ForestGreen else Color(0xFF7CC62E)
            drawLine(
                color = color,
                start = Offset(x, midY - barH / 2f),
                end = Offset(x, midY + barH / 2f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun LiveTranscriptionCard(
    transcript: String,
    language: String,
    onTapToEdit: () -> Unit
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        onClick = onTapToEdit,
        cornerRadius = 22.dp,
        elevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("buddy_voice_transcript_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = Bilingual.pick(language, "You said", "நீங்கள் சொன்னது"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ForestGreen
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = transcript.ifBlank {
                    Bilingual.pick(
                        language,
                        "Your spoken question will appear here in real time...",
                        "நீங்கள் பேசும் கேள்வி இங்கே உடனுக்குடன் தோன்றும்..."
                    )
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.5.sp,
                    fontWeight = if (transcript.isBlank()) FontWeight.Normal else FontWeight.Bold,
                    lineHeight = 25.sp
                ),
                color = if (transcript.isBlank()) colors.textSecondary.copy(alpha = 0.72f) else colors.textPrimary
            )
        }
    }
}

/**
 * Editable recognized speech confirmation card shown after Stop & review.
 * Allows farmer to fix any word before confirming Send.
 */
@Composable
fun TranscriptReview(
    transcript: String,
    language: String,
    onTranscriptChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        cornerRadius = 22.dp,
        elevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("buddy_transcript_review_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = Bilingual.pick(language, "Review & edit your question", "உங்கள் கேள்வியைச் சரிபார்த்து திருத்தவும்"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ForestGreen
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = transcript,
                onValueChange = onTranscriptChange,
                placeholder = {
                    Text(
                        Bilingual.pick(
                            language,
                            "Edit or type your question...",
                            "உங்கள் கேள்வியைத் திருத்தவும்..."
                        )
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                ),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = colors.cardBorder,
                    cursorColor = ForestGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("buddy_transcript_review_input")
            )
        }
    }
}
