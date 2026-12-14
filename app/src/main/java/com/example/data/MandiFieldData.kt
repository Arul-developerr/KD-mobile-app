package com.example.data

import java.util.Locale

data class DataSourceRef(
    val code: String,
    val title: String,
    val url: String
)

data class MarketMeta(
    val id: String,
    val marketName: String,
    val district: String,
    val observationDate: String, // e.g. "14 Dec 2026"
    val isCurrentSnapshot: Boolean, // true for 14 Dec 2026 snapshot, false for historical comparison
    val sourceCode: String,
    val sourceUrl: String
)

data class MandiPriceRecord(
    val marketId: String,
    val marketName: String,
    val district: String,
    val observationDate: String,
    val isCurrentSnapshot: Boolean,
    val commodity: String,
    val variety: String, // "-" when variety not reported
    val minPerQuintal: Int,
    val maxPerQuintal: Int,
    val modalPerQuintal: Int,
    val sourceCode: String,
    val sourceUrl: String,
    val priorDateLabel: String? = null,
    val priorModalPerQuintal: Int? = null,
    val changeSourceCode: String? = null,
    val changeSourceUrl: String? = null
) {
    /** Final column divides modal by 100 (1 quintal = 100 kg). */
    val modalPerKg: Double get() = modalPerQuintal / 100.0

    fun modalPerKgDisplay(): String = String.format(Locale.US, "₹%.2f/kg", modalPerKg)

    fun modalPerQuintalDisplay(): String = "₹%,d/q".format(Locale("en", "IN"), modalPerQuintal)

    /**
     * Only computes a daily change when a prior comparable quote for the exact market,
     * commodity, variety, and unit exists (Source R7 rule). Never fabricates a change.
     */
    fun verifiedDailyChangeLabel(): String? {
        val prior = priorModalPerQuintal ?: return null
        if (prior <= 0) return null
        val diffKg = (modalPerQuintal - prior) / 100.0
        val pct = ((modalPerQuintal - prior).toDouble() / prior.toDouble()) * 100.0
        val arrow = if (diffKg < 0) "↓" else if (diffKg > 0) "↑" else "→"
        val absDiff = kotlin.math.abs(diffKg)
        val absPct = kotlin.math.abs(pct)
        val sign = if (diffKg < 0) "-" else if (diffKg > 0) "+" else ""
        val dateNote = priorDateLabel?.let { " vs $it" }.orEmpty()
        return String.format(Locale.US, "%s ₹%.2f/kg (%s%.1f%%)%s", arrow, absDiff, sign, absPct, dateNote)
    }
}

object MandiFieldData {

    val sources: Map<String, DataSourceRef> = listOf(
        DataSourceRef("R0", "Nagapattinam Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/nagapattinam/nagapattinam-uzhavar-sandhai/"),
        DataSourceRef("R1", "Vedaranyam Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/nagapattinam/vedaranyam-uzhavar-sandhai/"),
        DataSourceRef("M2", "Mayiladuthurai Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/mayiladuthurai/mayiladuthurai-uzhavar-sandhai/"),
        DataSourceRef("A3", "Tiruvarur Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/tiruvarur/tiruvarur-uzhavar-sandhai/"),
        DataSourceRef("M0", "Thanjavur Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/thanjavur/thanjavur-uzhavar-sandhai/"),
        DataSourceRef("A2", "Pattukottai Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/thanjavur/pattukottai-uzhavar-sandhai/"),
        DataSourceRef("M3", "Kumbakonam Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/thanjavur/kumbakonam-uzhavar-sandhai/"),
        DataSourceRef("A7", "Thanjavur Regulated Market (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/thanjavur/thanjavur-rm/"),
        DataSourceRef("A6", "Chidambaram Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/cuddalore/chidambaram-uzhavar-sandhai/"),
        DataSourceRef("M4", "Cuddalore Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/cuddalore/cuddalore-uzhavar-sandhai/"),
        DataSourceRef("A0", "Anna Nagar, Madurai Uzhavar Sandhai (KrashiMitra)", "https://en.krashimitra.com/mandi-prices/tamil-nadu/madurai/anna-nagar-uzhavar-sandhai/"),
        DataSourceRef("R7", "Nagapattinam Tomato Reference (TodayMarketRates)", "https://todaymarketrates.com/mandi/tomato/nagapattinam-uzhavar-sandhai-tamil-nadu/"),
        DataSourceRef("T0", "IMD Station 43347 Observations", "https://city.imd.gov.in/citywx/city_weather_test_try_warnings.php?id=43347"),
        DataSourceRef("T2", "IMD Station 43347 City Forecast", "https://city.imd.gov.in/citywx/citywxnew_warnings.php?id=43347"),
        DataSourceRef("R3", "Nagapattinam District Horticulture Directory", "https://nagapattinam.nic.in/horticulture/"),
        DataSourceRef("R4", "Nagapattinam District Agriculture Office", "https://nagapattinam.nic.in/agriculture/"),
        DataSourceRef("T3", "ICAR Krishi Vigyan Kendra, Sikkal", "https://nagapattinam.nic.in/icar-kvk/"),
        DataSourceRef("T4", "TNAU Rice Seasons & Varieties", "https://agritech.tnau.ac.in/agriculture/agri_seasonandvarieties_rice.html"),
        DataSourceRef("R6", "TNAU Paddy Expert System Season", "https://agritech.tnau.ac.in/expert_system/paddy/season.html"),
        DataSourceRef("R5", "PIB Central Agricultural Programmes Inventory", "https://www.pib.gov.in/PressReleasePage.aspx?PRID=2085183&lang=2&reg=3")
    ).associateBy { it.code }

    val markets: List<MarketMeta> = listOf(
        MarketMeta("nagapattinam_us", "Nagapattinam Uzhavar Sandhai", "Nagapattinam", "14 Dec 2026", true, "R0", sources.getValue("R0").url),
        MarketMeta("vedaranyam_us", "Vedaranyam Uzhavar Sandhai", "Nagapattinam", "11 Dec 2026", false, "R1", sources.getValue("R1").url),
        MarketMeta("mayiladuthurai_us", "Mayiladuthurai Uzhavar Sandhai", "Mayiladuthurai", "14 Dec 2026", true, "M2", sources.getValue("M2").url),
        MarketMeta("tiruvarur_us", "Tiruvarur Uzhavar Sandhai", "Tiruvarur", "10 Dec 2026", false, "A3", sources.getValue("A3").url),
        MarketMeta("thanjavur_us", "Thanjavur Uzhavar Sandhai", "Thanjavur", "14 Dec 2026", true, "M0", sources.getValue("M0").url),
        MarketMeta("pattukottai_us", "Pattukottai Uzhavar Sandhai", "Thanjavur", "26 Nov 2026", false, "A2", sources.getValue("A2").url),
        MarketMeta("kumbakonam_us", "Kumbakonam Uzhavar Sandhai", "Thanjavur", "23 Nov 2026", false, "M3", sources.getValue("M3").url),
        MarketMeta("thanjavur_rm", "Thanjavur RM", "Thanjavur", "10 Dec 2026", false, "A7", sources.getValue("A7").url),
        MarketMeta("chidambaram_us", "Chidambaram Uzhavar Sandhai", "Cuddalore", "14 Dec 2026", true, "A6", sources.getValue("A6").url),
        MarketMeta("cuddalore_us", "Cuddalore Uzhavar Sandhai", "Cuddalore", "13 Dec 2026", false, "M4", sources.getValue("M4").url),
        MarketMeta("madurai_us", "Anna Nagar, Madurai Uzhavar Sandhai", "Madurai", "28 Nov 2026", false, "A0", sources.getValue("A0").url)
    )

    private fun parseRows(meta: MarketMeta, raw: String): List<MandiPriceRecord> =
        raw.trimIndent()
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { line ->
                val p = line.split("|")
                val commodity = p[0].trim()
                val variety = p[1].trim()
                val minQ = p[2].trim().toInt()
                val maxQ = p[3].trim().toInt()
                val modalQ = p[4].trim().toInt()
                val isNagapattinamTomato = meta.id == "nagapattinam_us" && commodity == "Tomato" && variety == "Deshi"
                MandiPriceRecord(
                    marketId = meta.id,
                    marketName = meta.marketName,
                    district = meta.district,
                    observationDate = meta.observationDate,
                    isCurrentSnapshot = meta.isCurrentSnapshot,
                    commodity = commodity,
                    variety = variety,
                    minPerQuintal = minQ,
                    maxPerQuintal = maxQ,
                    modalPerQuintal = modalQ,
                    sourceCode = meta.sourceCode,
                    sourceUrl = meta.sourceUrl,
                    priorDateLabel = if (isNagapattinamTomato) "13 Dec" else null,
                    priorModalPerQuintal = if (isNagapattinamTomato) 3050 else null,
                    changeSourceCode = if (isNagapattinamTomato) "R7" else null,
                    changeSourceUrl = if (isNagapattinamTomato) sources.getValue("R7").url else null
                )
            }
            .toList()

    /** All 381 verified price records across 11 Tamil Nadu markets (133 from 14 Dec 2026 + 248 historical). */
    val allRecords: List<MandiPriceRecord> by lazy {
        val byId = markets.associateBy { it.id }
        buildList {
            addAll(parseRows(byId.getValue("nagapattinam_us"), RAW_NAGAPATTINAM_US))
            addAll(parseRows(byId.getValue("vedaranyam_us"), RAW_VEDARANYAM_US))
            addAll(parseRows(byId.getValue("mayiladuthurai_us"), RAW_MAYILADUTHURAI_US))
            addAll(parseRows(byId.getValue("tiruvarur_us"), RAW_TIRUVARUR_US))
            addAll(parseRows(byId.getValue("thanjavur_us"), RAW_THANJAVUR_US))
            addAll(parseRows(byId.getValue("pattukottai_us"), RAW_PATTUKOTTAI_US))
            addAll(parseRows(byId.getValue("kumbakonam_us"), RAW_KUMBAKONAM_US))
            addAll(parseRows(byId.getValue("thanjavur_rm"), RAW_THANJAVUR_RM))
            addAll(parseRows(byId.getValue("chidambaram_us"), RAW_CHIDAMBARAM_US))
            addAll(parseRows(byId.getValue("cuddalore_us"), RAW_CUDDALORE_US))
            addAll(parseRows(byId.getValue("madurai_us"), RAW_MADURAI_US))
        }
    }

    /** Primary Home reference: Nagapattinam Uzhavar Sandhai Tomato (Deshi), ₹28.00/kg on 14 Dec (-8.2% vs 13 Dec, Source R7). */
    val homeTomatoReference: MandiPriceRecord by lazy {
        allRecords.first { it.marketId == "nagapattinam_us" && it.commodity == "Tomato" }
    }

    /** Verified Thanjavur RM Common Paddy reference: ₹3,350/q on 10 Dec (Source A7). Never substitute for Samba paddy. */
    val thanjavurCommonPaddyReference: MandiPriceRecord by lazy {
        allRecords.first { it.marketId == "thanjavur_rm" && it.commodity == "Paddy (Common)" }
    }

    fun sourceUrl(code: String): String = sources[code]?.url.orEmpty()

    val latestSnapshotCount: Int get() = allRecords.count { it.isCurrentSnapshot }

    val historicalCount: Int get() = allRecords.count { !it.isCurrentSnapshot }

    fun recordsForMarket(marketId: String): List<MandiPriceRecord> =
        allRecords.filter { it.marketId == marketId }

    fun searchRecords(query: String): List<MandiPriceRecord> {
        val q = query.trim()
        if (q.isEmpty()) return allRecords
        return allRecords.filter { r ->
            r.commodity.contains(q, ignoreCase = true) ||
                r.variety.contains(q, ignoreCase = true) ||
                r.marketName.contains(q, ignoreCase = true) ||
                r.district.contains(q, ignoreCase = true)
        }
    }

    fun primaryMarketForDistrict(district: String?): MarketMeta {
        val d = district?.trim().orEmpty()
        return markets.firstOrNull { it.district.equals(d, ignoreCase = true) && it.isCurrentSnapshot }
            ?: markets.firstOrNull { it.district.equals(d, ignoreCase = true) }
            ?: markets.first()
    }

    // 1. Nagapattinam / Uzhavar Sandhai — 14 Dec 2026 (39 records, Source R0)
    private const val RAW_NAGAPATTINAM_US = """
Amaranthus|Amaranthus|1700|2500|2100
Ash Gourd|Gourd|3000|3500|3250
Banana|Poovan|4400|5000|4700
Banana - Green|Banana - Green|3000|3500|3250
Beans|Beans (Whole)|7600|8500|8050
Beetroot|Beetroot|4200|5000|4600
Bhindi / Okra|Bhindi|5400|6000|5700
Bitter Gourd|Bitter Gourd|4500|5000|4750
Bottle Gourd|Bottle Gourd|3800|4200|4000
Brinjal|Round|5600|6000|5800
Cabbage|Cabbage|4100|4100|4100
Carrot|Pusakesar|6000|7000|6500
Chow Chow|Chow Chow|2500|3000|2750
Cluster Beans|Cluster Beans|3700|3700|3700
Coconut|Coconut|4700|5500|5100
Coriander Leaves|I Sort|3800|4000|3900
Cucumber (Kheera)|Cucumber|9500|9500|9500
Drumstick|Drumstick|7400|7400|7400
Elephant Yam / Suran|Elephant Yam (Suran)|5000|6000|5500
Garlic|Garlic|17500|20000|18750
Ginger (Green)|Green Ginger|14600|16000|15300
Green Avare|Green Avare (W)|7800|9500|8650
Green Chilli|Green Chilli|4700|5600|5150
Groundnut|Big (With Shell)|5000|5600|5300
Lemon|Lemon|11400|12000|11700
Lime|Lime|2900|3300|3100
Mango (Raw-Ripe)|Mango - Raw-Ripe|4700|4700|4700
Mint (Pudina)|Mint (Pudina)|3200|3200|3200
Onion|Bellary|4700|6000|5350
Onion Green|Onion Green|13600|14400|14000
Papaya|Papaya|3800|3800|3800
Potato|Red Nainital|3800|4200|4000
Pumpkin|Pumpkin|3700|3700|3700
Radish|Radish|4200|4200|4200
Ridge Gourd (Tori)|Ridge Gourd (Tori)|5300|6000|5650
Snake Gourd|Snake Gourd|2900|3300|3100
Tamarind Fruit|Tamarind Fruit|14200|15500|14850
Tomato|Deshi|2800|2800|2800
Yam (Ratalu)|Yam (Ratalu)|6300|6300|6300
"""

    // 2. Vedaranyam / Uzhavar Sandhai — 11 Dec 2026 Historical (29 records, Source R1)
    private const val RAW_VEDARANYAM_US = """
Amaranthus|-|2200|2500|2350
Ash Gourd|-|2500|3300|2900
Banana|-|4000|4500|4250
Banana - Green|-|2200|3000|2600
Beetroot|-|3600|4500|4050
Bhindi / Okra|-|4800|5500|5150
Bitter Gourd|-|5000|6000|5500
Bottle Gourd|-|3000|3500|3250
Brinjal|-|5000|6500|5750
Cabbage|-|3500|4000|3750
Chow Chow|-|2400|2400|2400
Cluster Beans|-|3500|4000|3750
Coconut|-|5000|5800|5400
Drumstick|-|7000|7000|7000
Ginger (Green)|-|18000|20000|19000
Green Avare|-|10000|12000|11000
Green Chilli|-|4000|4800|4400
Lemon|-|20000|20000|20000
Lime|-|3000|3000|3000
Mango (Raw-Ripe)|-|4500|5000|4750
Onion|-|6000|6500|6250
Onion Green|-|15000|18000|16500
Potato|-|4000|4000|4000
Pumpkin|-|2000|3000|2500
Radish|-|3000|3000|3000
Ridge Gourd (Tori)|-|4500|5000|4750
Snake Gourd|-|4000|4000|4000
Tomato|-|3400|4000|3700
Yam (Ratalu)|-|6500|7000|6750
"""

    // 3. Mayiladuthurai / Uzhavar Sandhai — 14 Dec 2026 (29 records, Source M2)
    private const val RAW_MAYILADUTHURAI_US = """
Amaranthus|Amaranthus|1500|2000|1750
Ash Gourd|Gourd|1500|2000|1750
Banana|Besrai|3500|4000|3750
Banana - Green|Banana - Green|3800|4000|3900
Beetroot|Beetroot|3500|4000|3750
Bhindi / Okra|Bhindi|3500|4000|3750
Bitter Gourd|Bitter Gourd|4500|5000|4750
Bottle Gourd|Bottle Gourd|2500|3000|2750
Brinjal|Round|4500|5000|4750
Cabbage|Cabbage|2500|3000|2750
Carrot|Pusakesar|3500|4000|3750
Cauliflower|Ranchi|4500|5000|4750
Chow Chow|Chow Chow|2500|3000|2750
Cluster Beans|Cluster Beans|4500|5000|4750
Coconut|Coconut|3000|4000|3500
Coriander Leaves|I Sort|4500|5000|4750
Green Avare|Green Avare (W)|5500|6000|5750
Lime|Lime|3500|4000|3750
Mint (Pudina)|Mint (Pudina)|5500|6000|5750
Onion|Bellary|3500|4000|3750
Onion Green|Onion Green|15000|16000|15500
Potato|Red Nainital|3500|4000|3750
Pumpkin|Pumpkin|1500|2000|1750
Radish|Radish|3500|4000|3750
Ridge Gourd (Tori)|Ridge Gourd (Tori)|5500|6000|5750
Snake Gourd|Snake Gourd|3500|4000|3750
Tender Coconut|Tender Coconut|2500|3000|2750
Tomato|Deshi|2500|3000|2750
Yam (Ratalu)|Yam (Ratalu)|8000|9000|8500
"""

    // 4. Tiruvarur / Uzhavar Sandhai — 10 Dec 2026 Historical (23 records, Source A3)
    private const val RAW_TIRUVARUR_US = """
Amaranthus|Amaranthus|2000|2000|2000
Ash Gourd|Gourd|3000|3000|3000
Banana|Poovan|6000|6000|6000
Banana - Green|Banana - Green|5000|5000|5000
Bhindi / Okra|Bhindi|4000|4000|4000
Bitter Gourd|Bitter Gourd|5000|5000|5000
Bottle Gourd|Bottle Gourd|3400|3400|3400
Brinjal|Round|3800|3800|3800
Cluster Beans|Cluster Beans|4000|4000|4000
Coconut|Coconut|6000|6000|6000
Coriander Leaves|I Sort|4000|4000|4000
Drumstick|Drumstick|14000|14000|14000
Green Chilli|Green Chilli|5000|5000|5000
Lemon|Lemon|12000|12000|12000
Lime|Lime|4000|4000|4000
Mango (Raw-Ripe)|Mango - Raw-Ripe|5000|5000|5000
Mint (Pudina)|Mint (Pudina)|6000|6000|6000
Pumpkin|Pumpkin|2800|2800|2800
Radish|Radish|3600|3600|3600
Ridge Gourd (Tori)|Ridge Gourd (Tori)|4000|4000|4000
Snake Gourd|Snake Gourd|4000|4000|4000
Tapioca|Tapioca|4000|4000|4000
Tomato|Deshi|2600|2600|2600
"""

    // 5. Thanjavur / Uzhavar Sandhai — 14 Dec 2026 (53 records, Source M0)
    private const val RAW_THANJAVUR_US = """
Amaranthus|Amaranthus|2000|2000|2000
Apple|American|20000|20000|20000
Ash Gourd|Gourd|2000|2000|2000
Banana|Besrai|5000|10000|7500
Banana - Green|Banana - Green|5000|5000|5000
Beans|Beans (Whole)|5600|5600|5600
Beetroot|Beetroot|4800|4800|4800
Betel Leaves|Mysore|18000|18000|18000
Bhindi / Okra|Bhindi|4400|4400|4400
Bitter Gourd|Bitter Gourd|5000|6400|5700
Bottle Gourd|Bottle Gourd|3000|3000|3000
Brinjal|Round|3800|5600|4700
Cabbage|Cabbage|3000|3000|3000
Capsicum|Capsicum|7600|7600|7600
Carrot|Pusakesar|6600|6600|6600
Cauliflower|Ranchi|4800|4800|4800
Chikku / Sapota|Sapota|7000|7000|7000
Chow Chow|Chow Chow|2800|2800|2800
Cluster Beans|Cluster Beans|4000|4000|4000
Coconut|Coconut|6000|6000|6000
Colacasia|Colacasia|7600|7600|7600
Coriander Leaves|I Sort|3500|3500|3500
Drumstick|Drumstick|14000|14000|14000
Elephant Yam / Suran|Elephant Yam (Suran)|4400|4400|4400
Garlic|Garlic|28000|28000|28000
Ginger (Green)|Green Ginger|9000|20000|14500
Grapes|Annabesahai|12000|12000|12000
Green Avare|Green Avare (W)|5600|8000|6800
Green Chilli|Green Chilli|6000|6000|6000
Green Peas|Green Peas|7000|7000|7000
Guava|Guava Allahabad|10000|10000|10000
Indian Beans|Indian Beans (Seam)|8000|8000|8000
Knol Khol|Knol Khol|4400|4400|4400
Lemon|Lemon|12000|12000|12000
Mango (Raw-Ripe)|Mango - Raw-Ripe|10000|10000|10000
Mint (Pudina)|Mint (Pudina)|6000|6000|6000
Mousambi (Sweet Lime)|Mousambi|8000|8000|8000
Mushroom|Mushroom|25000|25000|25000
Onion|Bellary|5600|5600|5600
Onion Green|Onion Green|13400|13400|13400
Orange|Darjeeling|10000|10000|10000
Papaya|Papaya|6000|6000|6000
Pomegranate|Pomegranate|20000|20000|20000
Potato|Red Nainital|3000|5000|4000
Pumpkin|Pumpkin|2000|2000|2000
Radish|Radish|3000|3000|3000
Ridge Gourd (Tori)|Ridge Gourd (Tori)|5400|5400|5400
Snake Gourd|Snake Gourd|4000|5000|4500
Sweet Potato|Hosur Red|6000|6000|6000
Tapioca|Tapioca|3000|3000|3000
Thondekai|Thondekai|5000|5000|5000
Tomato|Deshi|3000|3000|3000
Yam (Ratalu)|Yam (Ratalu)|6400|6400|6400
"""

    // 6. Pattukottai / Uzhavar Sandhai — 26 Nov 2026 Historical (38 records, Source A2)
    private const val RAW_PATTUKOTTAI_US = """
Amaranthus|Amaranthus|2000|2000|2000
Ash Gourd|Gourd|3000|3000|3000
Banana|Besrai|3500|3500|3500
Banana - Green|Banana - Green|3000|3000|3000
Beans|Beans (Whole)|7000|7000|7000
Beetroot|Beetroot|5000|5000|5000
Bhindi / Okra|Bhindi|5400|5400|5400
Bitter Gourd|Bitter Gourd|6000|6000|6000
Bottle Gourd|Bottle Gourd|2600|2600|2600
Brinjal|Round|4000|5400|4700
Cabbage|Cabbage|3400|3400|3400
Capsicum|Capsicum|6000|6000|6000
Carrot|Pusakesar|5800|5800|5800
Cauliflower|Ranchi|4800|4800|4800
Chow Chow|Chow Chow|3400|3400|3400
Cluster Beans|Cluster Beans|4000|4000|4000
Coconut|Coconut|5000|5000|5000
Colacasia|Colacasia|7000|7000|7000
Coriander Leaves|I Sort|3200|3200|3200
Elephant Yam / Suran|Elephant Yam (Suran)|4500|4500|4500
Garlic|Garlic|20000|20000|20000
Ginger (Green)|Green Ginger|12000|18000|15000
Green Avare|Green Avare (W)|9400|9400|9400
Green Chilli|Green Chilli|5800|5800|5800
Lemon|Lemon|17000|17000|17000
Lime|Lime|4000|4000|4000
Mango (Raw-Ripe)|Mango - Raw-Ripe|9000|12000|10500
Mint (Pudina)|Mint (Pudina)|6400|6400|6400
Onion|Bellary|5000|7000|6000
Onion Green|Onion Green|15000|15000|15000
Potato|Red Nainital|3400|3400|3400
Pumpkin|Pumpkin|2600|2600|2600
Radish|Radish|4400|4400|4400
Ridge Gourd (Tori)|Ridge Gourd (Tori)|5600|5600|5600
Snake Gourd|Snake Gourd|4400|4400|4400
Tapioca|Tapioca|3000|3000|3000
Tomato|Deshi|5000|5000|5000
Yam (Ratalu)|Yam (Ratalu)|7000|7000|7000
"""

    // 7. Kumbakonam / Uzhavar Sandhai — 23 Nov 2026 Historical (42 records, Source M3)
    private const val RAW_KUMBAKONAM_US = """
Amaranthus|Amaranthus|2000|2000|2000
Amla|Amla|6000|6000|6000
Ash Gourd|Gourd|2400|2400|2400
Banana|Besrai|4000|4000|4000
Banana - Green|Banana - Green|4800|4800|4800
Beans|Beans (Whole)|8400|10800|9600
Beetroot|Beetroot|4800|4800|4800
Bhindi / Okra|Bhindi|3600|4800|4200
Bitter Gourd|Bitter Gourd|7200|7200|7200
Bottle Gourd|Bottle Gourd|3600|3600|3600
Brinjal|Round|8400|10800|9600
Cabbage|Cabbage|3000|3000|3000
Capsicum|Capsicum|9600|9600|9600
Carrot|Pusakesar|4800|6000|5400
Cauliflower|Ranchi|6000|6000|6000
Chow Chow|Chow Chow|3600|3600|3600
Cluster Beans|Cluster Beans|5400|5400|5400
Coconut|Coconut|6000|6600|6300
Colacasia|Colacasia|6000|6000|6000
Coriander Leaves|I Sort|3600|3600|3600
Drumstick|Drumstick|16000|19200|17600
Elephant Yam / Suran|Elephant Yam (Suran)|4800|4800|4800
Garlic|Garlic|20000|27000|23500
Ginger (Green)|Green Ginger|9600|21600|15600
Green Avare|Green Avare (W)|8400|12000|10200
Green Chilli|Green Chilli|6000|6000|6000
Guava|Guava Allahabad|8000|8000|8000
Lemon|Lemon|18000|20000|19000
Lime|Lime|4000|4000|4000
Mango (Raw-Ripe)|Mango - Raw-Ripe|8400|8400|8400
Mint (Pudina)|Mint (Pudina)|6000|6000|6000
Mushroom|Mushroom|30000|30000|30000
Onion|Bellary|6000|7200|6600
Onion Green|Onion Green|14000|16800|15400
Papaya|Papaya|4000|4000|4000
Potato|Red Nainital|3000|3600|3300
Pumpkin|Pumpkin|2400|2400|2400
Radish|Radish|4800|4800|4800
Ridge Gourd (Tori)|Ridge Gourd (Tori)|7200|7200|7200
Snake Gourd|Snake Gourd|4200|4200|4200
Tomato|Deshi|4400|5000|4700
Yam (Ratalu)|Yam (Ratalu)|7200|7200|7200
"""

    // 8. Thanjavur RM — 10 Dec 2026 Historical (1 record, Source A7)
    private const val RAW_THANJAVUR_RM = """
Paddy (Common)|-|3200|3500|3350
"""

    // 9. Chidambaram / Uzhavar Sandhai — 14 Dec 2026 (12 records, Source A6)
    private const val RAW_CHIDAMBARAM_US = """
Banana|Besrai|4000|4000|4000
Banana - Green|Banana - Green|2500|3000|2750
Bottle Gourd|Bottle Gourd|3000|3000|3000
Brinjal|Round|4000|4000|4000
Coconut|Coconut|5000|6000|5500
Green Chilli|Green Chilli|6000|6000|6000
Onion|Bellary|4000|4000|4000
Onion Green|Onion Green|14000|14000|14000
Potato|Red Nainital|4000|4000|4000
Radish|Radish|4000|4000|4000
Snake Gourd|Snake Gourd|3000|3000|3000
Tomato|Local|2500|3000|2750
"""

    // 10. Cuddalore / Uzhavar Sandhai — 13 Dec 2026 Historical (43 records, Source M4)
    private const val RAW_CUDDALORE_US = """
Amaranthus|Amaranthus|2000|3000|2500
Amla|Amla|6000|6000|6000
Ash Gourd|Gourd|3000|3000|3000
Banana|Besrai|4000|8000|6000
Banana - Green|Banana - Green|3000|3500|3250
Beans|Beans (Whole)|5000|5000|5000
Beetroot|Beetroot|3000|3000|3000
Bhindi / Okra|Bhindi|5000|5000|5000
Bitter Gourd|Bitter Gourd|6000|7000|6500
Bottle Gourd|Bottle Gourd|3000|4000|3500
Brinjal|Round|3500|4000|3750
Cabbage|Cabbage|2500|2500|2500
Capsicum|Capsicum|6000|6000|6000
Carrot|Pusakesar|5000|5000|5000
Cauliflower|Ranchi|3500|3500|3500
Chikku / Sapota|Sapota|6000|6000|6000
Chow Chow|Chow Chow|3000|3000|3000
Cluster Beans|Cluster Beans|5000|5000|5000
Coconut|Coconut|7000|8000|7500
Colacasia|Colacasia|7000|7000|7000
Coriander Leaves|I Sort|5000|5000|5000
Drumstick|Drumstick|15000|15000|15000
Ginger (Green)|Green Ginger|7000|7000|7000
Green Avare|Green Avare (W)|5000|5000|5000
Green Chilli|Green Chilli|6000|7000|6500
Groundnut|Big (With Shell)|8000|8000|8000
Guava|Guava Allahabad|7000|8000|7500
Knol Khol|Knol Khol|4000|4000|4000
Lemon|Lemon|12000|15000|13500
Mango (Raw-Ripe)|Mango - Raw-Ripe|6000|12000|9000
Mint (Pudina)|Mint (Pudina)|4000|4000|4000
Onion|Bellary|3600|6000|4800
Onion Green|Onion Green|13000|15000|14000
Papaya|Papaya|4000|4000|4000
Potato|Red Nainital|3500|3500|3500
Pumpkin|Pumpkin|2000|2500|2250
Radish|Radish|3000|4000|3500
Ridge Gourd (Tori)|Ridge Gourd (Tori)|8000|8000|8000
Snake Gourd|Snake Gourd|4500|4500|4500
Sweet Potato|Hosur Red|5000|6000|5500
Tapioca|Tapioca|5000|6000|5500
Tomato|Deshi|2600|2600|2600
Yam (Ratalu)|Yam (Ratalu)|5000|5000|5000
"""

    // 11. Anna Nagar, Madurai / Uzhavar Sandhai — 28 Nov 2026 Historical (72 records, Source A0)
    private const val RAW_MADURAI_US = """
Amaranthus|Amaranthus|1500|2000|1750
Amla|Amla|4000|5000|4500
Apple|American|16000|18000|17000
Ash Gourd|Gourd|1600|1800|1700
Banana|Besrai|3500|4000|3750
Banana|Red Banana|9000|9000|9000
Banana - Green|Banana - Green|2000|2500|2250
Beans|Beans (Whole)|4800|4800|4800
Beetroot|Beetroot|4600|5000|4800
Bhindi / Okra|Bhindi|2600|3000|2800
Bitter Gourd|Bitter Gourd|5000|5500|5250
Bitter Gourd|Other|3600|3600|3600
Bottle Gourd|Bottle Gourd|2000|2500|2250
Brinjal|Round|3000|4200|3600
Cabbage|Cabbage|2600|2800|2700
Capsicum|Capsicum|5800|5800|5800
Carrot|Pusakesar|4800|4800|4800
Cauliflower|Ranchi|3600|4000|3800
Chikku / Sapota|Sapota|4000|6000|5000
Chilli Red|Bold|20000|20000|20000
Chow Chow|Chow Chow|3000|3600|3300
Cluster Beans|Cluster Beans|3000|3600|3300
Coconut|Coconut|6200|6200|6200
Colacasia|Colacasia|5400|5400|5400
Coriander Leaves|I Sort|3000|3000|3000
Cowpea|Cowpea (Veg)|3600|4000|3800
Cucumber (Kheera)|Cucumber|4000|4000|4000
Custard Apple|Custard Apple (Sharifa)|5500|6000|5750
Drumstick|Drumstick|14000|15000|14500
Elephant Yam / Suran|Elephant Yam (Suran)|4000|4000|4000
Garlic|Garlic|16000|18000|17000
Ginger (Green)|Green Ginger|7500|7500|7500
Grapes|Annabesahai|10000|10000|10000
Green Avare|Green Avare (W)|5000|7200|6100
Green Avare|Other|7000|7400|7200
Green Chilli|Green Chilli|5000|5000|5000
Groundnut|Big (With Shell)|6000|7000|6500
Guava|Guava Allahabad|10000|10000|10000
Indian Beans|Indian Beans (Seam)|6600|7600|7100
Karbuja (Musk Melon)|Karbhuja|5000|5000|5000
Knol Khol|Knol Khol|3600|4000|3800
Lemon|Lemon|12000|15000|13500
Lime|Lime|4600|4600|4600
Mango (Raw-Ripe)|Mango - Raw-Ripe|7000|11000|9000
Marigold (Calcutta)|Marigold (Calcutta)|6000|6000|6000
Mint (Pudina)|Mint (Pudina)|6200|6200|6200
Mousambi (Sweet Lime)|Mousambi|7500|7500|7500
Mushroom|Mushroom|22000|22000|22000
Onion|Bellary|6600|7200|6900
Onion Green|Onion Green|11800|14400|13100
Orange|Darjeeling|7000|7000|7000
Papaya|Papaya|5000|5500|5250
Pineapple|Pineapple|7500|7500|7500
Pomegranate|Pomegranate|17000|19000|18000
Potato|Other|6600|7200|6900
Potato|Red Nainital|5500|6000|5750
Pumpkin|Pumpkin|1600|1800|1700
Radish|Radish|3000|3600|3300
Ridge Gourd (Tori)|Ridge Gourd (Tori)|3600|4000|3800
Snake Gourd|Snake Gourd|3000|3600|3300
Sweet Corn|Sweet Corn|3000|3000|3000
Sweet Potato|Hosur Red|5000|5600|5300
Tamarind Fruit|Tamarind Fruit|14000|14000|14000
Tapioca|Tapioca|3600|4000|3800
Tender Coconut|Tender Coconut|4000|4500|4250
Thondekai|Thondekai|3600|3600|3600
Tomato|Deshi|3500|4000|3750
Tomato|Other|3000|3200|3100
Tube Rose (Loose)|Tube Rose (Loose)|6000|6000|6000
Turnip|Turnip|5000|6000|5500
Water Melon|Water Melon|2000|2400|2200
Yam (Ratalu)|Yam (Ratalu)|6000|6000|6000
"""
}
