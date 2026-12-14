package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.EligibilityInput
import com.example.data.EligibilityMatch
import com.example.data.GovernmentScheme
import com.example.data.MandiFieldData
import com.example.data.SeedCatalog
import com.example.ui.components.OrganicWaveBandShape
import com.example.ui.components.PhotoAsset
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ThulirBuddyMascot
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirLimeFilterChip
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal

// --- Shared Scheme Helpers & Localization ---

internal data class EligibilityRuleBreakdown(
    val districtOk: Boolean,
    val cropOk: Boolean,
    val landOk: Boolean,
    val tenureOk: Boolean
) {
    val allMatched: Boolean get() = districtOk && cropOk && landOk && tenureOk
}

internal fun evaluateRuleBreakdown(
    scheme: GovernmentScheme,
    input: EligibilityInput
): EligibilityRuleBreakdown {
    val districtOk = input.district == "Another district" || scheme.eligibleDistricts.contains(input.district)
    val cropOk = input.crop == "Other crop" || scheme.eligibleCrops.contains(input.crop)
    val acres = when (input.landBracket) {
        "Under 1 acre" -> 0.8
        "1 to 2.5 acres" -> 2.0
        "Over 2.5 to 5 acres" -> 4.0
        else -> 7.0
    }
    val landOk = acres <= scheme.maxAcres
    val tenureOk = input.tenure == "Other arrangement" || scheme.eligibleTenures.contains(input.tenure)
    return EligibilityRuleBreakdown(
        districtOk = districtOk,
        cropOk = cropOk,
        landOk = landOk,
        tenureOk = tenureOk
    )
}

internal fun openOfficialPortal(context: Context, url: String, lang: String) {
    val result = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
    if (result.isFailure) {
        Toast.makeText(
            context,
            Bilingual.pick(lang, "Unable to open browser for $url", "இணையதளத்தைத் திறக்க முடியவில்லை"),
            Toast.LENGTH_SHORT
        ).show()
    }
}

internal fun dialHelpline(context: Context, number: String, lang: String) {
    val result = runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
    if (result.isFailure) {
        Toast.makeText(
            context,
            Bilingual.pick(lang, "Dial $number for assistance", "உதவிக்கு $number அழைக்கவும்"),
            Toast.LENGTH_SHORT
        ).show()
    }
}

internal fun localizedSchemeLevel(level: String, lang: String): String = when (level) {
    "State" -> Bilingual.pick(lang, "State", "மாநில அரசு")
    "Central" -> Bilingual.pick(lang, "Central", "மத்திய அரசு")
    else -> level
}

internal fun localizedDaysLeft(days: Int, lang: String): String =
    Bilingual.pick(lang, "Check current notice", "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்")

internal fun localizedDistrict(value: String, lang: String): String = when (value) {
    "Nagapattinam" -> Bilingual.pick(lang, "Nagapattinam", "நாகப்பட்டினம்")
    "Mayiladuthurai" -> Bilingual.pick(lang, "Mayiladuthurai", "மயிலாடுதுறை")
    "Thanjavur" -> Bilingual.pick(lang, "Thanjavur", "தஞ்சாவூர்")
    "Tiruvarur" -> Bilingual.pick(lang, "Tiruvarur", "திருவாரூர்")
    "Cuddalore" -> Bilingual.pick(lang, "Cuddalore", "கடலூர்")
    "Another district" -> Bilingual.pick(lang, "Another district", "பிற மாவட்டம்")
    else -> value
}

internal fun localizedCrop(value: String, lang: String): String = when (value) {
    "Paddy" -> Bilingual.pick(lang, "Paddy", "நெல்")
    "Banana" -> Bilingual.pick(lang, "Banana", "வாழை")
    "Vegetables" -> Bilingual.pick(lang, "Vegetables", "காய்கறிகள்")
    "Sugarcane" -> Bilingual.pick(lang, "Sugarcane", "கரும்பு")
    "Other crop" -> Bilingual.pick(lang, "Other crop", "பிற பயிர்")
    else -> value
}

internal fun localizedLandBracket(value: String, lang: String): String = when (value) {
    "Under 1 acre" -> Bilingual.pick(lang, "Under 1 acre", "1 ஏக்கருக்கு குறைவு")
    "1 to 2.5 acres" -> Bilingual.pick(lang, "1 to 2.5 acres", "1 முதல் 2.5 ஏக்கர்")
    "Over 2.5 to 5 acres" -> Bilingual.pick(lang, "Over 2.5 to 5 acres", "2.5 முதல் 5 ஏக்கர்")
    "More than 5 acres" -> Bilingual.pick(lang, "More than 5 acres", "5 ஏக்கருக்கு மேல்")
    else -> value
}

internal fun localizedTenure(value: String, lang: String): String = when (value) {
    "I own it" -> Bilingual.pick(lang, "I own it", "சொந்த நிலம்")
    "I lease it" -> Bilingual.pick(lang, "I lease it", "குத்தகை நிலம்")
    "Both owned and leased" -> Bilingual.pick(lang, "Both owned and leased", "சொந்தம் & குத்தகை")
    "Other arrangement" -> Bilingual.pick(lang, "Other arrangement", "பிற வகை")
    else -> value
}

/**
 * Renders clean, artifact-free agricultural photography framed specifically for each scheme.
 */
@Composable
internal fun SchemePhotoThumbnail(
    schemeId: String,
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val resolvedKey = when (schemeId) {
        "micro_irrigation_support" -> "weather_hills"
        "integrated_horticulture" -> "welcome_schemes"
        "agricultural_development" -> "paddy_field"
        "rainfed_area_development" -> "splash_sunrise"
        "pmfby_crop_insurance" -> "splash_sunrise"
        "pm_kisan_samman" -> "paddy_field"
        "smam_farm_machinery" -> "tractor"
        "smsp_seed_material" -> "paddy_seeds"
        else -> imageKey
    }
    Box(modifier = modifier) {
        PhotoAsset(
            imageKey = resolvedKey,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private data class SchemeFilterChip(
    val key: String,
    val labelEn: String,
    val labelTa: String
)

private val SchemeFilters = listOf(
    SchemeFilterChip("All", "All", "அனைத்தும்"),
    SchemeFilterChip("State", "District / State", "மாவட்டம் / மாநிலம்"),
    SchemeFilterChip("Central", "Central", "மத்திய அரசு"),
    SchemeFilterChip("Crop", "Crop", "பயிர்"),
    SchemeFilterChip("Subsidy", "Subsidy", "மானியம்"),
    SchemeFilterChip("Insurance", "Insurance", "காப்பீடு"),
    SchemeFilterChip("Eligible", "Topic match", "தலைப்பு பொருத்தம்")
)

// --- 10 Redesigned Schemes Hub (Reference 1, Screen 2) ---
@Composable
fun SchemesHubScreen(
    eligibilityInput: EligibilityInput,
    onOpenSaved: () -> Unit,
    onStartEligibility: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onToggleLanguage: () -> Unit = {},
    bottomDockPadding: Dp = 84.dp
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val eligibleCount = remember(eligibilityInput) {
        SeedCatalog.schemes.count {
            SeedCatalog.evaluateEligibility(it, eligibilityInput) == EligibilityMatch.ELIGIBLE
        }
    }

    val schemes = remember(search, selectedFilter, eligibilityInput) {
        SeedCatalog.schemes
            .filter { s ->
                val matchesSearch = search.isBlank() ||
                    s.titleEn.contains(search, true) ||
                    s.titleTa.contains(search, true) ||
                    s.shortBenefitEn.contains(search, true) ||
                    s.shortBenefitTa.contains(search, true) ||
                    s.subsidyHighlightEn.contains(search, true) ||
                    s.subsidyHighlightTa.contains(search, true) ||
                    s.portalNameEn.contains(search, true)
                val matchesFilter = when (selectedFilter) {
                    "All" -> true
                    "Eligible" -> SeedCatalog.evaluateEligibility(s, eligibilityInput) == EligibilityMatch.ELIGIBLE
                    "Central", "State" -> s.level.equals(selectedFilter, true)
                    else -> s.category.equals(selectedFilter, true)
                }
                matchesSearch && matchesFilter
            }
    }

    val filteredPibTopics = remember(search) {
        SeedCatalog.tnApplicablePibProgrammes.filter { topic ->
            search.isBlank() ||
                topic.key.contains(search, true) ||
                topic.topicEn.contains(search, true) ||
                topic.topicTa.contains(search, true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = bottomDockPadding + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Row: Outlined green bookmark shortcut + Bold "Schemes" heading + quick language toggle
        item(key = "schemes_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenSaved,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("schemes_saved_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = Bilingual.saved(lang),
                            tint = colors.forest,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Bilingual.pick(lang, "Schemes", "அரசு திட்டங்கள்"),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shadowElevation = if (colors.isDark) 0.dp else 3.dp,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .clip(CircleShape)
                        .thulirPressScale(onClick = onToggleLanguage)
                        .testTag("schemes_lang_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = Bilingual.pick(lang, "Switch language", "மொழியை மாற்று"),
                            tint = colors.forest,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (lang == "ta") "EN" else "தமிழ்",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.forest
                        )
                    }
                }
            }
        }

        // 2. Rounded Search Field with Voice Microphone
        item(key = "schemes_search") {
            val searchShape = RoundedCornerShape(26.dp)
            TextField(
                value = search,
                onValueChange = { search = it },
                placeholder = {
                    Text(
                        text = Bilingual.pick(lang, "Search schemes", "திட்டங்களைத் தேடுங்கள்"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = Bilingual.pick(lang, "Search", "தேடு"),
                        tint = colors.textPrimary.copy(alpha = 0.72f),
                        modifier = Modifier.size(22.dp)
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = onOpenVoiceAssistant,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("schemes_search_mic")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = Bilingual.pick(lang, "Voice search", "குரல் தேடல்"),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                singleLine = true,
                shape = searchShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.card,
                    unfocusedContainerColor = colors.card,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (colors.isDark) 2.dp else 6.dp,
                        shape = searchShape,
                        ambientColor = colors.shadowColor,
                        spotColor = colors.shadowColor
                    )
                    .border(1.dp, colors.cardBorder, searchShape)
                    .testTag("schemes_search")
            )
        }

        // 3. Horizontally Scrollable Filter Pills with Fresh Lime Active State
        item(key = "schemes_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(SchemeFilters, key = { it.key }) { chip ->
                    val label = if (chip.key == "Eligible") {
                        "${Bilingual.pick(lang, chip.labelEn, chip.labelTa)} ($eligibleCount)"
                    } else {
                        Bilingual.pick(lang, chip.labelEn, chip.labelTa)
                    }
                    ThulirLimeFilterChip(
                        text = label,
                        selected = selectedFilter == chip.key,
                        onClick = { selectedFilter = chip.key },
                        testTag = "scheme_filter_${chip.key.lowercase()}"
                    )
                }
            }
        }

        // 4. Premium Forest-Green Organic Eligibility Banner with Thulir Buddy Sprout Mascot
        item(key = "schemes_eligibility_banner") {
            StaggeredEntrance(index = 0) {
                val waveShape = remember { OrganicWaveBandShape(topWaveDp = 10.dp, bottomWaveDp = 10.dp) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (colors.isDark) 4.dp else 12.dp,
                            shape = RoundedCornerShape(26.dp),
                            ambientColor = DeepGreen.copy(alpha = 0.35f),
                            spotColor = DeepGreen.copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(26.dp))
                        .clip(waveShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ForestGreen, Color(0xFF136038), DeepGreen)
                            )
                        )
                        .thulirPressScale(scaleDown = 0.985f, onClick = onStartEligibility)
                        .testTag("start_eligibility_card")
                ) {
                    // Subtle organic highlight sheen behind mascot
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(164.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(FreshLime.copy(alpha = 0.24f), Color.Transparent)
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 10.dp, top = 20.dp, bottom = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "Check eligibility", "தகுதியைச் சரிபார்க்கவும்"),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CanvasWhite
                            )
                            Text(
                                text = if (eligibilityInput.completed) {
                                    "${localizedDistrict(eligibilityInput.district, lang)} · ${localizedCrop(eligibilityInput.crop, lang)} · " +
                                        Bilingual.pick(lang, "$eligibleCount matches", "$eligibleCount பொருத்தம்")
                                } else {
                                    Bilingual.pick(lang, "4 quick questions", "4 எளிய கேள்விகள்")
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = CanvasWhite.copy(alpha = 0.90f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = CircleShape,
                                color = FreshLime,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 42.dp)
                                    .clip(CircleShape)
                                    .thulirPressScale(onClick = onStartEligibility)
                                    .testTag("eligibility_banner_start_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (eligibilityInput.completed) {
                                            Bilingual.pick(lang, "Update", "மாற்று")
                                        } else {
                                            Bilingual.pick(lang, "Start", "தொடங்கு")
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextCharcoal
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = TextCharcoal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(6.dp))

                        ThulirBuddyMascot(
                            holdingChecklist = true,
                            modifier = Modifier.size(width = 128.dp, height = 132.dp)
                        )
                    }
                }
            }
        }

        // 5. Scheme Cards List (or Empty Filter State)
        if (schemes.isEmpty()) {
            item(key = "schemes_empty") {
                ThulirElevatedCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = Bilingual.pick(lang, "No matching schemes", "பொருத்தமான திட்டங்கள் இல்லை"),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "Try clearing filters or updating your eligibility answers.",
                                "வடிகட்டிகளை நீக்கிவிட்டு மீண்டும் முயற்சிக்கவும்."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        ThulirOutlinedPillButton(
                            text = Bilingual.pick(lang, "Show all schemes", "அனைத்து திட்டங்களையும் காட்டு"),
                            onClick = {
                                search = ""
                                selectedFilter = "All"
                            },
                            testTag = "schemes_reset_filters"
                        )
                    }
                }
            }
        } else {
            itemsIndexed(schemes, key = { _, item -> item.id }) { index, scheme ->
                val match = SeedCatalog.evaluateEligibility(scheme, eligibilityInput)
                StaggeredEntrance(index = index + 1) {
                    SchemeListCard(
                        scheme = scheme,
                        match = match,
                        onClick = { onOpenSchemeDetail(scheme.id) },
                        onApplyDirect = { openOfficialPortal(context, scheme.applyUrl, lang) }
                    )
                }
            }
        }

        // 6. PIB Central Programmes Discovery Inventory (26 TN-applicable topics · Source R5)
        item(key = "pib_discovery_header") {
            Spacer(Modifier.height(6.dp))
            ThulirElevatedCard(
                cornerRadius = 24.dp,
                elevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pib_discovery_section")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "Central programmes (${filteredPibTopics.size} TN topics)",
                                "மத்திய திட்டப் பட்டியல் (${filteredPibTopics.size} தமிழ்நாடு)"
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = colors.selectedCard,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { openOfficialPortal(context, MandiFieldData.sourceUrl("R5"), lang) }
                                .testTag("pib_source_r5_link")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Source R5",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Open PIB source",
                                    tint = colors.forest,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = Bilingual.pick(
                            lang,
                            "PIB inventory (17 Dec 2024): historical programme names for discovery, not open grants. Verify current state notice, district, crop & land rules. Regional North East organic programme is excluded from Tamil Nadu matches.",
                            "PIB பட்டியல் (17 டிச 2024): தகவல் தேடலுக்கான திட்டப் பெயர்கள் மட்டுமே; திறந்த மானியங்கள் அல்ல. மாநில அறிவிப்பை உள்ளூரில் சரிபார்க்கவும். வடகிழக்கு பிராந்திய திட்டம் விலக்கப்பட்டுள்ளது."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    filteredPibTopics.forEachIndexed { idx, topic ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.key,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = Bilingual.pick(lang, topic.topicEn, topic.topicTa),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                if (topic.noteEn.isNotBlank()) {
                                    Text(
                                        text = Bilingual.pick(lang, topic.noteEn, topic.noteTa),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.harvestText
                                    )
                                }
                            }
                            Surface(shape = CircleShape, color = colors.warmSurface) {
                                Text(
                                    text = Bilingual.pick(lang, "Verify", "சரிபார்"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (idx < filteredPibTopics.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(colors.cardBorder.copy(alpha = 0.65f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SchemeListCard(
    scheme: GovernmentScheme,
    match: EligibilityMatch,
    onClick: () -> Unit,
    onApplyDirect: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val deadlineAccent = if (colors.isDark) HarvestYellow else Color(0xFFD97706)

    ThulirElevatedCard(
        onClick = onClick,
        cornerRadius = 24.dp,
        elevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scheme_card_${scheme.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Bold Title, Classification + Deadline, Eligibility Status, Direct Apply shortcut
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = Bilingual.pick(lang, scheme.titleEn, scheme.titleTa),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = colors.textSecondary, fontWeight = FontWeight.Medium)) {
                            append("${localizedSchemeLevel(scheme.level, lang)} · ")
                        }
                        withStyle(SpanStyle(color = deadlineAccent, fontWeight = FontWeight.Bold)) {
                            append(Bilingual.pick(lang, scheme.noticeStatusEn, scheme.noticeStatusTa))
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Honest discovery topic status (no fake personal approval)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (match == EligibilityMatch.ELIGIBLE) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colors.forest,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = Bilingual.pick(lang, "Topic match · Verify locally", "தலைப்பு பொருத்தம் · சரிபார்"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.forest,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = Bilingual.pick(lang, "Check local notice", "அறிவிப்பு பார்"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Subsidy micro-summary + direct official portal Apply link
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.selectedCard,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 34.dp)
                            .clip(CircleShape)
                            .thulirPressScale(onClick = onApplyDirect)
                            .testTag("scheme_apply_card_${scheme.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "Apply", "விண்ணப்பி"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.forest
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = Bilingual.pick(lang, "Apply on official portal", "அரசு தளத்தில் விண்ணப்பி"),
                                tint = colors.forest,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Text(
                        text = Bilingual.pick(lang, scheme.subsidyHighlightEn, scheme.subsidyHighlightTa),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Right: Prominent realistic agricultural photograph matching Reference 1 Screen 2
            SchemePhotoThumbnail(
                schemeId = scheme.id,
                imageKey = scheme.imageKey,
                contentDescription = Bilingual.pick(lang, scheme.titleEn, scheme.titleTa),
                modifier = Modifier
                    .size(width = 124.dp, height = 104.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
        }
    }
}
