package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class DistrictCoordinates(
    val district: String,
    val lat: Double,
    val lng: Double,
    val imdStationId: String? = null
)

data class WeatherForecastDay(
    val dateIso: String,
    val dayLabel: String,
    val minTempC: Int,
    val maxTempC: Int,
    val conditionKey: String, // SUNNY, PARTLY_CLOUDY, CLOUDY, DRIZZLE, RAIN, STORM
    val conditionEn: String,
    val conditionTa: String,
    val precipProbabilityPct: Int? = null,
    val precipMm: Double? = null
)

data class LiveWeatherReport(
    val district: String,
    val stationId: String,
    val issueDate: String,
    val validDate: String,
    val units: String = "°C, %, mm",
    val retrievedAtLabel: String,
    val isLive: Boolean,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentTempC: Int?, // Null when showing dated range-only IMD bulletin (never fabricate thermometer reading)
    val todayMinC: Int,
    val todayMaxC: Int,
    val humidityPercent: Int?,
    val windKmh: Int?,
    val precipProbabilityPct: Int?,
    val conditionKey: String,
    val conditionEn: String,
    val conditionTa: String,
    val advisoryEn: String,
    val advisoryTa: String,
    val days: List<WeatherForecastDay>,
    val sourceCode: String,
    val sourceUrl: String,
    val historicalObsSummaryEn: String,
    val historicalObsSummaryTa: String,
    val historicalSourceUrl: String
) {
    /**
     * Shows live thermometer reading when fetched live, or honest min–max range when using a dated bulletin.
     */
    fun primaryTempDisplay(): String =
        if (isLive && currentTempC != null) "${currentTempC}°C" else "${todayMinC}–${todayMaxC}°C"
}

object LiveWeatherService {

    const val IMD_NAGAPATTINAM_FORECAST_URL = "https://city.imd.gov.in/citywx/citywxnew_warnings.php?id=43347"
    const val IMD_NAGAPATTINAM_OBS_URL = "https://city.imd.gov.in/citywx/city_weather_test_try_warnings.php?id=43347"

    val districtCoordinates: Map<String, DistrictCoordinates> = mapOf(
        "nagapattinam" to DistrictCoordinates("Nagapattinam", 10.7672, 79.8449, "43347"),
        "vedaranyam" to DistrictCoordinates("Nagapattinam", 10.3712, 79.8505, "43347"),
        "mayiladuthurai" to DistrictCoordinates("Mayiladuthurai", 11.1018, 79.6526, "43347"),
        "tiruvarur" to DistrictCoordinates("Tiruvarur", 10.7726, 79.6368, "43347"),
        "thanjavur" to DistrictCoordinates("Thanjavur", 10.7870, 79.1378, "43347"),
        "kumbakonam" to DistrictCoordinates("Thanjavur", 10.9602, 79.3845, "43347"),
        "pattukottai" to DistrictCoordinates("Thanjavur", 10.4272, 79.3189, "43347"),
        "cuddalore" to DistrictCoordinates("Cuddalore", 11.7480, 79.7714, "43329"),
        "chidambaram" to DistrictCoordinates("Cuddalore", 11.3982, 79.6954, "43329"),
        "madurai" to DistrictCoordinates("Madurai", 9.9252, 78.1198, "43360"),
        "trichy" to DistrictCoordinates("Tiruchirappalli", 10.7905, 78.7047, "43344"),
        "tiruchirappalli" to DistrictCoordinates("Tiruchirappalli", 10.7905, 78.7047, "43344"),
        "chennai" to DistrictCoordinates("Chennai", 13.0827, 80.2707, "43279"),
        "coimbatore" to DistrictCoordinates("Coimbatore", 11.0168, 76.9558, "43321")
    )

    fun coordinatesForDistrict(district: String?): DistrictCoordinates {
        val key = district?.trim()?.lowercase().orEmpty()
        return districtCoordinates[key]
            ?: districtCoordinates.entries.firstOrNull { key.contains(it.key) }?.value
            ?: districtCoordinates.getValue("nagapattinam")
    }

    /**
     * Exact dated IMD Station 43347 (Nagapattinam) bulletin issued 13 Dec 2026.
     * Used strictly as an honest dated fallback when live weather fetch is unavailable/offline.
     * Shows the forecast range (23–31°C) rather than a fabricated current thermometer reading.
     */
    fun imdFallbackBulletin(district: String = "Nagapattinam", errorMessage: String? = null): LiveWeatherReport {
        val cleanDistrict = district.ifBlank { "Nagapattinam" }
        val imdDays = listOf(
            WeatherForecastDay("2026-12-13", "13 Dec", 23, 31, "PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்"),
            WeatherForecastDay("2026-12-14", "14 Dec", 23, 31, "DRIZZLE", "Cloudy, light rain", "மேகமூட்டம், லேசான மழை"),
            WeatherForecastDay("2026-12-15", "15 Dec", 23, 31, "DRIZZLE", "Cloudy, light rain", "மேகமூட்டம், லேசான மழை"),
            WeatherForecastDay("2026-12-16", "16 Dec", 23, 31, "PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்"),
            WeatherForecastDay("2026-12-17", "17 Dec", 23, 31, "PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்"),
            WeatherForecastDay("2026-12-18", "18 Dec", 23, 31, "PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்"),
            WeatherForecastDay("2026-12-19", "19 Dec", 23, 31, "PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்")
        )
        return LiveWeatherReport(
            district = cleanDistrict,
            stationId = "IMD 43347",
            issueDate = "13 Dec 2026",
            validDate = "14 Dec 2026",
            retrievedAtLabel = "Dated bulletin · Refresh for live",
            isLive = false,
            isLoading = false,
            errorMessage = errorMessage,
            currentTempC = null,
            todayMinC = 23,
            todayMaxC = 31,
            humidityPercent = null,
            windKmh = null,
            precipProbabilityPct = null,
            conditionKey = "DRIZZLE",
            conditionEn = "Cloudy, light rain (IMD bulletin)",
            conditionTa = "மேகமூட்டம், லேசான மழை (IMD அறிக்கை)",
            advisoryEn = "Refresh before using alerts · Forecast range 23–31°C",
            advisoryTa = "எச்சரிக்கைக்கு புதுப்பிக்கவும் · வெப்பம் 23–31°C",
            days = imdDays,
            sourceCode = "T2",
            sourceUrl = IMD_NAGAPATTINAM_FORECAST_URL,
            historicalObsSummaryEn = "12 Dec 2026 obs (IMD 43347): Max 30.5°C · Min 22.5°C · RH 88% (08:30 IST) / 78% (17:30 IST) · Rain: nil.",
            historicalObsSummaryTa = "12 டிச 2026 பதிவு (IMD 43347): அதிகபட்சம் 30.5°C · குறைந்தபட்சம் 22.5°C · ஈரப்பதம் 88% / 78% · மழை: இல்லை.",
            historicalSourceUrl = IMD_NAGAPATTINAM_OBS_URL
        )
    }

    /**
     * Fetches real-time current weather + 7-day daily forecast from Open-Meteo API
     * for the given district (or exact GPS coordinates when provided).
     */
    suspend fun fetchLiveWeather(
        district: String,
        overrideLat: Double? = null,
        overrideLng: Double? = null
    ): Result<LiveWeatherReport> = withContext(Dispatchers.IO) {
        val coords = coordinatesForDistrict(district)
        val lat = overrideLat ?: coords.lat
        val lng = overrideLng ?: coords.lng
        val displayDistrict = district.trim().ifBlank { coords.district }

        val endpoint = buildString {
            append("https://api.open-meteo.com/v1/forecast")
            append("?latitude=").append(String.format(Locale.US, "%.4f", lat))
            append("&longitude=").append(String.format(Locale.US, "%.4f", lng))
            append("&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m")
            append("&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,precipitation_sum")
            append("&timezone=Asia%2FKolkata")
            append("&forecast_days=7")
        }

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 9_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "ThulirAndroid/1.0")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Weather server returned HTTP $code"))
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val parsed = parseOpenMeteoResponse(
                jsonText = body,
                district = displayDistrict,
                stationId = coords.imdStationId?.let { "Live · near IMD $it" } ?: "Open-Meteo Live"
            )
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    internal fun parseOpenMeteoResponse(
        jsonText: String,
        district: String,
        stationId: String,
        nowDate: Date = Date()
    ): LiveWeatherReport {
        val root = JSONObject(jsonText)
        val current = root.getJSONObject("current")
        val daily = root.getJSONObject("daily")

        val currentTemp = current.getDouble("temperature_2m").roundToInt()
        val currentHumidity = if (current.has("relative_humidity_2m")) current.getDouble("relative_humidity_2m").roundToInt() else null
        val currentWind = if (current.has("wind_speed_10m")) current.getDouble("wind_speed_10m").roundToInt() else null
        val currentCode = current.optInt("weather_code", 2)

        val times = daily.getJSONArray("time")
        val codes = daily.getJSONArray("weather_code")
        val maxArr = daily.getJSONArray("temperature_2m_max")
        val minArr = daily.getJSONArray("temperature_2m_min")
        val probArr = daily.optJSONArray("precipitation_probability_max")
        val sumArr = daily.optJSONArray("precipitation_sum")

        val dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.US)
        val displayDateFmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
        val retrievedFmt = SimpleDateFormat("h:mm a", Locale.US)

        val forecastDays = buildList {
            for (i in 0 until times.length()) {
                val dateIso = times.getString(i)
                val wCode = codes.optInt(i, 2)
                val meta = decodeWmoWeatherCode(wCode)
                val label = if (i == 0) {
                    "Today"
                } else {
                    runCatching { LocalDate.parse(dateIso).format(dayFormatter) }.getOrDefault(dateIso.takeLast(5))
                }
                val prob = if (probArr != null && !probArr.isNull(i)) probArr.optInt(i) else null
                val rainMm = if (sumArr != null && !sumArr.isNull(i)) sumArr.optDouble(i) else null
                add(
                    WeatherForecastDay(
                        dateIso = dateIso,
                        dayLabel = label,
                        minTempC = minArr.getDouble(i).roundToInt(),
                        maxTempC = maxArr.getDouble(i).roundToInt(),
                        conditionKey = meta.conditionKey,
                        conditionEn = meta.labelEn,
                        conditionTa = meta.labelTa,
                        precipProbabilityPct = prob,
                        precipMm = rainMm
                    )
                )
            }
        }

        val today = forecastDays.firstOrNull()
        val currentMeta = decodeWmoWeatherCode(currentCode)
        val todayProb = today?.precipProbabilityPct
        val todayMin = today?.minTempC ?: (currentTemp - 3)
        val todayMax = today?.maxTempC ?: (currentTemp + 3)

        val (advisoryEn, advisoryTa) = buildFarmAdvisory(
            conditionKey = currentMeta.conditionKey,
            precipProb = todayProb,
            maxTempC = todayMax,
            minTempC = todayMin,
            humidity = currentHumidity
        )

        val todayDisplayDate = displayDateFmt.format(nowDate)
        val retrievedStr = "Live · ${retrievedFmt.format(nowDate)}"

        return LiveWeatherReport(
            district = district,
            stationId = stationId,
            issueDate = todayDisplayDate,
            validDate = today?.dateIso ?: todayDisplayDate,
            retrievedAtLabel = retrievedStr,
            isLive = true,
            isLoading = false,
            errorMessage = null,
            currentTempC = currentTemp,
            todayMinC = todayMin,
            todayMaxC = todayMax,
            humidityPercent = currentHumidity,
            windKmh = currentWind,
            precipProbabilityPct = todayProb,
            conditionKey = currentMeta.conditionKey,
            conditionEn = currentMeta.labelEn,
            conditionTa = currentMeta.labelTa,
            advisoryEn = advisoryEn,
            advisoryTa = advisoryTa,
            days = forecastDays,
            sourceCode = "LIVE",
            sourceUrl = IMD_NAGAPATTINAM_FORECAST_URL,
            historicalObsSummaryEn = "12 Dec 2026 IMD 43347 ref: Max 30.5°C · Min 22.5°C · RH 88% (08:30) / 78% (17:30) · Rain: nil.",
            historicalObsSummaryTa = "12 டிச 2026 IMD 43347 குறிப்பு: அதிகபட்சம் 30.5°C · குறைந்தபட்சம் 22.5°C · ஈரப்பதம் 88% / 78%.",
            historicalSourceUrl = IMD_NAGAPATTINAM_OBS_URL
        )
    }

    private data class WmoMeta(
        val conditionKey: String,
        val labelEn: String,
        val labelTa: String
    )

    private fun decodeWmoWeatherCode(code: Int): WmoMeta = when (code) {
        0 -> WmoMeta("SUNNY", "Clear sky", "தெளிவான வானம்")
        1, 2 -> WmoMeta("PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்")
        3 -> WmoMeta("CLOUDY", "Overcast clouds", "அடர்ந்த மேகமூட்டம்")
        45, 48 -> WmoMeta("CLOUDY", "Morning mist / fog", "காலை மூடுபனி")
        51, 53, 55, 56, 57 -> WmoMeta("DRIZZLE", "Light drizzle", "லேசான தூறல்")
        61, 63, 80 -> WmoMeta("DRIZZLE", "Cloudy, light rain", "மேகமூட்டம், லேசான மழை")
        65, 66, 67, 81, 82 -> WmoMeta("RAIN", "Moderate to heavy rain", "மிதமான முதல் கனமழை")
        95, 96, 99 -> WmoMeta("STORM", "Thunderstorm & rain", "இடியுடன் கூடிய மழை")
        else -> WmoMeta("PARTLY_CLOUDY", "Partly cloudy", "பகுதி மேகமூட்டம்")
    }

    private fun buildFarmAdvisory(
        conditionKey: String,
        precipProb: Int?,
        maxTempC: Int,
        minTempC: Int,
        humidity: Int?
    ): Pair<String, String> {
        val highRain = conditionKey in listOf("RAIN", "STORM") || (precipProb ?: 0) >= 60
        val lightRain = conditionKey == "DRIZZLE" || (precipProb ?: 0) in 35..59
        return when {
            highRain -> {
                val probNote = precipProb?.let { "$it% rain chance · " } ?: ""
                "${probNote}Keep harvested grain covered & pause spraying" to
                    "${precipProb?.let { "$it% மழை வாய்ப்பு · " } ?: ""}அறுவடை நெல்லை மூடி வைக்கவும், தெளிப்பைத் தவிர்க்கவும்"
            }
            lightRain -> {
                val probNote = precipProb?.let { "$it% rain chance · " } ?: ""
                "${probNote}Check drainage & plan spraying during dry hours" to
                    "${precipProb?.let { "$it% மழை வாய்ப்பு · " } ?: ""}வடிகாலை சரிபார்த்து வறண்ட நேரத்தில் தெளிக்கவும்"
            }
            maxTempC >= 35 -> {
                "Range ${minTempC}–${maxTempC}°C · Irrigate early morning or evening" to
                    "வெப்பம் ${minTempC}–${maxTempC}°C · காலை அல்லது மாலை பாசனம் செய்யவும்"
            }
            else -> {
                val humPart = humidity?.let { " · RH $it%" } ?: ""
                "Range ${minTempC}–${maxTempC}°C$humPart · Good window for field work" to
                    "வெப்பம் ${minTempC}–${maxTempC}°C$humPart · வயல் பணிகளுக்கு உகந்த வானிலை"
            }
        }
    }
}
