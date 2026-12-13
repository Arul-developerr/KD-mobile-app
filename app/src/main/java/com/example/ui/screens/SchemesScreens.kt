package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Bilingual
import com.example.data.EligibilityInput
import com.example.data.EligibilityMatch
import com.example.data.GovernmentScheme
import com.example.data.SchemeProgress
import com.example.data.SeedCatalog
import com.example.ui.components.DeadlinePill
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirSearchBar
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal

// --- 10 Schemes Hub ---
@Composable
fun SchemesHubScreen(
    eligibilityInput: EligibilityInput,
    onOpenSaved: () -> Unit,
    onStartEligibility: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenVoiceAssistant: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var search by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Central", "State", "Crop", "Subsidy", "Insurance")

    val schemes = remember(search, selectedFilter, eligibilityInput) {
        SeedCatalog.schemes
            .filter { s ->
                val matchesSearch = search.isBlank() ||
                    s.titleEn.contains(search, true) ||
                    s.titleTa.contains(search, true) ||
                    s.shortBenefitEn.contains(search, true)
                val matchesFilter = when (selectedFilter) {
                    "All" -> true
                    "Central", "State" -> s.level.equals(selectedFilter, true)
                    else -> s.category.equals(selectedFilter, true)
                }
                matchesSearch && matchesFilter
            }
            .sortedBy { it.daysLeft }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    Bilingual.tabSchemes(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSaved)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("schemes_saved_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.BookmarkBorder, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(Bilingual.saved(lang), style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                }
            }
        }

        item {
            ThulirSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = Bilingual.pick(lang, "Search schemes", "திட்டங்களைத் தேடுங்கள்"),
                onMicClick = onOpenVoiceAssistant,
                testTag = "schemes_search"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { chip ->
                    ThulirBadgeChip(
                        text = chip,
                        selected = selectedFilter == chip,
                        onClick = { selectedFilter = chip }
                    )
                }
            }
        }

        // Check Eligibility Hero Card matching Sheet 10
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onStartEligibility)
                    .testTag("start_eligibility_card")
            ) {
                PhotoAsset(
                    imageKey = "farm_banner",
                    contentDescription = "Check eligibility",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xF0153A26),
                                0.65f to Color(0xCC1B4930),
                                1.0f to Color(0x55153A26)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        Bilingual.pick(lang, "Check eligibility", "தகுதியைச் சரிபார்க்கவும்"),
                        style = MaterialTheme.typography.titleMedium,
                        color = CanvasWhite
                    )
                    Text(
                        if (eligibilityInput.completed) {
                            "${eligibilityInput.district} · ${eligibilityInput.crop} · ${eligibilityInput.landBracket}"
                        } else {
                            Bilingual.pick(lang, "Four quick questions", "நான்கு எளிய கேள்விகள்")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CanvasWhite.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = LimeAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            Bilingual.pick(lang, "Start check", "சரிபார்ப்பைத் தொடங்கு"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = LimeAccent
                        )
                    }
                }
            }
        }

        items(schemes, key = { it.id }) { scheme ->
            val match = SeedCatalog.evaluateEligibility(scheme, eligibilityInput)
            SchemeListCard(
                scheme = scheme,
                match = match,
                onClick = { onOpenSchemeDetail(scheme.id) }
            )
        }
    }
}

@Composable
private fun SchemeListCard(
    scheme: GovernmentScheme,
    match: EligibilityMatch,
    onClick: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    ThulirCard(
        onClick = onClick,
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scheme_card_${scheme.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.warmSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AccountBalance, null, tint = colors.forest, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(scheme.level, style = MaterialTheme.typography.labelSmall, color = colors.textPrimary)
                }
                DeadlinePill("${scheme.daysLeft} days left")
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == "ta") scheme.titleTa else scheme.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (lang == "ta") scheme.shortBenefitTa else scheme.shortBenefitEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                Spacer(Modifier.width(12.dp))
                PhotoAsset(
                    imageKey = scheme.imageKey,
                    contentDescription = scheme.titleEn,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (match == EligibilityMatch.ELIGIBLE) {
                    VerifiedPill(Bilingual.pick(lang, "Eligible", "தகுதியுடையவர்"))
                } else {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.warmSurface)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, null, tint = colors.textSecondary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Check details", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = colors.forest, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        Bilingual.pick(lang, "View scheme", "திட்டத்தைப் பார்க்க"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest
                    )
                }
            }
        }
    }
}

// --- 11a–11d 4-Step Eligibility Wizard ---
@Composable
fun EligibilityWizardScreen(
    initialInput: EligibilityInput,
    onBack: () -> Unit,
    onComplete: (EligibilityInput) -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var step by remember { mutableIntStateOf(1) }
    var district by remember { mutableStateOf(initialInput.district) }
    var crop by remember { mutableStateOf(initialInput.crop) }
    var landBracket by remember { mutableStateOf(initialInput.landBracket) }
    var tenure by remember { mutableStateOf(initialInput.tenure) }

    val stepTitle = when (step) {
        1 -> Bilingual.pick(lang, "Where is your farm?", "உங்கள் பண்ணை எங்கே உள்ளது?")
        2 -> Bilingual.pick(lang, "Which crop is this for?", "இது எந்தப் பயிருக்கானது?")
        3 -> Bilingual.pick(lang, "How much land do you farm?", "எவ்வளவு நிலம் சாகுபடி செய்கிறீர்கள்?")
        else -> Bilingual.pick(lang, "How do you hold the land?", "நில உரிமை வகை என்ன?")
    }
    val stepSubtitle = when (step) {
        1 -> "We'll check state and district rules."
        2 -> "Choose the crop for this application."
        3 -> "Include all owned and leased plots."
        else -> "Some schemes require proof of tenancy."
    }
    val stepMeta = when (step) {
        1 -> Triple("Location", "splash_sunrise", Icons.Rounded.LocationOn)
        2 -> Triple("Crop", "paddy_field", Icons.Rounded.Eco)
        3 -> Triple("Land size", "farm_banner", Icons.Rounded.Straighten)
        else -> Triple("Tenure", "weather_hills", Icons.Rounded.Description)
    }
    val options = when (step) {
        1 -> listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Another district")
        2 -> listOf("Paddy", "Banana", "Sugarcane", "Other crop")
        3 -> listOf("Under 1 acre", "1 to 2.5 acres", "Over 2.5 to 5 acres", "More than 5 acres")
        else -> listOf("I own it", "I lease it", "Both owned and leased", "Other arrangement")
    }
    val selectedOption = when (step) {
        1 -> district
        2 -> crop
        3 -> landBracket
        else -> tenure
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Eligibility check", "தகுதி சரிபார்ப்பு"),
            onBack = { if (step > 1) step-- else onBack() },
            listenText = "Step $step of 4. $stepTitle $stepSubtitle"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("STEP $step OF 4", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Text("${step * 25}%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { step * 0.25f },
                color = colors.forest,
                trackColor = colors.cardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(18.dp))

            // Illustrated header card matching Sheet 11a-11d
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                PhotoAsset(stepMeta.second, contentDescription = stepMeta.first, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xE0143A26),
                                0.65f to Color(0x88143A26),
                                1.0f to Color(0x22000000)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(stepMeta.third, null, tint = LimeAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stepMeta.first, style = MaterialTheme.typography.labelLarge, color = CanvasWhite)
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(stepTitle, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(stepSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            Spacer(Modifier.height(16.dp))

            options.forEach { option ->
                val isSelected = selectedOption == option
                ThulirCard(
                    selected = isSelected,
                    onClick = {
                        when (step) {
                            1 -> district = option
                            2 -> crop = option
                            3 -> landBracket = option
                            else -> tenure = option
                        }
                    },
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("elig_option_${option.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            option,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) colors.forest else colors.cardBorder
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            ThulirPrimaryPillButton(
                text = if (step < 4) Bilingual.continueText(lang) else Bilingual.pick(lang, "See matching schemes", "பொருத்தமான திட்டங்களைப் பார்க்க"),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = {
                    if (step < 4) step++ else onComplete(
                        EligibilityInput(district, crop, landBracket, tenure, completed = true)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "eligibility_next_button"
            )
        }
    }
}

// --- 12 Scheme Detail ---
@Composable
fun SchemeDetailScreen(
    schemeId: String,
    progress: SchemeProgress?,
    saved: Boolean,
    onToggleDoc: (String) -> Unit,
    onToggleReminder: () -> Unit,
    onToggleSave: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val scheme = SeedCatalog.schemes.firstOrNull { it.id == schemeId } ?: SeedCatalog.schemes.first()
    val checkedDocs = progress?.checkedDocs ?: if (scheme.id == "paddy_seed_support") {
        listOf("Identity proof", "Land record")
    } else emptyList()
    val reminderSet = progress?.reminderSet ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Scheme details", "திட்ட விவரங்கள்"),
            onBack = onBack,
            listenText = "${if (lang == "ta") scheme.titleTa else scheme.titleEn}. ${if (lang == "ta") scheme.fullBenefitTa else scheme.fullBenefitEn}. ${if (lang == "ta") scheme.howToApplyTa else scheme.howToApplyEn}"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner matching Sheet 12
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                PhotoAsset(scheme.imageKey, contentDescription = scheme.titleEn, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xEB153A26),
                                0.65f to Color(0xBB18402A),
                                1.0f to Color(0x33153A26)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(shape = CircleShape, color = LimeAccent) {
                        Text(
                            text = "${scheme.daysLeft} days left",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextCharcoal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            if (lang == "ta") scheme.titleTa else scheme.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = CanvasWhite
                        )
                        Text(
                            "${scheme.level} scheme · Tamil Nadu",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CanvasWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Benefit & Eligibility Card
            ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Benefit", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (lang == "ta") scheme.fullBenefitTa else scheme.fullBenefitEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Eligibility", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        VerifiedPill("Profile match")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your district, crop and land size match. The agriculture department confirms final eligibility.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            // Interactive Documents Checklist Card
            ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Documents", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Text(
                            "${checkedDocs.size} / ${scheme.requiredDocs.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.forest
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { checkedDocs.size.toFloat() / scheme.requiredDocs.size.coerceAtLeast(1) },
                        color = colors.forest,
                        trackColor = colors.cardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(10.dp))
                    scheme.requiredDocs.forEach { doc ->
                        val checked = doc in checkedDocs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleDoc(doc) }
                                .padding(vertical = 8.dp)
                                .testTag("doc_check_${doc.lowercase().replace(" ", "_")}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (checked) colors.forest else colors.textSecondary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(doc, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                        }
                    }
                }
            }

            // How to Apply
            ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("How to apply", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (lang == "ta") scheme.howToApplyTa else scheme.howToApplyEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Bottom Save & Remind Me Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThulirOutlinedPillButton(
                text = if (saved) Bilingual.saved(lang) else Bilingual.save(lang),
                icon = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                onClick = onToggleSave,
                modifier = Modifier.weight(1f),
                testTag = "scheme_save_button"
            )
            ThulirPrimaryPillButton(
                text = if (reminderSet) "Reminder on" else "Remind me",
                icon = if (reminderSet) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                onClick = onToggleReminder,
                modifier = Modifier.weight(1f),
                testTag = "scheme_remind_button"
            )
        }
    }
}
