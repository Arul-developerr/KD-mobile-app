package com.example.ai

import android.util.Log
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ThulirVoiceAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface VoiceAiState {
    data object Idle : VoiceAiState
    data object Listening : VoiceAiState
    data object Loading : VoiceAiState
    data class Streaming(val query: String, val answer: String) : VoiceAiState
    data class Success(val query: String, val answer: String) : VoiceAiState
    data class Error(val query: String, val message: String) : VoiceAiState
}

class ThulirVoiceAiService {

    private val systemPrompt = content {
        text(
            """
            You are Thulir (துளிர்), a warm, practical bilingual Tamil and English agricultural assistant for small and marginal farmers in Tamil Nadu.
            Rules:
            - Respond in the same language the farmer used (Tamil if the question has Tamil script or language is 'ta', otherwise clear simple English).
            - Keep responses concise (3-5 short practical sentences) so they sound natural when read aloud by Text-to-Speech.
            - Use grounded local context when answering about today's Thanjavur mandi prices (Paddy Common ₹2,350/quintal up ₹50, Fresh Tomatoes ₹28/kg, Poovan Banana ₹32/kg), local shops (Cauvery Agro ADT 43 paddy seed ₹480/5kg, Neem oil ₹180/500ml), weather (28°C, rain likely after 4 pm — advise covering harvested grain), and active schemes (Paddy seed support closing in 3 days, Crop insurance closing in 9 days, Micro-irrigation support up to 100% subsidy).
            - Avoid markdown symbols (*, #, bullet hyphens) so spoken audio reads smoothly.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (rejects MINIMAL with HTTP 400)
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    fun askStream(query: String, profile: UserProfile, language: String): Flow<VoiceAiState> = flow {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            emit(VoiceAiState.Error("", "Please speak or type a question."))
            return@flow
        }

        val enrichedPrompt = buildString {
            append("Farmer context: Name=${profile.fullName}, District=${profile.district}, Village=${profile.village}, ")
            append("Crops=${profile.crops.joinToString(", ")}, Land=${profile.landSizeAcres} acres, ")
            append("Preferred language=${if (language == "ta") "Tamil" else "English"}.\n")
            append("Farmer question: $trimmed")
        }

        emit(VoiceAiState.Loading)

        suspend fun streamFrom(model: GenerativeModel): String {
            val accumulated = StringBuilder()
            model.generateContentStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(VoiceAiState.Streaming(trimmed, accumulated.toString()))
                }
            }
            return accumulated.toString()
        }

        try {
            val result = try {
                withTimeout(PRIMARY_TIMEOUT_MS) { streamFrom(primaryModel) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallbackModel) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) throw e
                Log.w(TAG, "Primary model hit transient error; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallbackModel) }
            }

            if (result.isNotBlank()) {
                emit(VoiceAiState.Success(trimmed, result))
            } else {
                emit(VoiceAiState.Error(trimmed, "No answer received. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini voice assistant timed out", e)
            emit(VoiceAiState.Error(trimmed, "Connection timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic error", e)
            emit(VoiceAiState.Error(trimmed, e.localizedMessage ?: "Unable to reach Thulir assistant right now."))
        }
    }
}
