package com.example

import com.example.data.LiveWeatherService
import com.example.data.MandiFieldData
import com.example.data.SeedCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FieldDataAndWeatherVerificationTest {

    @Test
    fun `mandi field data matches 381 verified records across 11 markets with all 20 sources`() {
        assertEquals(11, MandiFieldData.markets.size)
        assertEquals(381, MandiFieldData.allRecords.size)
        assertEquals(133, MandiFieldData.latestSnapshotCount)
        assertEquals(248, MandiFieldData.historicalCount)
        assertEquals(20, MandiFieldData.sources.size)

        // Verify all 20 official source URLs are non-blank https links
        MandiFieldData.sources.values.forEach { src ->
            assertTrue("Source ${src.code} URL must be https", src.url.startsWith("https://"))
            assertEquals(src.url, MandiFieldData.sourceUrl(src.code))
        }

        // Verify Home Tomato (Deshi) reference (R0/R7): ₹28.00/kg, -₹2.50 (-8.2%) from ₹30.50 on 13 Dec
        val tomato = MandiFieldData.homeTomatoReference
        assertEquals("R0", tomato.sourceCode)
        assertEquals("R7", tomato.changeSourceCode)
        assertEquals(2800, tomato.modalPerQuintal)
        assertEquals(28.0, tomato.modalPerKg, 0.001)
        assertEquals(3050, tomato.priorModalPerQuintal)
        val changeLabel = tomato.verifiedDailyChangeLabel()
        assertNotNull(changeLabel)
        assertTrue(changeLabel!!.contains("2.50"))
        assertTrue(changeLabel.contains("-8.2%"))

        // Verify Thanjavur RM Paddy (Common) reference (A7): ₹3,350/q (₹33.50/kg), range 3200–3500, no fake daily change
        val paddy = MandiFieldData.thanjavurCommonPaddyReference
        assertEquals("A7", paddy.sourceCode)
        assertEquals("Paddy (Common)", paddy.commodity)
        assertEquals(3200, paddy.minPerQuintal)
        assertEquals(3500, paddy.maxPerQuintal)
        assertEquals(3350, paddy.modalPerQuintal)
        assertEquals(33.50, paddy.modalPerKg, 0.001)
        assertNull("Daily change must be null when prior comparable quote is missing", paddy.verifiedDailyChangeLabel())
        assertFalse(paddy.isCurrentSnapshot)
    }

    @Test
    fun `mandi spelling mistakes are corrected across all records`() {
        val allNames = MandiFieldData.allRecords.flatMap { listOf(it.commodity, it.variety) }
        val forbiddenTypos = listOf("Greem", "Gouard", "Cucumbar", "Raddish", "Ridgeguard", "Snakeguard", "Pomogranate", "Betal Leaves", "Nanital", "Knool Khol")
        forbiddenTypos.forEach { typo ->
            assertFalse(
                "Typo '$typo' should be corrected in MandiFieldData",
                allNames.any { it.contains(typo, ignoreCase = true) }
            )
        }
    }

    @Test
    fun `IMD fallback bulletin is honest dated range and never fabricates thermometer reading`() {
        val fallback = LiveWeatherService.imdFallbackBulletin("Nagapattinam")
        assertFalse(fallback.isLive)
        assertNull("Dated bulletin must not fabricate currentTempC", fallback.currentTempC)
        assertEquals("23–31°C", fallback.primaryTempDisplay())
        assertEquals("IMD 43347", fallback.stationId)
        assertEquals("13 Dec 2026", fallback.issueDate)
        assertEquals(7, fallback.days.size)
        assertEquals("Cloudy, light rain", fallback.days[1].conditionEn) // 14 Dec
        assertEquals("Cloudy, light rain", fallback.days[2].conditionEn) // 15 Dec
        assertEquals("Partly cloudy", fallback.days[0].conditionEn) // 13 Dec
        assertTrue(fallback.historicalObsSummaryEn.contains("30.5°C"))
        assertTrue(fallback.historicalObsSummaryEn.contains("22.5°C"))
        assertTrue(fallback.sourceUrl.contains("id=43347"))
        assertTrue(fallback.historicalSourceUrl.contains("id=43347"))
    }

    @Test
    fun `open meteo live weather json parses into real-time forecast report`() {
        val sampleJson = """
            {
              "current": {
                "temperature_2m": 29.4,
                "relative_humidity_2m": 76,
                "precipitation": 0.0,
                "weather_code": 61,
                "wind_speed_10m": 14.2
              },
              "daily": {
                "time": ["2026-12-14","2026-12-15","2026-12-16","2026-12-17","2026-12-18","2026-12-19","2026-12-20"],
                "weather_code": [61, 63, 2, 1, 0, 2, 3],
                "temperature_2m_max": [30.8, 30.2, 31.1, 31.4, 31.0, 30.6, 29.9],
                "temperature_2m_min": [23.2, 23.0, 22.8, 22.7, 23.1, 23.4, 23.5],
                "precipitation_probability_max": [65, 55, 20, 10, 5, 15, 30],
                "precipitation_sum": [4.2, 2.1, 0.0, 0.0, 0.0, 0.0, 0.5]
              }
            }
        """.trimIndent()

        val live = LiveWeatherService.parseOpenMeteoResponse(
            jsonText = sampleJson,
            district = "Nagapattinam",
            stationId = "Live · near IMD 43347"
        )

        assertTrue(live.isLive)
        assertEquals(29, live.currentTempC)
        assertEquals("29°C", live.primaryTempDisplay())
        assertEquals(76, live.humidityPercent)
        assertEquals(14, live.windKmh)
        assertEquals(65, live.precipProbabilityPct)
        assertEquals(7, live.days.size)
        assertEquals("Today", live.days[0].dayLabel)
        assertEquals(23, live.days[0].minTempC)
        assertEquals(31, live.days[0].maxTempC)
        assertEquals("LIVE", live.sourceCode)
    }

    @Test
    fun `schemes catalog has no fake closing timers and excludes North East from TN PIB matches`() {
        assertTrue(SeedCatalog.schemes.isNotEmpty())
        SeedCatalog.schemes.forEach { scheme ->
            assertEquals("Scheme ${scheme.id} must not hardcode fake daysLeft", 0, scheme.daysLeft)
            assertTrue(scheme.noticeStatusEn.contains("Check current notice", ignoreCase = true))
        }
        assertEquals(27, SeedCatalog.pibCentralProgrammes.size)
        assertEquals(26, SeedCatalog.tnApplicablePibProgrammes.size)
        assertFalse(
            SeedCatalog.tnApplicablePibProgrammes.any { it.key.contains("North East", ignoreCase = true) }
        )
    }

    @Test
    fun `tnau rice calendar varieties and day 1 sowing calculation match verified catalog`() {
        assertEquals(4, SeedCatalog.tnauRiceSeasons.size)
        val byId = SeedCatalog.tnauRiceSeasons.associateBy { it.id }
        assertEquals(16, byId.getValue("kuruvai").varieties.size)
        assertEquals(3, byId.getValue("samba").varieties.size)
        assertEquals(17, byId.getValue("late_samba_thaladi").varieties.size)
        assertEquals(16, byId.getValue("navarai").varieties.size)
        assertTrue(byId.getValue("samba").durationNoteEn.contains("145"))

        // Sowing date counts as Day 1
        assertEquals(1, SeedCatalog.calculateCropDay("2026-12-14", LocalDate.of(2026, 12, 14)))
        assertEquals(10, SeedCatalog.calculateCropDay("2026-12-05", LocalDate.of(2026, 12, 14)))
        assertNull(SeedCatalog.calculateCropDay("", LocalDate.of(2026, 12, 14)))
    }

    @Test
    fun `kvk directory is verified and fabricated seed user content lists are empty`() {
        assertEquals("04365-299806", SeedCatalog.kvkSikkalContact.phone)
        assertEquals("kvksikkal@tnfu.ac.in", SeedCatalog.kvkSikkalContact.email)
        assertEquals(5, SeedCatalog.kvkPastTrainings.size)
        assertNotNull(SeedCatalog.nagapattinamAgriOffice.sourceUrl)

        // All fabricated user/market/community/ledger rows must be empty
        assertTrue(SeedCatalog.seedListings.isEmpty())
        assertTrue(SeedCatalog.seedQuestions.isEmpty())
        assertTrue(SeedCatalog.seedAnswers.isEmpty())
        assertTrue(SeedCatalog.seedReviews.isEmpty())
        assertTrue(SeedCatalog.mentors.isEmpty())
        assertTrue(SeedCatalog.shops.isEmpty())
        assertTrue(SeedCatalog.farmServices.isEmpty())
        assertTrue(SeedCatalog.defaultCropTasks.isEmpty())
        assertTrue(SeedCatalog.defaultExpenses.isEmpty())
        assertTrue(SeedCatalog.defaultNotifications.isEmpty())
    }
}
