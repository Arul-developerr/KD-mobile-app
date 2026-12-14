package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.Bilingual
import com.example.data.UserProfile
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirLimePillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirSproutMark
import com.example.ui.components.ThulirTopBar
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.LocalTtsSpeaker
import com.example.ui.theme.TextCharcoal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- 01 Splash Screen ---
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1400)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE7F2DD), Color(0xFFF3F6E9), Color(0xFFF7F6F1))
                )
            )
    ) {
        PhotoAsset(
            imageKey = "splash_sunrise",
            contentDescription = "Farmer looking over sunlit Thanjavur paddy fields",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(410.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(410.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFFF3F6E9),
                        0.28f to Color(0x00F3F6E9),
                        1.0f to Color(0x22000000)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 136.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ThulirSproutMark(size = 86.dp, cornerRadius = 24.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Thulir",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = ForestGreen
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Learn. Buy. Grow. Sell.",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextCharcoal
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "விவசாயிகளின் துணை",
                style = MaterialTheme.typography.bodyMedium,
                color = TextCharcoal.copy(alpha = 0.72f)
            )
        }
    }
}

// --- 02 Language Selection Screen ---
@Composable
fun LanguageSelectionScreen(
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onContinue: () -> Unit
) {
    val colors = LocalThulirColors.current
    val speak = LocalTtsSpeaker.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        speak(
                            if (selectedLanguage == "ta") "உங்கள் மொழியைத் தேர்ந்தெடுக்கவும். தமிழ் அல்லது ஆங்கிலம்."
                            else "Choose your language. Tamil or English."
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("language_listen_top"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(Bilingual.listen(selectedLanguage), style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
            }
        }

        Spacer(Modifier.height(24.dp))
        ThulirSproutMark(size = 52.dp, cornerRadius = 15.dp)
        Spacer(Modifier.height(22.dp))

        Text(
            text = "Choose your language",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
            color = colors.textPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(28.dp))

        LanguageOptionCard(
            primary = "தமிழ்",
            secondary = "Tamil",
            selected = selectedLanguage == "ta",
            onClick = { onSelectLanguage("ta") },
            testTag = "lang_option_ta"
        )
        Spacer(Modifier.height(14.dp))
        LanguageOptionCard(
            primary = "English",
            secondary = "ஆங்கிலம்",
            selected = selectedLanguage == "en",
            onClick = { onSelectLanguage("en") },
            testTag = "lang_option_en"
        )

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { speak("தமிழ் மொழியில் துளிர் செயலியைப் பயன்படுத்தலாம்.") }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = colors.forest, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "மொழியைக் கேட்கத் தட்டவும்",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        Spacer(Modifier.weight(1f))

        ThulirPrimaryPillButton(
            text = if (selectedLanguage == "ta") "தொடரவும்" else "Continue",
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
            testTag = "language_continue_button"
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = Bilingual.pick(selectedLanguage, "Change anytime in Settings", "அமைப்புகளில் எப்போது வேண்டுமானாலும் மாற்றலாம்"),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LanguageOptionCard(
    primary: String,
    secondary: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalThulirColors.current
    ThulirCard(
        selected = selected,
        onClick = onClick,
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.lime else colors.warmSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Translate,
                    contentDescription = null,
                    tint = if (selected) TextCharcoal else colors.forest,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(primary, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Text(secondary, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) colors.forest else colors.cardBorder,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// --- 03a / 03b / 03c Welcome Carousel ---
@Composable
fun WelcomeCarouselScreen(onFinish: () -> Unit) {
    val lang = LocalLanguage.current
    val scope = rememberCoroutineScope()
    val pages = listOf(
        Triple(
            "welcome_schemes",
            Bilingual.pick(lang, "Find support\nfor your farm", "உங்கள் பண்ணைக்கான\nஅரசு திட்டங்கள்"),
            Bilingual.pick(lang, "Check matching schemes and get reminders before applications close.", "பொருத்தமான திட்டங்களைச் சரிபார்த்து காலக்கெடுவிற்கு முன் நினைவூட்டல் பெறுங்கள்.")
        ),
        Triple(
            "welcome_community",
            Bilingual.pick(lang, "Learn from\nother farmers", "அனுபவ விவசாயிகளிடம்\nகற்றுக்கொள்ளுங்கள்"),
            Bilingual.pick(lang, "Join a crop group, share photos and ask experienced growers for advice.", "பயிர் குழுவில் இணைந்து, படங்களைப் பகிர்ந்து வழிகாட்டிகளிடம் ஆலோசனை பெறுங்கள்.")
        ),
        Triple(
            "welcome_market",
            Bilingual.pick(lang, "Sell directly\nto buyers", "வாங்குபவர்களுக்கு\nநேரடியாக விற்கலாம்"),
            Bilingual.pick(lang, "List your harvest, compare local prices and speak to buyers yourself.", "உங்கள் விளைபொருளைப் பதிவிட்டு, கடை விலைகளை ஒப்பிட்டு நேரடியாகப் பேசுங்கள்.")
        )
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val (imgKey, title, desc) = pages[page]
            Box(modifier = Modifier.fillMaxSize()) {
                PhotoAsset(
                    imageKey = imgKey,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x33000000),
                                0.45f to Color(0x10000000),
                                0.72f to Color(0xCC112217),
                                1.0f to Color(0xF50B1810)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(pages.size) { i ->
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (i == page) 24.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (i == page) LimeAccent else CanvasWhite.copy(alpha = 0.45f))
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, lineHeight = 38.sp),
                        color = CanvasWhite
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CanvasWhite.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(24.dp))
                    ThulirLimePillButton(
                        text = if (page == pages.lastIndex) Bilingual.getStarted(lang) else Bilingual.continueText(lang),
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            if (page < pages.lastIndex) {
                                scope.launch { pagerState.animateScrollToPage(page + 1) }
                            } else {
                                onFinish()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "welcome_next_button"
                    )
                }
            }
        }

        // Top floating brand mark & Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThulirSproutMark(size = 38.dp, cornerRadius = 11.dp)
            Surface(
                shape = CircleShape,
                color = CanvasWhite.copy(alpha = 0.92f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onFinish)
                    .testTag("welcome_skip_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = ForestGreen, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(Bilingual.skip(lang), style = MaterialTheme.typography.labelMedium, color = TextCharcoal)
                }
            }
        }
    }
}

// --- 04 & 04R Branded Google Sign-In Screen ---
@Composable
fun AuthSignInScreen(
    returningAfterSignOut: Boolean,
    language: String,
    onToggleLanguage: () -> Unit,
    onBackToLanguage: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val colors = LocalThulirColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speak = LocalTtsSpeaker.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showHelpTip by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToLanguage, modifier = Modifier.testTag("signin_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleLanguage)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("signin_lang_toggle"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Translate, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (language == "ta") "English" else "தமிழ்",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ThulirSproutMark(size = 44.dp, cornerRadius = 13.dp)
            Spacer(Modifier.width(12.dp))
            Text("Thulir", style = MaterialTheme.typography.headlineMedium, color = colors.forest)
        }

        Spacer(Modifier.height(28.dp))
        Text(
            text = if (returningAfterSignOut) {
                Bilingual.pick(language, "Welcome back", "மீண்டும் வருக")
            } else {
                Bilingual.pick(language, "Sign in to Thulir", "துளிரில் உள்நுழைக")
            },
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
            color = colors.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (returningAfterSignOut) {
                Bilingual.pick(
                    language,
                    "You're signed out. Sign in with Google to access your synced farm records and offline cache.",
                    "நீங்கள் வெளியேறிவிட்டீர்கள். உங்கள் சேமித்த பண்ணை பதிவுகளை அணுக Google மூலம் உள்நுழையவும்."
                )
            } else {
                Bilingual.pick(
                    language,
                    "Use your Google account to sync schemes, listings, community chats, and season finances across devices.",
                    "திட்டங்கள், சந்தை பதிவுகள் மற்றும் பண்ணை கணக்குகளை பாதுகாப்பாக சேமிக்க Google கணக்கில் உள்நுழையவும்."
                )
            },
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(28.dp))

        // Interactive Google Sign-In CTA (Mandatory GetSignInWithGoogleOption)
        Surface(
            shape = CircleShape,
            color = ForestGreen,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(CircleShape)
                .clickable(enabled = !isLoading) {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                }
                .testTag("google_sign_in_button")
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = CanvasWhite,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CanvasWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", fontWeight = FontWeight.ExtraBold, color = ForestGreen, fontSize = 15.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    text = Bilingual.pick(language, "Sign in with Google", "Google மூலம் உள்நுழைக"),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                    color = CanvasWhite
                )
            }
        }

        if (errorMessage != null) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.errorSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.error,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Lock, null, tint = colors.forest, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = Bilingual.pick(
                    language,
                    "Your phone number stays private by default.",
                    "உங்கள் தொலைபேசி எண் இயல்பாகவே தனிப்பட்டதாக இருக்கும்."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { showHelpTip = !showHelpTip }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(Bilingual.pick(language, "Get help", "உதவி"), style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        speak(
                            if (language == "ta") "துளிரில் உள்நுழைய Google மூலம் உள்நுழைக பொத்தானைத் தட்டவும்."
                            else "Tap Sign in with Google to enter Thulir and sync your farm records."
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(Bilingual.listen(language), style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
            }
        }

        if (showHelpTip) {
            Spacer(Modifier.height(10.dp))
            ThulirCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = Bilingual.pick(
                        language,
                        "Select your Google account on this device. You can add your village, crops, and optional phone number in the next step.",
                        "இந்த சாதனத்தில் உள்ள உங்கள் Google கணக்கைத் தேர்ந்தெடுக்கவும். அடுத்த கட்டத்தில் உங்கள் கிராமம் மற்றும் பயிர்களைச் சேர்க்கலாம்."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))
        if (returningAfterSignOut) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable(onClick = onBackToLanguage)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    Bilingual.pick(language, "Back to language selection", "மொழித் தேர்வுக்குத் திரும்பு"),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.forest
                )
            }
        } else {
            Text(
                text = Bilingual.pick(language, "By continuing, you agree to our Terms & Privacy policy", "தொடர்வதன் மூலம் எங்கள் விதிமுறைகள் & தனியுரிமைக் கொள்கையை ஏற்கிறீர்கள்"),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
        }
    }
}

// --- 06 Choose a Role ---
@Composable
fun ChooseRoleScreen(
    initialRole: String,
    onBack: () -> Unit,
    onContinue: (String) -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var selectedRole by remember { mutableStateOf(initialRole) }

    val roles = listOf(
        Triple("FARMER", Bilingual.pick(lang, "Farmer", "விவசாயி"), Bilingual.pick(lang, "Grow crops, find support and sell produce.", "பயிர் சாகுபடி, அரசு திட்டம் மற்றும் நேரடி விற்பனை.")),
        Triple("BUYER", Bilingual.pick(lang, "Buyer / Trader", "வாங்குபவர் / வியாபாரி"), Bilingual.pick(lang, "Find local produce and contact farmers.", "உள்ளூர் விளைபொருட்களைக் கண்டறிந்து விவசாயிகளைத் தொடர்பு கொள்ளவும்.")),
        Triple("SHOP_OWNER", Bilingual.pick(lang, "Shop owner", "கடை உரிமையாளர்"), Bilingual.pick(lang, "Share stock and update your shop prices.", "விதை மற்றும் பூச்சிக்கொல்லி விலைகளைப் புதுப்பிக்கவும்."))
    )
    val roleIcons: Map<String, ImageVector> = mapOf(
        "FARMER" to Icons.Rounded.Eco,
        "BUYER" to Icons.Rounded.Handshake,
        "SHOP_OWNER" to Icons.Rounded.Storefront
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        ThulirTopBar(
            title = "",
            onBack = onBack,
            listenText = "How will you use Thulir? Choose Farmer, Buyer or Trader, or Shop owner."
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = Bilingual.pick(lang, "How will you use\nThulir?", "துளிரை எவ்வாறு\nபயன்படுத்துவீர்கள்?"),
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                color = colors.textPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = Bilingual.pick(lang, "Pick your main role to get started.", "தொடங்க உங்கள் முதன்மைப் பங்கைத் தேர்ந்தெடுக்கவும்."),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(22.dp))

            roles.forEach { (key, title, desc) ->
                val isSelected = selectedRole == key
                ThulirCard(
                    selected = isSelected,
                    onClick = { selectedRole = key },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("role_card_${key.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) colors.lime else colors.warmSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = roleIcons[key] ?: Icons.Rounded.Eco,
                                contentDescription = null,
                                tint = if (isSelected) TextCharcoal else colors.forest
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(desc, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                        Icon(
                            if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) colors.forest else colors.cardBorder
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            ThulirPrimaryPillButton(
                text = Bilingual.continueText(lang),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = { onContinue(selectedRole) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                testTag = "role_continue_button"
            )
        }
    }
}

// --- 07a & 07b Farmer Profile Setup (2 Steps) ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    initialProfile: UserProfile,
    selectedRole: String,
    onBack: () -> Unit,
    onFinish: (UserProfile) -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    var step by remember { mutableStateOf(1) }
    var fullName by remember { mutableStateOf(initialProfile.fullName) }
    var district by remember { mutableStateOf(initialProfile.district.ifBlank { "Thanjavur" }) }
    var village by remember { mutableStateOf(initialProfile.village.ifBlank { "Kandiyur" }) }
    var phone by remember { mutableStateOf(initialProfile.phoneNumber.orEmpty()) }
    var selectedCrops by remember { mutableStateOf(initialProfile.crops.ifEmpty { listOf("Paddy", "Banana") }) }
    var landAcres by remember { mutableDoubleStateOf(initialProfile.landSizeAcres.coerceAtLeast(0.5)) }
    var farmerCategory by remember { mutableStateOf(initialProfile.farmerCategory.ifBlank { "Marginal farmer" }) }

    var districtExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val districts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Tiruchirappalli", "Coimbatore")
    val cropOptions = listOf("Paddy", "Banana", "Sugarcane", "Coconut", "Vegetables")
    val categories = listOf("Marginal farmer", "Small farmer", "Medium farmer", "Tenant farmer")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
    ) {
        ThulirTopBar(
            title = Bilingual.pick(lang, "Farmer profile", "விவசாயி சுயவிவரம்"),
            onBack = { if (step == 2) step = 1 else onBack() },
            listenText = if (step == 1) "Step 1 of 2. Tell us your name, district, and village." else "Step 2 of 2. Choose the crops on your farm and land size."
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("STEP $step OF 2", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Text("${step * 50}%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { step * 0.5f },
                color = colors.forest,
                trackColor = colors.cardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(22.dp))

            if (step == 1) {
                Text(
                    Bilingual.pick(lang, "Tell us about yourself", "உங்களைப் பற்றி கூறுங்கள்"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    Bilingual.pick(lang, "Your village helps us find nearby markets and relevant schemes.", "உங்கள் கிராமம் அருகிலுள்ள சந்தைகள் மற்றும் திட்டங்களைக் கண்டறிய உதவும்."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(18.dp))

                Text("Full name", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    leadingIcon = { Icon(Icons.Rounded.Person, null, tint = colors.forest) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.card,
                        unfocusedContainerColor = colors.card,
                        focusedBorderColor = colors.forest,
                        unfocusedBorderColor = colors.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                Spacer(Modifier.height(14.dp))
                Text("District", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Spacer(Modifier.height(6.dp))
                Box {
                    ThulirCard(
                        onClick = { districtExpanded = true },
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocationOn, null, tint = colors.forest)
                            Spacer(Modifier.width(10.dp))
                            Text(district, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                    DropdownMenu(expanded = districtExpanded, onDismissRequest = { districtExpanded = false }) {
                        districts.forEach { d ->
                            DropdownMenuItem(text = { Text(d) }, onClick = {
                                district = d
                                districtExpanded = false
                            })
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("Village", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    leadingIcon = { Icon(Icons.Rounded.HomeWork, null, tint = colors.forest) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.card,
                        unfocusedContainerColor = colors.card,
                        focusedBorderColor = colors.forest,
                        unfocusedBorderColor = colors.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_village_input")
                )

                Spacer(Modifier.height(14.dp))
                Text("Mobile number (optional, private)", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    placeholder = { Text("+91 98421 00210") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, null, tint = colors.forest) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.card,
                        unfocusedContainerColor = colors.card,
                        focusedBorderColor = colors.forest,
                        unfocusedBorderColor = colors.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            district = "Thanjavur"
                            village = "Kandiyur"
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MyLocation, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use current location", style = MaterialTheme.typography.labelLarge, color = colors.forest)
                }

                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.harvestSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Shield, null, tint = colors.harvestText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Only your village is shown to other farmers.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.harvestText
                        )
                    }
                }
            } else {
                Text(
                    Bilingual.pick(lang, "What do you grow?", "என்ன பயிர் செய்கிறீர்கள்?"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    Bilingual.pick(lang, "Choose all the crops on your farm.", "உங்கள் பண்ணையில் உள்ள பயிர்களைத் தேர்ந்தெடுக்கவும்."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(16.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    cropOptions.forEach { crop ->
                        val active = crop in selectedCrops
                        ThulirBadgeChip(
                            text = crop,
                            selected = active,
                            onClick = {
                                selectedCrops = if (active && selectedCrops.size > 1) {
                                    selectedCrops - crop
                                } else if (!active) {
                                    selectedCrops + crop
                                } else selectedCrops
                            },
                            testTag = "crop_chip_${crop.lowercase()}"
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text("Land size", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Spacer(Modifier.height(8.dp))
                ThulirCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { if (landAcres > 0.5) landAcres -= 0.5 },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colors.warmSurface)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease acres", tint = colors.textPrimary)
                        }
                        Text(
                            text = if (landAcres % 1.0 == 0.0) "${landAcres.toInt()} acres" else "$landAcres acres",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        IconButton(
                            onClick = { if (landAcres < 50.0) landAcres += 0.5 },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colors.warmSurface)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase acres", tint = colors.textPrimary)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text("Farmer category", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Spacer(Modifier.height(8.dp))
                Box {
                    ThulirCard(
                        onClick = { categoryExpanded = true },
                        cornerRadius = 18.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Agriculture, null, tint = colors.forest)
                            Spacer(Modifier.width(10.dp))
                            Text(farmerCategory, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                    DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = {
                                farmerCategory = cat
                                categoryExpanded = false
                            })
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                // Live preview card matching Sheet 07b
                ThulirCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PhotoAsset(
                            imageKey = "paddy_field",
                            contentDescription = null,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = selectedCrops.joinToString(" & "),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "$village · $district",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            if (step == 1) {
                ThulirPrimaryPillButton(
                    text = Bilingual.continueText(lang),
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { step = 2 },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_step1_continue"
                )
            } else {
                ThulirPrimaryPillButton(
                    text = Bilingual.pick(lang, "Finish setup", "அமைப்பை முடிக்கவும்"),
                    icon = Icons.Rounded.Check,
                    onClick = {
                        onFinish(
                            initialProfile.copy(
                                fullName = fullName.trim().ifBlank { "Arulselvan R" },
                                role = selectedRole,
                                language = lang,
                                district = district,
                                village = village.trim().ifBlank { "Kandiyur" },
                                crops = selectedCrops,
                                landSizeAcres = landAcres,
                                farmerCategory = farmerCategory,
                                phoneNumber = phone.trim().ifBlank { null },
                                onboardingDone = true
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_finish_button"
                )
            }
        }
    }
}
