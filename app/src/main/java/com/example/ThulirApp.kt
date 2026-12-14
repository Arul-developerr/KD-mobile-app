package com.example

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.SystemIntent
import com.example.ai.TtsManager
import com.example.data.AppPreferences
import com.example.data.ListingDraft
import com.example.data.LocalAppSettings
import com.example.data.SeedCatalog
import com.example.data.ThulirRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.signOutGoogle
import com.example.ui.components.MainTab
import com.example.ui.components.ThulirBottomNavBar
import com.example.ui.components.ThulirNavigationRail
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthSignInScreen
import com.example.ui.screens.ChooseRoleScreen
import com.example.ui.screens.CommunityHubScreen
import com.example.ui.screens.ComparePricesScreen
import com.example.ui.screens.CreateListingWizardScreen
import com.example.ui.screens.CropCalendarScreen
import com.example.ui.screens.EligibilityWizardScreen
import com.example.ui.screens.FarmServicesScreen
import com.example.ui.screens.FarmerMentorsScreen
import com.example.ui.screens.FarmerProfileScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MessagesChatScreen
import com.example.ui.screens.MyListingsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineDataScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.QuestionDetailScreen
import com.example.ui.screens.SavedItemsScreen
import com.example.ui.screens.SchemeDetailScreen
import com.example.ui.screens.SchemesHubScreen
import com.example.ui.screens.SeasonFinancesScreen
import com.example.ui.screens.SellerReviewsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.buddy.BuddyLiveContext
import com.example.ui.screens.ShopDetailScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ThulirBuddyScreen
import com.example.ui.screens.WeatherAndMandiScreen
import com.example.ui.screens.WelcomeCarouselScreen
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.ThulirTheme
import com.example.viewmodel.ThulirViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class UnauthStage {
    SPLASH, LANGUAGE, WELCOME, SIGN_IN
}

private sealed interface AppRoute {
    data class TabRoot(val tab: MainTab, val marketCategory: String = "PRODUCE") : AppRoute
    data object Notifications : AppRoute
    data object EligibilityWizard : AppRoute
    data class SchemeDetail(val schemeId: String) : AppRoute
    data class QuestionDetail(val questionId: String) : AppRoute
    data object FarmerMentors : AppRoute
    data class MessagesChat(val chatId: String, val peerName: String, val peerRole: String) : AppRoute
    data object ComparePrices : AppRoute
    data class ShopDetail(val shopId: String) : AppRoute
    data class ListingDetail(val listingId: String) : AppRoute
    data class CreateListing(val draft: ListingDraft? = null) : AppRoute
    data object MyListings : AppRoute
    data object FarmServices : AppRoute
    data object WeatherAndMandi : AppRoute
    data object CropCalendar : AppRoute
    data object SavedItems : AppRoute
    data class SellerReviews(val sellerId: String, val sellerName: String) : AppRoute
    data object FarmerProfile : AppRoute
    data object Settings : AppRoute
    data object OfflineData : AppRoute
    data object AdminDashboard : AppRoute
    data object VoiceAssistant : AppRoute
    data object OnboardingTour : AppRoute
}

@Composable
fun ThulirApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    val appPreferences = remember { AppPreferences(appContext) }
    val loadedSettings by appPreferences.settingsFlow.collectAsStateWithLifecycle(initialValue = null)
    val settings = loadedSettings ?: LocalAppSettings()
    val credentialManager = remember { CredentialManager.create(context) }

    val ttsManager = remember { TtsManager(appContext) }
    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

    // Track Firebase Auth state reactively
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Attempt silent CredentialManager auto-sign-in only after the user has completed onboarding
    var autoSignInChecked by remember { mutableStateOf(false) }
    LaunchedEffect(loadedSettings?.hasCompletedIntro) {
        val persisted = loadedSettings ?: return@LaunchedEffect
        if (persisted.hasCompletedIntro && Firebase.auth.currentUser == null && !autoSignInChecked) {
            autoSignInChecked = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { /* stay on unauthenticated flow */ },
                scope = scope
            )
        }
    }

    // Keep system status bar icon contrast synced with light/dark theme
    val view = LocalView.current
    LaunchedEffect(settings.darkMode) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !settings.darkMode
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !settings.darkMode
    }

    ThulirTheme(
        darkTheme = settings.darkMode,
        language = settings.language,
        onSpeak = { text -> ttsManager.speak(text, settings.language) }
    ) {
        val readySettings = loadedSettings
        val user = currentUser
        if (readySettings == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color(0xFFFFF9ED))
            )
        } else if (user == null) {
            UnauthenticatedFlow(
                settings = readySettings,
                onSelectLanguage = { lang -> scope.launch { appPreferences.setLanguage(lang) } },
                onToggleLanguage = {
                    val next = if (readySettings.language == "ta") "en" else "ta"
                    scope.launch { appPreferences.setLanguage(next) }
                },
                onIntroCompleted = { scope.launch { appPreferences.setIntroDone(true) } },
                onStopSpeaking = { ttsManager.stop() },
                onSignedIn = {
                    scope.launch { appPreferences.setSignedOutOnce(false) }
                    currentUser = Firebase.auth.currentUser
                }
            )
        } else if (!readySettings.hasCompletedIntro) {
            // Show redesigned 3-slide onboarding once for upgraded sessions while preserving login
            WelcomeCarouselScreen(
                onFinish = {
                    ttsManager.stop()
                    scope.launch { appPreferences.setIntroDone(true) }
                },
                onBackToLanguage = {
                    ttsManager.stop()
                    scope.launch { appPreferences.setIntroDone(true) }
                },
                onStopSpeaking = { ttsManager.stop() }
            )
        } else {
            key(user.uid) {
                val vm: ThulirViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            ThulirViewModel(
                                context = appContext,
                                repository = ThulirRepository(appContext)
                            )
                        }
                    }
                )
                AuthenticatedThulirShell(
                    uid = user.uid,
                    viewModel = vm,
                    settings = readySettings,
                    appPreferences = appPreferences,
                    ttsManager = ttsManager,
                    onSignOut = {
                        ttsManager.stop()
                        scope.launch { appPreferences.setSignedOutOnce(true) }
                        signOutGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { currentUser = null }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun UnauthenticatedFlow(
    settings: LocalAppSettings,
    onSelectLanguage: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onIntroCompleted: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSignedIn: () -> Unit
) {
    var stage by remember {
        mutableStateOf(
            if (settings.hasCompletedIntro && settings.signedOutOnce) UnauthStage.SIGN_IN else UnauthStage.SPLASH
        )
    }

    when (stage) {
        UnauthStage.SPLASH -> {
            SplashScreen(
                onFinished = {
                    stage = when {
                        !settings.hasCompletedIntro -> UnauthStage.LANGUAGE
                        settings.signedOutOnce -> UnauthStage.SIGN_IN
                        else -> UnauthStage.SIGN_IN
                    }
                }
            )
        }

        UnauthStage.LANGUAGE -> {
            LanguageSelectionScreen(
                selectedLanguage = settings.language,
                onSelectLanguage = onSelectLanguage,
                onContinue = { stage = UnauthStage.WELCOME }
            )
        }

        UnauthStage.WELCOME -> {
            WelcomeCarouselScreen(
                onFinish = {
                    onStopSpeaking()
                    onIntroCompleted()
                    stage = UnauthStage.SIGN_IN
                },
                onBackToLanguage = {
                    onStopSpeaking()
                    stage = UnauthStage.LANGUAGE
                },
                onStopSpeaking = onStopSpeaking
            )
        }

        UnauthStage.SIGN_IN -> {
            AuthSignInScreen(
                returningAfterSignOut = settings.signedOutOnce,
                language = settings.language,
                onToggleLanguage = onToggleLanguage,
                onBackToLanguage = { stage = UnauthStage.LANGUAGE },
                onAuthSuccess = onSignedIn
            )
        }
    }
}

@Composable
private fun AuthenticatedThulirShell(
    uid: String,
    viewModel: ThulirViewModel,
    settings: LocalAppSettings,
    appPreferences: AppPreferences,
    ttsManager: TtsManager,
    onSignOut: () -> Unit
) {
    val colors = LocalThulirColors.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val profileLoadedFromCloud by viewModel.profileLoadedFromCloud.collectAsStateWithLifecycle()
    val publicListings by viewModel.publicListings.collectAsStateWithLifecycle()
    val demoListings by viewModel.demoListings.collectAsStateWithLifecycle()
    val demoMandiRecords by viewModel.demoMandiRecords.collectAsStateWithLifecycle()
    val myListings by viewModel.myListings.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val cropTasks by viewModel.cropTasks.collectAsStateWithLifecycle()
    val schemeProgressMap by viewModel.schemeProgressMap.collectAsStateWithLifecycle()
    val questions by viewModel.questions.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val eligibilityInput by viewModel.eligibilityInput.collectAsStateWithLifecycle()
    val isOffline by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val priceAlertEnabled by viewModel.priceAlertEnabled.collectAsStateWithLifecycle()
    val marketLoading by viewModel.marketLoading.collectAsStateWithLifecycle()
    val adminQueue by viewModel.adminQueue.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val voiceAiState by viewModel.voiceAiState.collectAsStateWithLifecycle()
    val voiceTranscript by viewModel.voiceTranscript.collectAsStateWithLifecycle()
    val buddyDraftText by viewModel.buddyDraftText.collectAsStateWithLifecycle()
    val pendingBuddyQuery by viewModel.pendingBuddyQuery.collectAsStateWithLifecycle()
    val voiceHistory by viewModel.voiceHistory.collectAsStateWithLifecycle()
    val buddySessions by viewModel.buddySessions.collectAsStateWithLifecycle()
    val activeBuddySessionId by viewModel.activeBuddySessionId.collectAsStateWithLifecycle()
    val liveWeather by viewModel.liveWeather.collectAsStateWithLifecycle()
    val isWeatherRefreshing by viewModel.isWeatherRefreshing.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    // First-time post-auth onboarding (06 Choose Role -> 07a-b Profile Setup)
    // Wait briefly for cloud profile snapshot so returning users jump directly to Home
    var waitedForProfile by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(350)
        waitedForProfile = true
    }

    var onboardingFinishedLocally by remember { mutableStateOf(false) }
    var setupStep by remember { mutableStateOf(0) } // 0 = Role, 1 = Profile
    var chosenRole by remember { mutableStateOf(profile.role) }

    val needsOnboarding = waitedForProfile && !profile.onboardingDone && !onboardingFinishedLocally && !profileLoadedFromCloud

    if (needsOnboarding) {
        if (setupStep == 0) {
            ChooseRoleScreen(
                initialRole = chosenRole,
                onBack = { onboardingFinishedLocally = true },
                onContinue = { role ->
                    chosenRole = role
                    setupStep = 1
                }
            )
        } else {
            BackHandler { setupStep = 0 }
            ProfileSetupScreen(
                initialProfile = profile,
                selectedRole = chosenRole,
                onBack = { setupStep = 0 },
                onFinish = { completed ->
                    viewModel.saveProfile(completed.copy(onboardingDone = true, language = settings.language)) {
                        onboardingFinishedLocally = true
                    }
                }
            )
        }
        return
    }

    // Main App Navigation Stack across all 9 Journeys
    val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.TabRoot(MainTab.HOME)) }
    val currentRoute = backStack.last()

    fun navigate(route: AppRoute) {
        backStack.add(route)
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun selectTab(tab: MainTab, marketCategory: String = "PRODUCE") {
        backStack.clear()
        backStack.add(AppRoute.TabRoot(tab, marketCategory))
    }

    val activeTab = when (currentRoute) {
        is AppRoute.TabRoot -> currentRoute.tab
        AppRoute.EligibilityWizard, is AppRoute.SchemeDetail -> MainTab.SCHEMES
        is AppRoute.ListingDetail, is AppRoute.CreateListing, AppRoute.MyListings -> MainTab.MARKET
        is AppRoute.QuestionDetail, AppRoute.FarmerMentors, is AppRoute.MessagesChat, AppRoute.ComparePrices, is AppRoute.ShopDetail -> MainTab.COMMUNITY
        AppRoute.FarmServices, AppRoute.WeatherAndMandi, AppRoute.CropCalendar, AppRoute.SavedItems, is AppRoute.SellerReviews, AppRoute.FarmerProfile -> MainTab.FARM
        else -> MainTab.HOME
    }

    val showNavigationChrome = currentRoute !is AppRoute.CreateListing &&
        currentRoute !is AppRoute.EligibilityWizard &&
        currentRoute !is AppRoute.VoiceAssistant &&
        currentRoute !is AppRoute.AdminDashboard &&
        currentRoute !is AppRoute.MessagesChat &&
        currentRoute !is AppRoute.OnboardingTour

    val bookmarkedListingIds = remember(bookmarks) {
        bookmarks.filter { it.itemType == "LISTING" }.map { it.targetId }.toSet()
    }
    val bookmarkedQuestionIds = remember(bookmarks) {
        bookmarks.filter { it.itemType == "QUESTION" }.map { it.targetId }.toSet()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        val isExpanded = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpanded && showNavigationChrome) {
                ThulirNavigationRail(
                    selectedTab = activeTab,
                    onSelectTab = { selectTab(it) }
                )
            }

            Scaffold(
                containerColor = colors.warmSurface,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(
                            bottom = if (!isExpanded && showNavigationChrome) 104.dp else 8.dp
                        )
                    )
                }
            ) { _ ->
                val dockReservePadding = if (!isExpanded && showNavigationChrome) 104.dp else 0.dp
                val usesFloatingOverlayScroll = currentRoute is AppRoute.TabRoot

                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = if (usesFloatingOverlayScroll) 0.dp else dockReservePadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = currentRoute,
                            transitionSpec = {
                                val enteringBuddy = targetState is AppRoute.VoiceAssistant
                                val exitingBuddy = initialState is AppRoute.VoiceAssistant
                                when {
                                    enteringBuddy -> {
                                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                            slideInVertically(tween(250, easing = FastOutSlowInEasing)) { it / 14 }) togetherWith
                                            fadeOut(tween(180))
                                    }
                                    exitingBuddy -> {
                                        fadeIn(tween(200)) togetherWith
                                            (fadeOut(tween(220, easing = FastOutSlowInEasing)) +
                                                slideOutVertically(tween(240, easing = FastOutSlowInEasing)) { it / 14 })
                                    }
                                    else -> fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                                }
                            },
                            label = "thulir_route_transition",
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 720.dp)
                                .fillMaxSize()
                        ) { route ->
                            when (route) {
                                is AppRoute.TabRoot -> {
                                    when (route.tab) {
                                        MainTab.HOME -> HomeDashboardScreen(
                                            profile = profile,
                                            schemeProgress = schemeProgressMap["micro_irrigation_support"],
                                            unreadCount = notifications.count { !it.read },
                                            isOffline = isOffline,
                                            isAdmin = viewModel.isAdminUser,
                                            onRetrySync = { viewModel.refreshConnectivity() },
                                            onOpenProfile = { navigate(AppRoute.FarmerProfile) },
                                            onOpenNotifications = { navigate(AppRoute.Notifications) },
                                            onOpenWeatherMandi = { navigate(AppRoute.WeatherAndMandi) },
                                            onOpenSchemeDetail = { id -> navigate(AppRoute.SchemeDetail(id)) },
                                            onOpenSchemesTab = { selectTab(MainTab.SCHEMES) },
                                            onOpenPriceCompare = { navigate(AppRoute.ComparePrices) },
                                            onOpenCreateListing = { navigate(AppRoute.CreateListing()) },
                                            onOpenMarketCategory = { cat -> selectTab(MainTab.MARKET, cat) },
                                            onOpenFarmServices = { navigate(AppRoute.FarmServices) },
                                            onOpenCropCalendar = { navigate(AppRoute.CropCalendar) },
                                            onOpenAdmin = { navigate(AppRoute.AdminDashboard) },
                                            onOpenVoiceAssistant = { navigate(AppRoute.VoiceAssistant) },
                                            eligibilityInput = eligibilityInput,
                                            cropTasks = cropTasks,
                                            liveWeather = liveWeather,
                                            isWeatherRefreshing = isWeatherRefreshing,
                                            onRefreshWeather = { viewModel.refreshLiveWeather(showFeedback = true) },
                                            bottomDockPadding = dockReservePadding
                                        )

                                    MainTab.SCHEMES -> SchemesHubScreen(
                                        eligibilityInput = eligibilityInput,
                                        onOpenSaved = { navigate(AppRoute.SavedItems) },
                                        onStartEligibility = { navigate(AppRoute.EligibilityWizard) },
                                        onOpenSchemeDetail = { id -> navigate(AppRoute.SchemeDetail(id)) },
                                        onOpenVoiceAssistant = { navigate(AppRoute.VoiceAssistant) },
                                        onToggleLanguage = {
                                            val next = if (settings.language == "ta") "en" else "ta"
                                            scope.launch { appPreferences.setLanguage(next) }
                                            viewModel.showToast(if (next == "ta") "மொழி: தமிழ்" else "Language: English")
                                        },
                                        bottomDockPadding = dockReservePadding
                                    )

                                    MainTab.MARKET -> MarketplaceScreen(
                                        listings = publicListings,
                                        demoListings = demoListings,
                                        mandiRecords = demoMandiRecords,
                                        initialCategory = route.marketCategory,
                                        isLoading = marketLoading,
                                        bookmarkedIds = bookmarkedListingIds,
                                        onTriggerRefresh = { viewModel.triggerMarketplaceRefresh() },
                                        onOpenListing = { id -> navigate(AppRoute.ListingDetail(id)) },
                                        onOpenCreateListing = { navigate(AppRoute.CreateListing()) },
                                        onOpenMyListings = { navigate(AppRoute.MyListings) },
                                        onOpenSaved = { navigate(AppRoute.SavedItems) },
                                        onOpenFarmServices = { navigate(AppRoute.FarmServices) },
                                        onToggleSave = { item ->
                                            val subtitle = buildString {
                                                append("${item.priceDisplay} · ${item.location}")
                                                if (item.isDemo) append(" · Demo")
                                            }
                                            viewModel.toggleBookmark("LISTING", item.id, item.displayTitle(settings.language), subtitle)
                                        },
                                        onOpenVoiceAssistant = { navigate(AppRoute.VoiceAssistant) },
                                        bottomDockPadding = dockReservePadding
                                    )

                                    MainTab.COMMUNITY -> CommunityHubScreen(
                                        questions = questions,
                                        bookmarkedIds = bookmarkedQuestionIds,
                                        onOpenMentors = { navigate(AppRoute.FarmerMentors) },
                                        onOpenQuestion = { id -> navigate(AppRoute.QuestionDetail(id)) },
                                        onToggleSaveQuestion = { q ->
                                            viewModel.toggleBookmark("QUESTION", q.id, q.question, "${q.authorName} · ${q.cropGroup}")
                                        },
                                        onAskQuestion = { group, text -> viewModel.postQuestion(group, text) },
                                        onOpenVoiceAssistant = { navigate(AppRoute.VoiceAssistant) },
                                        onOpenNotifications = { navigate(AppRoute.Notifications) },
                                        unreadCount = notifications.count { !it.read },
                                        bottomDockPadding = dockReservePadding
                                    )

                                    MainTab.FARM -> SeasonFinancesScreen(
                                        profile = profile,
                                        expenses = expenses,
                                        onAddExpense = { entry, onDone -> viewModel.addExpenseEntry(entry, onDone) },
                                        onOpenCropCalendar = { navigate(AppRoute.CropCalendar) },
                                        onOpenWeatherMandi = { navigate(AppRoute.WeatherAndMandi) },
                                        onOpenFarmServices = { navigate(AppRoute.FarmServices) },
                                        onOpenPriceCompare = { navigate(AppRoute.ComparePrices) },
                                        onOpenProfile = { navigate(AppRoute.FarmerProfile) },
                                        bottomDockPadding = dockReservePadding
                                    )
                                }
                            }

                            AppRoute.Notifications -> NotificationsScreen(
                                notifications = notifications,
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onBack = { popBack() },
                                onOpenSettings = { navigate(AppRoute.Settings) }
                            )

                            AppRoute.EligibilityWizard -> EligibilityWizardScreen(
                                initialInput = eligibilityInput,
                                onBack = { popBack() },
                                onComplete = { result ->
                                    viewModel.updateEligibility(result.copy(completed = true))
                                    val msg = if (settings.language == "ta") {
                                        "பொருத்தமான திட்டங்கள் புதுப்பிக்கப்பட்டன"
                                    } else {
                                        "Matched schemes updated for ${result.district}"
                                    }
                                    viewModel.showToast(msg)
                                    popBack()
                                }
                            )

                            is AppRoute.SchemeDetail -> {
                                val scheme = SeedCatalog.schemes.firstOrNull { it.id == route.schemeId } ?: SeedCatalog.schemes.first()
                                SchemeDetailScreen(
                                    schemeId = route.schemeId,
                                    eligibilityInput = eligibilityInput,
                                    progress = schemeProgressMap[route.schemeId],
                                    saved = viewModel.isBookmarked("SCHEME", route.schemeId),
                                    onToggleDoc = { doc -> viewModel.toggleSchemeDoc(route.schemeId, doc) },
                                    onToggleReminder = { viewModel.toggleSchemeReminder(route.schemeId) },
                                    onToggleSave = {
                                        viewModel.toggleBookmark("SCHEME", scheme.id, scheme.titleEn, scheme.shortBenefitEn)
                                    },
                                    onBack = { popBack() }
                                )
                            }

                            is AppRoute.QuestionDetail -> {
                                val question = questions.firstOrNull { it.id == route.questionId }
                                if (question == null) {
                                    LaunchedEffect(route.questionId) { popBack() }
                                } else {
                                    val answers by remember(route.questionId) {
                                        viewModel.observeAnswersFor(route.questionId)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())

                                    QuestionDetailScreen(
                                        question = question,
                                        answers = answers,
                                        saved = viewModel.isBookmarked("QUESTION", question.id),
                                        onToggleSave = {
                                            viewModel.toggleBookmark("QUESTION", question.id, question.question, "${question.authorName} · ${question.cropGroup}")
                                        },
                                        onPostAnswer = { text -> viewModel.postAnswer(question.id, text) },
                                        onBack = { popBack() }
                                    )
                                }
                            }

                            AppRoute.FarmerMentors -> FarmerMentorsScreen(
                                onOpenChat = { id, name, role -> navigate(AppRoute.MessagesChat(id, name, role)) },
                                onBack = { popBack() },
                                onOpenVoiceAssistant = { navigate(AppRoute.VoiceAssistant) }
                            )

                            is AppRoute.MessagesChat -> {
                                val cloudMsgs by remember(route.chatId) {
                                    viewModel.observeChat(route.chatId)
                                }.collectAsStateWithLifecycle(initialValue = emptyList())

                                MessagesChatScreen(
                                    peerName = route.peerName,
                                    peerRole = route.peerRole,
                                    cloudMessages = cloudMsgs,
                                    currentUserId = uid,
                                    onSendMessage = { text, type, duration ->
                                        viewModel.sendChat(route.chatId, route.peerName, route.peerRole, text, type, duration)
                                    },
                                    onBack = { popBack() }
                                )
                            }

                            AppRoute.ComparePrices -> ComparePricesScreen(
                                onOpenShop = { shopId -> navigate(AppRoute.ShopDetail(shopId)) },
                                onBack = { popBack() },
                                onOpenVoiceAssistant = { navigate(AppRoute.VoiceAssistant) }
                            )

                            is AppRoute.ShopDetail -> ShopDetailScreen(
                                shopId = route.shopId,
                                onOpenReviews = { sellerName -> navigate(AppRoute.SellerReviews(route.shopId, sellerName)) },
                                onReportWrongPrice = { shopId, shopName, reason ->
                                    viewModel.reportWrongPrice(shopId, shopName, reason)
                                },
                                onBack = { popBack() }
                            )

                            is AppRoute.ListingDetail -> {
                                val listing = publicListings.firstOrNull { it.id == route.listingId }
                                    ?: myListings.firstOrNull { it.id == route.listingId }
                                    ?: demoListings.firstOrNull { it.id == route.listingId }
                                if (listing == null) {
                                    LaunchedEffect(route.listingId) { popBack() }
                                } else {
                                    ListingDetailScreen(
                                        listing = listing,
                                        saved = viewModel.isBookmarked("LISTING", listing.id),
                                        onToggleSave = {
                                            val subtitle = buildString {
                                                append("${listing.priceDisplay} · ${listing.location}")
                                                if (listing.isDemo) append(" · Demo")
                                            }
                                            viewModel.toggleBookmark("LISTING", listing.id, listing.displayTitle(settings.language), subtitle)
                                        },
                                        onOpenSellerReviews = { sellerName ->
                                            if (!listing.isDemo) {
                                                navigate(AppRoute.SellerReviews(listing.sellerId, sellerName))
                                            }
                                        },
                                        onOpenChat = { id, name, role ->
                                            if (!listing.isDemo && listing.contactEnabled) {
                                                navigate(AppRoute.MessagesChat(id, name, role))
                                            }
                                        },
                                        onBack = { popBack() }
                                    )
                                }
                            }

                            is AppRoute.CreateListing -> CreateListingWizardScreen(
                                profile = profile,
                                initialDraft = route.draft,
                                onSaveDraft = { draft -> viewModel.saveDraft(draft) },
                                onPublish = { listing, draftId, onSuccess, onFailure ->
                                    viewModel.publishListing(listing, draftId, onSuccess, onFailure)
                                },
                                onOpenListing = { newId ->
                                    popBack()
                                    navigate(AppRoute.ListingDetail(newId))
                                },
                                onOpenMyListings = {
                                    popBack()
                                    navigate(AppRoute.MyListings)
                                },
                                onBack = { popBack() }
                            )

                            AppRoute.MyListings -> MyListingsScreen(
                                myListings = myListings,
                                drafts = drafts,
                                onNewListing = { navigate(AppRoute.CreateListing()) },
                                onResumeDraft = { draft -> navigate(AppRoute.CreateListing(draft)) },
                                onMarkSold = { id -> viewModel.markListingSold(id) },
                                onBack = { popBack() }
                            )

                            AppRoute.FarmServices -> FarmServicesScreen(
                                profile = profile,
                                onBack = { popBack() },
                                onOpenChat = { id, name, role -> navigate(AppRoute.MessagesChat(id, name, role)) },
                                onPostJobSubmitted = { msg -> viewModel.showToast(msg) },
                                equipmentListings = publicListings.filter { it.category == "EQUIPMENT" },
                                onOpenCreateListing = { navigate(AppRoute.CreateListing()) }
                            )

                            AppRoute.WeatherAndMandi -> WeatherAndMandiScreen(
                                profile = profile,
                                isOffline = isOffline,
                                lastSyncLabel = settings.lastSyncLabel,
                                priceAlertEnabled = priceAlertEnabled,
                                onBack = { popBack() },
                                onRetrySync = { viewModel.refreshConnectivity() },
                                onTogglePriceAlert = { viewModel.togglePriceAlert() },
                                onOpenOfflineData = { navigate(AppRoute.OfflineData) },
                                liveWeather = liveWeather,
                                isWeatherRefreshing = isWeatherRefreshing,
                                onRefreshWeather = { viewModel.refreshLiveWeather(showFeedback = true) }
                            )

                            AppRoute.CropCalendar -> CropCalendarScreen(
                                profile = profile,
                                tasks = cropTasks,
                                onBack = { popBack() },
                                onToggleTaskDone = { task -> viewModel.toggleCropTaskDone(task) },
                                onAddTask = { title, subtitle, date -> viewModel.addCropTask(title, subtitle, date) },
                                onRemindClick = { viewModel.showToast("Crop stage reminder scheduled") },
                                cropSowingPlan = settings.cropSowingPlan,
                                onSaveCropSowingPlan = { plan ->
                                    scope.launch { appPreferences.saveCropSowingPlan(plan) }
                                    viewModel.showToast(
                                        if (settings.language == "ta") "விதைப்புத் திட்டம் சேமிக்கப்பட்டது" else "Field sowing plan saved"
                                    )
                                }
                            )

                            AppRoute.SavedItems -> SavedItemsScreen(
                                bookmarks = bookmarks,
                                isOffline = isOffline,
                                onBack = { popBack() },
                                onRetrySync = { viewModel.refreshConnectivity() },
                                onOpenScheme = { id -> navigate(AppRoute.SchemeDetail(id)) },
                                onOpenListing = { id -> navigate(AppRoute.ListingDetail(id)) },
                                onOpenQuestion = { id -> navigate(AppRoute.QuestionDetail(id)) },
                                onExploreCommunity = { selectTab(MainTab.COMMUNITY) },
                                onOpenOfflineData = { navigate(AppRoute.OfflineData) }
                            )

                            is AppRoute.SellerReviews -> SellerReviewsScreen(
                                sellerId = route.sellerId,
                                sellerName = route.sellerName,
                                reviews = reviews,
                                onBack = { popBack() },
                                onPostReview = { stars, comment ->
                                    viewModel.postReview(route.sellerId, route.sellerName, "Marketplace transaction", stars, comment)
                                }
                            )

                            AppRoute.FarmerProfile -> FarmerProfileScreen(
                                profile = profile,
                                myListings = myListings,
                                isAdminUser = viewModel.isAdminUser,
                                onBack = { popBack() },
                                onOpenSettings = { navigate(AppRoute.Settings) },
                                onOpenSaved = { navigate(AppRoute.SavedItems) },
                                onOpenReviews = { navigate(AppRoute.SellerReviews(uid, profile.fullName.ifBlank { "My Reviews" })) },
                                onOpenMyListings = { navigate(AppRoute.MyListings) },
                                onOpenListing = { id -> navigate(AppRoute.ListingDetail(id)) },
                                onMarkSold = { id -> viewModel.markListingSold(id) },
                                onOpenAdmin = { navigate(AppRoute.AdminDashboard) },
                                cropTasks = cropTasks,
                                schemeProgressCount = schemeProgressMap.values.sumOf { it.checkedDocs.size }
                            )

                            AppRoute.Settings -> SettingsScreen(
                                settings = settings,
                                isAdminUser = viewModel.isAdminUser,
                                onBack = { popBack() },
                                onToggleLanguage = {
                                    val next = if (settings.language == "ta") "en" else "ta"
                                    scope.launch { appPreferences.setLanguage(next) }
                                    viewModel.showToast(if (next == "ta") "மொழி: தமிழ்" else "Language: English")
                                },
                                onToggleNotifications = { enabled ->
                                    scope.launch { appPreferences.setNotifications(enabled) }
                                },
                                onToggleDarkMode = { enabled ->
                                    scope.launch { appPreferences.setDarkMode(enabled) }
                                },
                                onOpenOfflineData = { navigate(AppRoute.OfflineData) },
                                onOpenOnboardingTour = { navigate(AppRoute.OnboardingTour) },
                                onOpenAdmin = { navigate(AppRoute.AdminDashboard) },
                                onReportProblem = { reason ->
                                    viewModel.reportWrongPrice("app_general", "Thulir App", reason)
                                },
                                onConfirmLogout = onSignOut
                            )

                            AppRoute.OnboardingTour -> WelcomeCarouselScreen(
                                onFinish = {
                                    ttsManager.stop()
                                    popBack()
                                },
                                onBackToLanguage = {
                                    ttsManager.stop()
                                    popBack()
                                },
                                onStopSpeaking = { ttsManager.stop() }
                            )

                            AppRoute.OfflineData -> OfflineDataScreen(
                                settings = settings,
                                isOfflineMode = isOffline,
                                draftsCount = drafts.size,
                                onBack = { popBack() },
                                onUpdateOfflineFlags = { sch, gui, dra, wifi ->
                                    scope.launch { appPreferences.setOfflineFlags(sch, gui, dra, wifi) }
                                },
                                onToggleOfflinePreview = { viewModel.toggleSimulatedOffline() },
                                onSyncNow = {
                                    viewModel.refreshConnectivity()
                                    val timeStr = SimpleDateFormat("h:mm a", Locale.US).format(Date()).lowercase()
                                    scope.launch { appPreferences.setLastSync("Today at $timeStr") }
                                    viewModel.showToast("Synced farm records & offline schemes")
                                }
                            )

                            AppRoute.AdminDashboard -> AdminDashboardScreen(
                                queue = adminQueue,
                                reports = adminReports,
                                onBack = { popBack() },
                                onApproveItem = { id -> viewModel.approveAdminQueueItem(id) },
                                onResolveReport = { id -> viewModel.resolveAdminReport(id) },
                                onOpenSchemes = { selectTab(MainTab.SCHEMES) }
                            )

                            AppRoute.VoiceAssistant -> ThulirBuddyScreen(
                                liveContext = BuddyLiveContext(
                                    profile = profile,
                                    expenses = expenses,
                                    cropTasks = cropTasks,
                                    eligibilityInput = eligibilityInput,
                                    isOffline = isOffline,
                                    lastSyncLabel = settings.lastSyncLabel,
                                    liveWeather = liveWeather
                                ),
                                language = settings.language,
                                draftText = buddyDraftText,
                                voiceTranscript = voiceTranscript,
                                pendingQuery = pendingBuddyQuery,
                                aiState = voiceAiState,
                                turns = voiceHistory,
                                sessions = buddySessions,
                                activeSessionId = activeBuddySessionId,
                                onSelectLanguage = { newLang ->
                                    scope.launch { appPreferences.setLanguage(newLang) }
                                    viewModel.showToast(if (newLang == "ta") "மொழி: தமிழ்" else "Language: English")
                                },
                                onDraftChange = { viewModel.setBuddyDraftText(it) },
                                onVoiceTranscriptChange = { viewModel.setVoiceTranscript(it) },
                                onSendMessage = { query, autoSpeak ->
                                    val activeLang = settings.language
                                    viewModel.askVoiceAssistant(query, activeLang) { answer ->
                                        if (autoSpeak) {
                                            ttsManager.speak(answer, activeLang)
                                        }
                                    }
                                },
                                onStartNewConversation = { viewModel.startNewBuddyConversation() },
                                onSelectSession = { sessionId -> viewModel.selectBuddyConversation(sessionId) },
                                onSpeakText = { textToRead ->
                                    ttsManager.speak(textToRead, settings.language)
                                },
                                onStopTts = { ttsManager.stop() },
                                onShowToast = { msg -> viewModel.showToast(msg) },
                                onOpenComparePrices = {
                                    ttsManager.stop()
                                    popBack()
                                    navigate(AppRoute.ComparePrices)
                                },
                                onOpenWeatherMandi = {
                                    ttsManager.stop()
                                    popBack()
                                    navigate(AppRoute.WeatherAndMandi)
                                },
                                onOpenSchemeDetail = { schemeId ->
                                    ttsManager.stop()
                                    popBack()
                                    navigate(AppRoute.SchemeDetail(schemeId))
                                },
                                onOpenSchemesTab = {
                                    ttsManager.stop()
                                    selectTab(MainTab.SCHEMES)
                                },
                                onOpenFarmTab = {
                                    ttsManager.stop()
                                    selectTab(MainTab.FARM)
                                },
                                onOpenCropCalendar = {
                                    ttsManager.stop()
                                    popBack()
                                    navigate(AppRoute.CropCalendar)
                                },
                                onBack = {
                                    ttsManager.stop()
                                    viewModel.resetVoiceAssistant()
                                    popBack()
                                }
                            )
                        }
                    }
                }

                    if (!isExpanded && showNavigationChrome) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .widthIn(max = 520.dp)
                        ) {
                            ThulirBottomNavBar(
                                selectedTab = activeTab,
                                onSelectTab = { selectTab(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
