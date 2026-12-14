package com.example.data

import android.content.Context
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

data class DemoMandiRecord(
    val id: String,
    val commodity: String,
    val commodityTa: String,
    val variety: String,
    val modalINRPerKg: Double,
    val date: String,
    val market: String,
    val source: String
) {
    fun displayCommodity(language: String): String =
        if (language == "ta" && commodityTa.isNotBlank()) commodityTa else commodity

    fun modalPriceDisplay(): String {
        val formatted = if (modalINRPerKg % 1.0 == 0.0) {
            modalINRPerKg.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", modalINRPerKg).trimEnd('0').trimEnd('.')
        }
        return "₹$formatted/kg"
    }
}

data class DemoMarketDataset(
    val currency: String = "INR",
    val demoOnly: Boolean = true,
    val listings: List<MarketplaceListing> = emptyList(),
    val mandiRecords: List<DemoMandiRecord> = emptyList()
)

object DemoMarketCatalog {
    private const val ASSET_FILE = "thulir_market_demo.json"

    @Volatile
    private var cached: DemoMarketDataset? = null

    fun load(context: Context, forceReload: Boolean = false): DemoMarketDataset {
        if (!forceReload) {
            cached?.let { return it }
        }
        val parsed = runCatching {
            val rawJson = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            parseJson(rawJson)
        }.getOrElse {
            DemoMarketDataset()
        }
        cached = parsed
        return parsed
    }

    internal fun parseJson(rawJson: String): DemoMarketDataset {
        val root = JSONObject(rawJson)
        val currency = root.optString("currency", "INR")
        val demoOnly = root.optBoolean("demoOnly", true)

        val listingsArray = root.optJSONArray("listings")
        val listings = buildList {
            if (listingsArray != null) {
                for (i in 0 until listingsArray.length()) {
                    val obj = listingsArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "demo-${i + 1}")
                    val rawCategory = obj.optString("category", "Produce")
                    val normalizedCategory = normalizeCategory(rawCategory)
                    val nameEn = obj.optString("name", "").trim()
                    val nameTa = obj.optString("nameTa", "").trim()
                    val price = obj.optDouble("price", 0.0)
                    val unit = obj.optString("unit", "kg").trim()
                    val qtyNum = obj.optInt("quantity", 1)
                    val seller = obj.optString("seller", "Demo Seller").trim()
                    val location = obj.optString("location", "Nagapattinam").trim()
                    val distanceKm = obj.optDouble("distanceKm", 0.0)
                    val retailRange = obj.optString("retailRange", "").trim()
                    val priceSource = obj.optString("priceSource", "Simulated").trim()
                    val thumbnailUrl = obj.optString("thumbnailUrl", "").takeIf { it.isNotBlank() }

                    // Hard safety guardrails: demo listings are NEVER verified and NEVER enable real transactions
                    val quantityDisplay = formatQuantity(qtyNum, unit, normalizedCategory)
                    val priceDisplay = formatPriceDisplay(price, unit)
                    val qualityLabel = when {
                        retailRange.isNotBlank() -> "Retail ref $retailRange"
                        else -> "Demo sample · $priceSource"
                    }
                    val description = buildString {
                        append("Demo catalog listing for previewing Thulir Marketplace. ")
                        if (retailRange.isNotBlank()) {
                            append("Reference retail range: $retailRange. ")
                        }
                        append("Price source: $priceSource. ")
                        append("Simulated seller ($seller) — real calls, chats, and transactions are disabled in Demo Mode.")
                    }

                    add(
                        MarketplaceListing(
                            id = id,
                            sellerId = "demo_seller_${id}",
                            sellerName = seller,
                            sellerRating = 0.0,
                            sellerVerified = false, // NEVER verified for demo sellers
                            category = normalizedCategory,
                            title = nameEn,
                            priceDisplay = priceDisplay,
                            priceAmount = price,
                            quantity = quantityDisplay,
                            quality = qualityLabel,
                            location = location,
                            distanceKm = distanceKm,
                            description = description,
                            imageKey = resolveHighResImageKey(normalizedCategory, nameEn),
                            status = "ACTIVE",
                            visibility = "PUBLIC",
                            viewsCount = 0,
                            enquiriesCount = 0,
                            titleTa = nameTa,
                            unitLabel = unit,
                            retailRange = retailRange,
                            priceSource = priceSource,
                            isDemo = true,
                            contactEnabled = false, // NEVER allow fake calls/chats/transactions
                            thumbnailUrl = thumbnailUrl
                        )
                    )
                }
            }
        }

        val mandiArray = root.optJSONArray("mandi")
        val mandiRecords = buildList {
            if (mandiArray != null) {
                for (i in 0 until mandiArray.length()) {
                    val obj = mandiArray.optJSONObject(i) ?: continue
                    val commodity = obj.optString("commodity", "").trim()
                    if (commodity.isBlank()) continue
                    val variety = obj.optString("variety", "Local").trim()
                    val modal = obj.optDouble("modalINRPerKg", 0.0)
                    val date = obj.optString("date", "").trim()
                    val market = obj.optString("market", "Nagapattinam Uzhavar Sandhai").trim()
                    val source = obj.optString("source", "").trim()
                    add(
                        DemoMandiRecord(
                            id = "mandi_${i + 1}_${date}",
                            commodity = commodity,
                            commodityTa = tamilForMandiCommodity(commodity),
                            variety = variety,
                            modalINRPerKg = modal,
                            date = date,
                            market = market,
                            source = source
                        )
                    )
                }
            }
        }

        return DemoMarketDataset(
            currency = currency,
            demoOnly = demoOnly,
            listings = listings,
            mandiRecords = mandiRecords
        )
    }

    private fun normalizeCategory(raw: String): String = when (raw.trim().lowercase(Locale.US)) {
        "produce" -> "PRODUCE"
        "seeds" -> "SEEDS"
        "cattle" -> "CATTLE"
        "equipment" -> "EQUIPMENT"
        else -> "PRODUCE"
    }

    private fun formatPriceDisplay(price: Double, unit: String): String {
        val nf = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = if (price % 1.0 == 0.0) 0 else 2
        }
        val formattedPrice = nf.format(price)
        return if (unit.isBlank()) "₹$formattedPrice" else "₹$formattedPrice/$unit"
    }

    private fun formatQuantity(qty: Int, unit: String, category: String): String = when {
        unit.equals("5 kg", ignoreCase = true) -> "$qty × 5 kg bags"
        unit.equals("kg", ignoreCase = true) -> "$qty kg"
        unit.equals("head", ignoreCase = true) -> if (qty == 1) "1 head" else "$qty heads"
        unit.equals("hour", ignoreCase = true) || unit.equals("day", ignoreCase = true) ->
            if (qty == 1) "1 unit ($unit)" else "$qty units ($unit)"
        category == "EQUIPMENT" -> "$qty unit"
        else -> "$qty $unit".trim()
    }

    /**
     * Maps every demo product to a crisp, high-resolution local agricultural photograph.
     * Never enlarges low-resolution 64px thumbnails into hero cards.
     */
    internal fun resolveHighResImageKey(category: String, name: String): String {
        val n = name.lowercase(Locale.US)
        return when (category) {
            "SEEDS" -> when {
                n.contains("adt 43") -> "paddy_seeds"
                n.contains("cr 1009") || n.contains("paddy") -> "qa_seeds"
                else -> "market_pulses_groundnut"
            }
            "CATTLE" -> when {
                n.contains("hf") -> "dairy_cow"
                else -> "qa_cattle"
            }
            "EQUIPMENT" -> when {
                n.contains("tractor") -> "tractor"
                else -> "market_farm_equipment"
            }
            else -> when {
                n.contains("tomato") -> "tomatoes"
                n.contains("coconut") || n.contains("banana") || n.contains("plantain") -> "market_coconuts_banana"
                n.contains("leaves") || n.contains("spinach") || n.contains("mint") ||
                    n.contains("coriander") || n.contains("amaranth") -> "market_leafy_greens"
                n.contains("onion") || n.contains("shallot") || n.contains("potato") ||
                    n.contains("beetroot") || n.contains("carrot") || n.contains("radish") ||
                    n.contains("yam") || n.contains("colocasia") || n.contains("garlic") ||
                    n.contains("ginger") || n.contains("mushroom") -> "market_onions_roots"
                else -> "market_gourds_beans"
            }
        }
    }

    private fun tamilForMandiCommodity(commodity: String): String = when (commodity.lowercase(Locale.US)) {
        "tomato" -> "தக்காளி"
        "amaranthus" -> "சிறு கீரை"
        "ash gourd" -> "சாம்பல் பூசணிக்காய்"
        "banana" -> "வாழைப்பழம்"
        "beans" -> "பீன்ஸ்"
        "beetroot" -> "பீட்ரூட்"
        "bitter gourd" -> "பாகற்காய்"
        "bottle gourd" -> "சுரைக்காய்"
        "brinjal" -> "கத்திரிக்காய்"
        "cabbage" -> "முட்டைக்கோஸ்"
        "carrot" -> "கேரட்"
        "chow chow (chayote)" -> "சௌசௌ"
        "cluster beans" -> "கொத்தவரை"
        "coconut" -> "தேங்காய்"
        "coriander leaves" -> "கொத்துமல்லி"
        "cucumber" -> "வெள்ளரிக்காய்"
        "drumstick" -> "முருங்கைக்காய்"
        "garlic" -> "பூண்டு"
        "ginger" -> "இஞ்சி"
        "green chilli" -> "பச்சை மிளகாய்"
        "green avare (field beans)" -> "அவரைக்காய்"
        "ladies finger (bhindi)" -> "வெண்டைக்காய்"
        "lemon" -> "எலுமிச்சை"
        "lime" -> "எலுமிச்சை (சிறியது)"
        "mango (raw and ripe)" -> "மாங்காய் / மாம்பழம்"
        "mint (pudina)" -> "புதினா"
        "onion" -> "பெரிய வெங்காயம்"
        "papaya" -> "பப்பாளி"
        "potato" -> "உருளைக்கிழங்கு"
        "pumpkin" -> "பூசணி"
        "radish" -> "முள்ளங்கி"
        "raw banana" -> "வாழைக்காய்"
        "ridge gourd" -> "பீர்க்கங்காய்"
        "snake gourd" -> "புடலங்காய்"
        "spring onion" -> "பச்சை வெங்காயம்"
        "tamarind" -> "புளி"
        "yam" -> "சேனைக்கிழங்கு"
        else -> commodity
    }
}
