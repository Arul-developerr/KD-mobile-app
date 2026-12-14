package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.EligibilityInput
import com.example.data.EligibilityMatch
import com.example.data.SchemeProgress
import com.example.data.SeedCatalog
import com.example.ui.components.HarvestDeadlineBadge
import com.example.ui.components.OrganicWaveBandShape
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.components.rememberReducedMotion
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors

// --- 11a–11d 4-Step Eligibility Wizard (Aligned with Thulir Redesign) ---
@Composable
fun EligibilityWizardScreen(
    initialInput: EligibilityInput,
    onBack: () -> Unit,
    onComplete: (EligibilityInput) -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val reducedMotion = rememberReducedMotion()
    var step by remember { mutableIntStateOf(1) }
    var district by remember { mutableStateOf(initialInput.district) }
    var crop by remember { mutableStateOf(initialInput.crop) }
    var landBracket by remember { mutableStateOf(initialInput.landBracket) }
    var tenure by remember { mutableStateOf(initialInput.tenure) }

    BackHandler {
        if (step > 1) step-- else onBack()
    }

    val draftInput = remember(district, crop, landBracket, tenure) {
        EligibilityInput(district, crop, landBracket, tenure, completed = true)
    }
    val liveMatches = remember(draftInput) {
        SeedCatalog.schemes.count {
            SeedCatalog.evaluateEligibility(it, draftInput) == EligibilityMatch.ELIGIBLE
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = step * 0.25f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "elig_progress"
    )

    val stepTitle = when (step) {
        1 -> Bilingual.pick(lang, "Where is your farm?", "உங்கள் பண்ணை எங்கே உள்ளது?")
        2 -> Bilingual.pick(lang, "Which crop is this for?", "இது எந்தப் பயிருக்கானது?")
        3 -> Bilingual.pick(lang, "How much land do you farm?", "எவ்வளவு நிலம் சாகுபடி செய்கிறீர்கள்?")
        else -> Bilingual.pick(lang, "How do you hold the land?", "நில உரிமை வகை என்ன?")
    }
    val stepSubtitle = when (step) {
        1 -> Bilingual.pick(lang, "We'll check state and district rules.", "மாநில மற்றும் மாவட்ட விதிகளைச் சரிபார்ப்போம்.")
        2 -> Bilingual.pick(lang, "Choose the crop for this application.", "இந்த விண்ணப்பத்திற்கான பயிரைத் தேர்ந்தெடுக்கவும்.")
        3 -> Bilingual.pick(lang, "Include all owned and leased plots.", "சொந்த மற்றும் குத்தகை நிலங்கள் அனைத்தையும் சேர்க்கவும்.")
        else -> Bilingual.pick(lang, "Some schemes require proof of tenancy.", "சில திட்டங்களுக்கு குத்தகைச் சான்று தேவைப்படும்.")
    }
    val stepMeta = when (step) {
        1 -> Triple(Bilingual.pick(lang, "Location", "இடம்"), "pmfby_crop_insurance", Icons.Outlined.LocationOn)
        2 -> Triple(Bilingual.pick(lang, "Crop", "பயிர்"), "micro_irrigation_support", Icons.Outlined.Eco)
        3 -> Triple(Bilingual.pick(lang, "Land size", "நில அளவு"), "smam_farm_machinery", Icons.Outlined.Straighten)
        else -> Triple(Bilingual.pick(lang, "Tenure", "நில உரிமை"), "integrated_horticulture", Icons.Outlined.Description)
    }
    val options = when (step) {
        1 -> listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Another district")
        2 -> listOf("Paddy", "Banana", "Vegetables", "Sugarcane", "Other crop")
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
            listenText = Bilingual.pick(
                lang,
                "Step $step of 4. $stepTitle $stepSubtitle",
                "படி $step, மொத்தம் 4. $stepTitle $stepSubtitle"
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Bilingual.pick(lang, "STEP $step OF 4", "படி $step / 4"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textSecondary
                )
                Surface(shape = CircleShape, color = colors.selectedCard) {
                    Text(
                        text = Bilingual.pick(lang, "$liveMatches matching", "$liveMatches திட்டங்கள்"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colors.cardBorder.copy(alpha = 0.7f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0.1f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(ForestGreen, FreshLime)))
                )
            }
            Spacer(Modifier.height(18.dp))

            // Organic illustrated header card
            val waveShape = remember { OrganicWaveBandShape(topWaveDp = 10.dp, bottomWaveDp = 12.dp) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clip(waveShape)
            ) {
                SchemePhotoThumbnail(
                    schemeId = stepMeta.second,
                    imageKey = "paddy_field",
                    contentDescription = stepMeta.first,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to DeepGreen.copy(alpha = 0.88f),
                                0.65f to DeepGreen.copy(alpha = 0.56f),
                                1.0f to Color.Transparent
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(stepMeta.third, null, tint = FreshLime, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stepMeta.first,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CanvasWhite
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                stepTitle,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(stepSubtitle, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
            Spacer(Modifier.height(16.dp))

            options.forEach { option ->
                val isSelected = selectedOption == option
                val displayLabel = when (step) {
                    1 -> localizedDistrict(option, lang)
                    2 -> localizedCrop(option, lang)
                    3 -> localizedLandBracket(option, lang)
                    else -> localizedTenure(option, lang)
                }
                ThulirElevatedCard(
                    selected = isSelected,
                    onClick = {
                        when (step) {
                            1 -> district = option
                            2 -> crop = option
                            3 -> landBracket = option
                            else -> tenure = option
                        }
                    },
                    cornerRadius = 20.dp,
                    elevation = if (isSelected) 2.dp else 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("elig_option_${option.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 58.dp)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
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
                text = if (step < 4) {
                    Bilingual.continueText(lang)
                } else {
                    Bilingual.pick(
                        lang,
                        "See $liveMatches matching schemes",
                        "$liveMatches பொருத்தமான திட்டங்களைப் பார்க்க"
                    )
                },
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = {
                    if (step < 4) step++ else onComplete(draftInput)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "eligibility_next_button"
            )
        }
    }
}

// --- 12 Scheme Detail (Aligned with Thulir Redesign) ---
@Composable
fun SchemeDetailScreen(
    schemeId: String,
    eligibilityInput: EligibilityInput,
    progress: SchemeProgress?,
    saved: Boolean,
    onToggleDoc: (String) -> Unit,
    onToggleReminder: () -> Unit,
    onToggleSave: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val scheme = SeedCatalog.schemes.firstOrNull { it.id == schemeId } ?: SeedCatalog.schemes.first()
    // Store readiness flags only; NEVER assume any document is pre-checked.
    val checkedDocs = progress?.checkedDocs ?: emptyList()
    val reminderSet = progress?.reminderSet ?: false
    val breakdown = remember(scheme, eligibilityInput) {
        evaluateRuleBreakdown(scheme, eligibilityInput)
    }
    val portalHost = remember(scheme.applyUrl) {
        runCatching { Uri.parse(scheme.applyUrl).host?.removePrefix("www.") ?: scheme.applyUrl }
            .getOrDefault(scheme.applyUrl)
    }
    val animatedDocProgress by animateFloatAsState(
        targetValue = checkedDocs.size.toFloat() / scheme.requiredDocs.size.coerceAtLeast(1),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 320, easing = FastOutSlowInEasing),
        label = "detail_doc_progress"
    )

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Scheme details", "திட்ட விவரங்கள்"),
            onBack = onBack,
            listenText = "${Bilingual.pick(lang, scheme.titleEn, scheme.titleTa)}. " +
                "${Bilingual.pick(lang, scheme.subsidyHighlightEn, scheme.subsidyHighlightTa)}. " +
                "${Bilingual.pick(lang, scheme.fullBenefitEn, scheme.fullBenefitTa)} " +
                Bilingual.pick(lang, scheme.howToApplyEn, scheme.howToApplyTa)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Organic Hero Banner
            StaggeredEntrance(index = 0) {
                val heroShape = remember { OrganicWaveBandShape(topWaveDp = 12.dp, bottomWaveDp = 14.dp) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .clip(heroShape)
                ) {
                    SchemePhotoThumbnail(
                        schemeId = scheme.id,
                        imageKey = scheme.imageKey,
                        contentDescription = Bilingual.pick(lang, scheme.titleEn, scheme.titleTa),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to DeepGreen.copy(alpha = 0.92f),
                                    0.65f to DeepGreen.copy(alpha = 0.72f),
                                    1.0f to DeepGreen.copy(alpha = 0.22f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HarvestDeadlineBadge(
                                Bilingual.pick(lang, scheme.noticeStatusEn, scheme.noticeStatusTa)
                            )
                            Surface(shape = CircleShape, color = CanvasWhite.copy(alpha = 0.20f)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Payments,
                                        contentDescription = null,
                                        tint = FreshLime,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = Bilingual.pick(lang, scheme.subsidyHighlightEn, scheme.subsidyHighlightTa),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CanvasWhite
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = Bilingual.pick(lang, scheme.titleEn, scheme.titleTa),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CanvasWhite
                            )
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "${scheme.level} scheme · Tamil Nadu",
                                    "${localizedSchemeLevel(scheme.level, lang)} திட்டம் · தமிழ்நாடு"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CanvasWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Benefit & Dynamic Eligibility Breakdown Card
            StaggeredEntrance(index = 1) {
                ThulirElevatedCard(cornerRadius = 24.dp, elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = Bilingual.pick(lang, "Benefit", "பயன்"),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = Bilingual.pick(lang, scheme.fullBenefitEn, scheme.fullBenefitTa),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Bilingual.pick(lang, "Eligibility", "தகுதி"),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            if (breakdown.allMatched) {
                                VerifiedPill(Bilingual.pick(lang, "Topic match", "தலைப்பு பொருத்தம்"))
                            } else {
                                Surface(shape = CircleShape, color = colors.harvestSoft) {
                                    Text(
                                        text = Bilingual.pick(lang, "Check local notice", "அறிவிப்பு சரிபார்"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.harvestText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EligibilityRuleChip(
                                label = Bilingual.pick(lang, "District", "மாவட்டம்"),
                                value = localizedDistrict(eligibilityInput.district, lang),
                                matched = breakdown.districtOk,
                                modifier = Modifier.weight(1f)
                            )
                            EligibilityRuleChip(
                                label = Bilingual.pick(lang, "Crop", "பயிர்"),
                                value = localizedCrop(eligibilityInput.crop, lang),
                                matched = breakdown.cropOk,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EligibilityRuleChip(
                                label = Bilingual.pick(lang, "Land size", "நில அளவு"),
                                value = localizedLandBracket(eligibilityInput.landBracket, lang),
                                matched = breakdown.landOk,
                                modifier = Modifier.weight(1f)
                            )
                            EligibilityRuleChip(
                                label = Bilingual.pick(lang, "Tenure", "நில உரிமை"),
                                value = localizedTenure(eligibilityInput.tenure, lang),
                                matched = breakdown.tenureOk,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        val caveatText = if (lang == "ta") scheme.caveatTa else scheme.caveatEn
                        if (!caveatText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.harvestSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = caveatText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.harvestText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "Discovery match only — confirm current notice, open window, unit costs, and exact documents with the local agriculture or horticulture office.",
                                "இது தகவல் பொருத்தம் மட்டுமே — தற்போதைய அறிவிப்பு, விண்ணப்ப நிலை மற்றும் ஆவணங்களை உள்ளூர் வேளாண்/தோட்டக்கலை அலுவலகத்தில் உறுதிப்படுத்தவும்."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Interactive Bilingual Documents Checklist Card
            StaggeredEntrance(index = 2) {
                ThulirElevatedCard(cornerRadius = 24.dp, elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Bilingual.pick(lang, "Documents checklist", "ஆவண சரிபார்ப்புப் பட்டியல்"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "Readiness flags only (no uploads) · Confirm exact list locally",
                                        "தயார் நிலை குறிப்பு மட்டுமே · உள்ளூர் பட்டியலை உறுதிப்படுத்தவும்"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = "${checkedDocs.size} / ${scheme.requiredDocs.size}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.forest
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(colors.cardBorder.copy(alpha = 0.65f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedDocProgress.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(ForestGreen, FreshLime)))
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        scheme.requiredDocs.forEachIndexed { index, docKey ->
                            val checked = docKey in checkedDocs
                            val displayDoc = if (lang == "ta") {
                                scheme.requiredDocsTa.getOrElse(index) { docKey }
                            } else {
                                docKey
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleDoc(docKey) }
                                    .padding(vertical = 8.dp)
                                    .testTag("doc_check_${docKey.lowercase().replace(" ", "_")}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (checked) colors.forest else colors.textSecondary
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = displayDoc,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // How to Apply + Direct Official Portal Application Card
            StaggeredEntrance(index = 3) {
                ThulirElevatedCard(cornerRadius = 24.dp, elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = Bilingual.pick(lang, "How to apply", "விண்ணப்பிக்கும் முறை"),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = Bilingual.pick(lang, scheme.howToApplyEn, scheme.howToApplyTa),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )

                        Spacer(Modifier.height(16.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.warmSurface)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = colors.forest,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Bilingual.pick(lang, scheme.portalNameEn, scheme.portalNameTa),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Public,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "$portalHost · ${scheme.lastVerifiedLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }

                            ThulirPrimaryPillButton(
                                text = Bilingual.pick(lang, "Apply on official portal", "அரசு தளத்தில் விண்ணப்பி"),
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                onClick = { openOfficialPortal(context, scheme.applyUrl, lang) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "scheme_apply_official_button"
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .clip(CircleShape)
                                    .thulirPressScale { dialHelpline(context, scheme.helplineNumber, lang) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("scheme_helpline_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Call,
                                    contentDescription = Bilingual.pick(lang, "Call helpline", "உதவி எண்ணை அழைக்கவும்"),
                                    tint = colors.forest,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "Kisan Helpline · ${scheme.helplineNumber}",
                                        "விவசாயிகள் உதவி எண் · ${scheme.helplineNumber}"
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest
                                )
                            }
                        }
                    }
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
                icon = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                onClick = onToggleSave,
                modifier = Modifier.weight(1f),
                testTag = "scheme_save_button"
            )
            ThulirPrimaryPillButton(
                text = if (reminderSet) {
                    Bilingual.pick(lang, "Reminder on", "நினைவூட்டல் இயக்கில்")
                } else {
                    Bilingual.pick(lang, "Remind me", "நினைவூட்டு")
                },
                icon = if (reminderSet) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsNone,
                onClick = onToggleReminder,
                modifier = Modifier.weight(1f),
                testTag = "scheme_remind_button"
            )
        }
    }
}

@Composable
private fun EligibilityRuleChip(
    label: String,
    value: String,
    matched: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (matched) colors.selectedCard else colors.warmSurface)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (matched) Icons.Rounded.CheckCircle else Icons.Outlined.Info,
            contentDescription = null,
            tint = if (matched) colors.forest else colors.harvestText,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(7.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
