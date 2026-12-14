package com.example.ai

import android.util.Log
import com.example.data.CropTask
import com.example.data.ExpenseEntry
import com.example.data.LiveWeatherReport
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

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

enum class SystemIntent(
    val titleEn: String,
    val titleTa: String,
    val actionLabelEn: String,
    val actionLabelTa: String
) {
    MANDI_PRICES("Mandi Prices", "மண்டி விலை", "Open Weather & Mandi", "மண்டி விலையைப் பார்"),
    WEATHER_ALERT("Weather Forecast", "வானிலை எச்சரிக்கை", "Open Weather & Mandi", "வானிலையைப் பார்"),
    GOVT_SCHEMES("Government Schemes", "அரசு திட்டங்கள்", "Open Schemes Hub", "திட்டங்களைப் பார்"),
    INPUT_PRICES("Local Shop Prices", "உள்ளூர் கடை விலை", "Compare Shop Prices", "விலைகளை ஒப்பிடு"),
    MARKETPLACE("Direct Marketplace", "நேரடி சந்தை", "Open Marketplace", "சந்தையைத் திற"),
    CROP_CALENDAR("Crop Calendar", "பயிர் நாட்காட்டி", "Open Crop Calendar", "பயிர் நாட்காட்டி"),
    FARM_FINANCES("Season Finances", "பண்ணை கணக்கு", "Open Season Finances", "பண்ணை கணக்கு"),
    FARM_SERVICES("Equipment & Labour", "இயந்திரம் & தொழிலாளர்", "Open Farm Services", "சேவைகளைப் பார்"),
    COMMUNITY_HELP("Farmer Community", "விவசாயிகள் சமூகம்", "Ask Community Mentors", "சமூகத்தில் கேள்"),
    GENERAL_AGRI("Agri Advisory", "வேளாண் ஆலோசனை", "Explore Schemes", "திட்டங்களைப் பார்");

    companion object {
        fun fromWireName(value: String?): SystemIntent =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: GENERAL_AGRI
    }
}

data class SystemInterpretation(
    val detectedLanguage: String,
    val englishInterpretation: String,
    val tamilInterpretation: String,
    val intent: SystemIntent,
    val systemSummary: String,
    val entities: List<String>
)

data class VoiceConversationTurn(
    val id: String,
    val query: String,
    val answer: String,
    val language: String,
    val interpretation: SystemInterpretation? = null,
    val timestampLabel: String = ""
)

data class BuddyConversationSession(
    val id: String,
    val title: String,
    val updatedAtLabel: String,
    val turns: List<VoiceConversationTurn>
)

sealed interface InterpretationState {
    data object Idle : InterpretationState
    data object Loading : InterpretationState
    data class Ready(val interpretation: SystemInterpretation) : InterpretationState
    data class Error(val message: String) : InterpretationState
}

sealed interface VoiceAiState {
    data object Idle : VoiceAiState
    data object Listening : VoiceAiState
    data object Loading : VoiceAiState
    data class Streaming(val query: String, val answer: String) : VoiceAiState
    data class Success(val query: String, val answer: String) : VoiceAiState
    data class Error(val query: String, val message: String) : VoiceAiState
}

class ThulirVoiceAiService {

    private val assistantSystemPrompt = content {
        text(
            """
            You are Thulir (துளிர்), a warm, practical bilingual Tamil and English agricultural assistant inside the Thulir Android app for small and marginal farmers in Tamil Nadu.
            Rules:
            - Respond in the same language the farmer used (natural spoken Tamil if the query contains Tamil script, Tanglish, or preferred language is 'ta'; clear simple English otherwise).
            - Keep answers concise (3-5 short practical sentences) so they sound natural when read aloud by Text-to-Speech.
            - Use ONLY verified local reference data from the Thulir system and never invent prices, closing countdowns, or unverified shop stock:
              • Nagapattinam Uzhavar Sandhai Tomato (Deshi): ₹28.00/kg (₹2,800/quintal) on 14 Dec 2026, down ₹2.50/kg (-8.2%) from ₹30.50 on 13 Dec (Source R7). This is a public market reference, not a seller lot.
              • Paddy price note: Do NOT quote ₹2,350/quintal for Samba paddy. The verified reference is Thanjavur Regulated Market Paddy (Common) at ₹3,350/quintal (₹33.50/kg, range ₹3,200–3,500) on 10 Dec 2026 (Historical, Source A7). It is a different market, date, and classification than Samba paddy.
              • Weather: Always quote the live weather forecast or dated IMD station 43347 bulletin supplied in the live context below. Never invent a 4 pm rain time or current thermometer reading when only a forecast range (23–31°C) is available.
              • Schemes (Nagapattinam Horticulture R3 & PIB Central R5): Never quote fake closing countdowns or claim personal approval — tell the farmer to check the current notice locally. Micro-irrigation offers 100% for small/marginal farmers and 75% for others (5 ha ceiling, lateral replacement after 7 years; verify current unit costs). Rainfed Area Development uses 100 ha selected clusters (cluster threshold, not individual farmer holding). Crop insurance: verify current notified village, crop, season, and insurer. SMSP is a discovery topic, not proof of a local paddy seed subsidy.
              • TNAU Rice Seasons (Nagapattinam & Mayiladuthurai, T4/R6): Kuruvai (July, <120 days, 16 varieties including ADT36, ADT43, CO51, ASD16), Samba (August, >145 days — never say 135 days: ADT51, ADT52, CR1009 Sub1), Late Samba / Thaladi (September, 17 varieties including ADT38, CO43, Improved White Ponni, TKM13), Navarai (Dec–Jan, <120 days, 16 varieties).
              • Local offices: ICAR Krishi Vigyan Kendra, Sikkal (Nagapattinam 611108, phone 04365-299806, email kvksikkal@tnfu.ac.in — confirm dates before visiting) and Joint Director of Agriculture, Nagapattinam 611003.
            - Do NOT use markdown symbols (*, #, **, bullet dashes) so spoken Tamil and English TTS audio reads smoothly.
            """.trimIndent()
        )
    }

    private val interpreterSystemPrompt = content {
        text(
            """
            You are the Thulir App System Interpreter. Given a farmer's spoken or typed query in Tamil, English, or Tanglish (Tamil written in Latin letters), translate and interpret what the farmer is asking for the Thulir agricultural system.
            Return ONLY JSON matching the schema:
            - detectedLanguage: "Tamil", "English", or "Tanglish (Tamil + English)"
            - englishInterpretation: concise, accurate English meaning of the farmer's query
            - tamilInterpretation: concise, natural Tamil translation of the farmer's query
            - systemIntent: one of MANDI_PRICES, WEATHER_ALERT, GOVT_SCHEMES, INPUT_PRICES, MARKETPLACE, CROP_CALENDAR, FARM_FINANCES, FARM_SERVICES, COMMUNITY_HELP, GENERAL_AGRI
            - systemSummary: 1 short sentence explaining what Thulir system module and live farm data will be used to answer the farmer
            - entities: 1 to 4 short tags extracted from the query (crop, district, topic, or metric)
            """.trimIndent()
        )
    }

    private val interpretationSchema = Schema.obj(
        properties = mapOf(
            "detectedLanguage" to Schema.string(description = "Detected input language"),
            "englishInterpretation" to Schema.string(description = "Clear English interpretation of the query"),
            "tamilInterpretation" to Schema.string(description = "Clear Tamil interpretation of the query"),
            "systemIntent" to Schema.enumeration(
                values = SystemIntent.entries.map { it.name },
                description = "Mapped Thulir app module intent"
            ),
            "systemSummary" to Schema.string(description = "One-sentence explanation of how Thulir interprets this query"),
            "entities" to Schema.array(
                items = Schema.string(),
                description = "Short extracted agricultural keywords"
            )
        )
    )

    private fun createAssistantModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = assistantSystemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createInterpreterModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = interpreterSystemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = interpretationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryAssistantModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (rejects MINIMAL with HTTP 400)
        createAssistantModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackAssistantModel by lazy {
        createAssistantModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val primaryInterpreterModel by lazy {
        // Ultra-fast interactive structured interpretation on flash-lite, with hydrogen fallback
        createInterpreterModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val fallbackInterpreterModel by lazy {
        createInterpreterModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun interpretForSystem(
        query: String,
        profile: UserProfile,
        language: String
    ): Result<SystemInterpretation> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter or speak a question to interpret."))
        }

        val prompt = buildString {
            append("Farmer profile: Village=${profile.village}, District=${profile.district}, ")
            append("Crops=${profile.crops.joinToString(", ")}, Land=${profile.landSizeAcres} acres, ")
            append("Selected voice/UI language=${if (language == "ta") "Tamil" else "English"}.\n")
            append("Query to interpret: $trimmed")
        }

        return try {
            val jsonString = runWithFallback(
                primary = primaryInterpreterModel,
                fallback = fallbackInterpreterModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Empty system interpretation response."))
            }

            val json = JSONObject(jsonString)
            val entitiesArray = json.optJSONArray("entities")
            val entities = buildList {
                if (entitiesArray != null) {
                    for (i in 0 until entitiesArray.length()) {
                        val value = entitiesArray.optString(i).trim()
                        if (value.isNotEmpty()) add(value)
                    }
                }
            }.take(4)

            Result.success(
                SystemInterpretation(
                    detectedLanguage = json.optString("detectedLanguage", if (language == "ta") "Tamil" else "English"),
                    englishInterpretation = json.optString("englishInterpretation", trimmed),
                    tamilInterpretation = json.optString("tamilInterpretation", trimmed),
                    intent = SystemIntent.fromWireName(json.optString("systemIntent")),
                    systemSummary = json.optString(
                        "systemSummary",
                        "Matched against Thulir local farm data for ${profile.district}."
                    ),
                    entities = entities
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "System interpretation timed out", e)
            Result.failure(IllegalStateException("System interpretation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "System interpretation failed", e)
            Result.failure(e)
        }
    }

    fun askStream(
        query: String,
        profile: UserProfile,
        language: String,
        expenses: List<ExpenseEntry> = emptyList(),
        cropTasks: List<CropTask> = emptyList(),
        historyTurns: List<VoiceConversationTurn> = emptyList(),
        liveWeather: LiveWeatherReport? = null
    ): Flow<VoiceAiState> = flow {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            emit(VoiceAiState.Error("", "Please speak or type a question."))
            return@flow
        }

        val totalIncome = expenses.filter { it.entryType == "INCOME" }.sumOf { it.amount }.toLong()
        val totalExpense = expenses.filter { it.entryType == "EXPENSE" }.sumOf { it.amount }.toLong()
        val nextTask = cropTasks.sortedBy { it.orderIndex }.firstOrNull { !it.completed }

        val enrichedPrompt = buildString {
            append("Farmer live system context: ")
            append("Name=${profile.fullName.ifBlank { "Farmer" }}, District=${profile.district}, Village=${profile.village}, ")
            append("Crops=${profile.crops.joinToString(", ")}, Land=${profile.landSizeAcres} acres, ")
            append("Recorded income=₹$totalIncome, Recorded expenses=₹$totalExpense, Profit=₹${totalIncome - totalExpense} (unsold stock and offers excluded), ")
            if (liveWeather != null) {
                val weatherMode = if (liveWeather.isLive) "LIVE Open-Meteo" else "DATED IMD FALLBACK (${liveWeather.stationId}, issued ${liveWeather.issueDate})"
                append("Weather [$weatherMode] for ${liveWeather.district}: ${liveWeather.primaryTempDisplay()}, ${liveWeather.conditionEn}, advisory: ${liveWeather.advisoryEn}, ")
            }
            if (nextTask != null) {
                append("Next crop stage=${nextTask.stageTitle} (${nextTask.subtitle}, ${nextTask.dateLabel}), ")
            }
            append("Preferred response language=${if (language == "ta") "Tamil" else "English"}.\n")
            append("Farmer question: $trimmed")
        }

        val chatHistory: List<Content> = historyTurns.takeLast(4).flatMap { turn ->
            listOf(
                content("user") { text(turn.query) },
                content("model") { text(turn.answer) }
            )
        }

        emit(VoiceAiState.Loading)

        suspend fun streamFrom(model: GenerativeModel): String {
            val accumulated = StringBuilder()
            val stream = if (chatHistory.isEmpty()) {
                model.generateContentStream(enrichedPrompt)
            } else {
                model.startChat(history = chatHistory).sendMessageStream(enrichedPrompt)
            }
            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(VoiceAiState.Streaming(trimmed, accumulated.toString()))
                }
            }
            return accumulated.toString()
        }

        try {
            val result = runWithFallback(
                primary = primaryAssistantModel,
                fallback = fallbackAssistantModel
            ) { model -> streamFrom(model) }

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
