package com.example.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BuddyConversationSession
import com.example.ai.InterpretationState
import com.example.ai.SystemInterpretation
import com.example.ai.ThulirVoiceAiService
import com.example.ai.VoiceAiState
import com.example.ai.VoiceConversationTurn
import com.example.data.BookmarkItem
import com.example.data.ChatMessage
import com.example.data.CommunityQuestion
import com.example.data.CropTask
import com.example.data.DemoMandiRecord
import com.example.data.DemoMarketCatalog
import com.example.data.EligibilityInput
import com.example.data.ExpenseEntry
import com.example.data.ListingDraft
import com.example.data.LiveWeatherReport
import com.example.data.LiveWeatherService
import com.example.data.MarketplaceListing
import com.example.data.NotificationRecord
import com.example.data.QuestionAnswer
import com.example.data.SchemeProgress
import com.example.data.SellerReview
import com.example.data.ThulirRepository
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AdminQueueItem(
    val id: String,
    val name: String,
    val type: String, // SELLER, SHOP
    val location: String,
    val avatarKey: String,
    val status: String = "PENDING"
)

data class AdminReportItem(
    val id: String,
    val title: String,
    val reason: String,
    val status: String = "OPEN"
)

class ThulirViewModel(
    private val context: Context,
    private val repository: ThulirRepository,
    private val voiceAiService: ThulirVoiceAiService = ThulirVoiceAiService()
) : ViewModel() {

    private val currentUid: String = Firebase.auth.currentUser?.uid.orEmpty()
    private val currentUserEmail: String = Firebase.auth.currentUser?.email.orEmpty()

    val isAdminUser: Boolean
        get() = currentUserEmail.equals("akashparamesh21@gmail.com", ignoreCase = true)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(!checkNetworkOnline(context))
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    private val _eligibilityInput = MutableStateFlow(EligibilityInput())
    val eligibilityInput: StateFlow<EligibilityInput> = _eligibilityInput.asStateFlow()

    private val _priceAlertEnabled = MutableStateFlow(false)
    val priceAlertEnabled: StateFlow<Boolean> = _priceAlertEnabled.asStateFlow()

    // --- Real-time Weather State (Open-Meteo live forecast + honest IMD 43347 fallback) ---
    private val _liveWeather = MutableStateFlow(LiveWeatherService.imdFallbackBulletin("Nagapattinam"))
    val liveWeather: StateFlow<LiveWeatherReport> = _liveWeather.asStateFlow()

    private val _isWeatherRefreshing = MutableStateFlow(false)
    val isWeatherRefreshing: StateFlow<Boolean> = _isWeatherRefreshing.asStateFlow()

    private val _weatherNoticeRead = MutableStateFlow(false)

    private var weatherJob: Job? = null

    private val _voiceAiState = MutableStateFlow<VoiceAiState>(VoiceAiState.Idle)
    val voiceAiState: StateFlow<VoiceAiState> = _voiceAiState.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    private val _buddyDraftText = MutableStateFlow("")
    val buddyDraftText: StateFlow<String> = _buddyDraftText.asStateFlow()

    private val _pendingBuddyQuery = MutableStateFlow<String?>(null)
    val pendingBuddyQuery: StateFlow<String?> = _pendingBuddyQuery.asStateFlow()

    private val _systemInterpretationState = MutableStateFlow<InterpretationState>(InterpretationState.Idle)
    val systemInterpretationState: StateFlow<InterpretationState> = _systemInterpretationState.asStateFlow()

    private val _voiceHistory = MutableStateFlow<List<VoiceConversationTurn>>(emptyList())
    val voiceHistory: StateFlow<List<VoiceConversationTurn>> = _voiceHistory.asStateFlow()

    private val _activeBuddySessionId = MutableStateFlow("session_${System.currentTimeMillis()}")
    val activeBuddySessionId: StateFlow<String> = _activeBuddySessionId.asStateFlow()

    private val _buddySessions = MutableStateFlow<List<BuddyConversationSession>>(emptyList())
    val buddySessions: StateFlow<List<BuddyConversationSession>> = _buddySessions.asStateFlow()

    private var activeVoiceJob: Job? = null
    private var activeInterpretJob: Job? = null

    private val _marketLoading = MutableStateFlow(false)
    val marketLoading: StateFlow<Boolean> = _marketLoading.asStateFlow()

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            val wasOffline = _isOfflineMode.value
            _isOfflineMode.value = false
            if (wasOffline) {
                refreshLiveWeather()
            }
        }

        override fun onLost(network: Network) {
            _isOfflineMode.value = !checkNetworkOnline(context)
        }
    }

    private fun <T> Flow<T>.safeStateIn(initialValue: T): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            _toastMessage.value = firestoreError?.message ?: error.message ?: "Offline cache active"
            emit(initialValue)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initialValue
        )

    private val defaultProfile = UserProfile(
        id = currentUid,
        userId = currentUid,
        fullName = Firebase.auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "",
        role = "FARMER",
        language = "en",
        district = "Nagapattinam",
        village = "Nagapattinam",
        crops = listOf("Paddy"),
        landSizeAcres = 2.0,
        farmerCategory = "Small / marginal farmer",
        onboardingDone = false,
        verified = false
    )

    val userProfile: StateFlow<UserProfile> = repository.observeUserProfile()
        .map { it ?: defaultProfile }
        .safeStateIn(defaultProfile)

    val profileLoadedFromCloud: StateFlow<Boolean> = repository.observeUserProfile()
        .map { it != null }
        .safeStateIn(false)

    // --- Strictly Real-time Firestore Streams (Production Data Only) ---
    val publicListings: StateFlow<List<MarketplaceListing>> = repository.observePublicListings()
        .safeStateIn(emptyList())

    // --- Strictly Separate Marketplace Demo Mode Dataset (Thulir-Market.json) ---
    private val initialDemoMarket = DemoMarketCatalog.load(context)
    private val _demoListings = MutableStateFlow(initialDemoMarket.listings)
    val demoListings: StateFlow<List<MarketplaceListing>> = _demoListings.asStateFlow()

    private val _demoMandiRecords = MutableStateFlow(initialDemoMarket.mandiRecords)
    val demoMandiRecords: StateFlow<List<DemoMandiRecord>> = _demoMandiRecords.asStateFlow()

    val myListings: StateFlow<List<MarketplaceListing>> = repository.observeMyListings()
        .safeStateIn(emptyList())

    val drafts: StateFlow<List<ListingDraft>> = repository.observeDrafts()
        .safeStateIn(emptyList())

    val expenses: StateFlow<List<ExpenseEntry>> = repository.observeExpenses()
        .safeStateIn(emptyList())

    val bookmarks: StateFlow<List<BookmarkItem>> = repository.observeBookmarks()
        .safeStateIn(emptyList())

    val cropTasks: StateFlow<List<CropTask>> = repository.observeCropTasks()
        .safeStateIn(emptyList())

    val schemeProgressMap: StateFlow<Map<String, SchemeProgress>> = repository.observeSchemeProgress()
        .map { list -> list.associateBy { it.schemeId } }
        .safeStateIn(emptyMap())

    val questions: StateFlow<List<CommunityQuestion>> = repository.observeQuestions()
        .safeStateIn(emptyList())

    val reviews: StateFlow<List<SellerReview>> = repository.observeReviews()
        .safeStateIn(emptyList())

    val notifications: StateFlow<List<NotificationRecord>> = combine(
        repository.observeNotifications().catch { emit(emptyList()) },
        _liveWeather,
        _weatherNoticeRead
    ) { cloudNotifications, weather, weatherRead ->
        val weatherItem = NotificationRecord(
            id = "live_weather_advisory",
            userId = currentUid,
            category = "WEATHER",
            title = "${weather.district}: ${weather.primaryTempDisplay()} · ${weather.conditionEn}",
            subtitle = "${weather.advisoryEn} (${weather.stationId} · ${weather.issueDate})",
            timeLabel = weather.retrievedAtLabel,
            read = weatherRead
        )
        listOf(weatherItem) + cloudNotifications
    }.safeStateIn(emptyList())

    val adminQueue: StateFlow<List<AdminQueueItem>> =
        (if (isAdminUser) repository.observeVerificationRequests() else flowOf(emptyList()))
            .map { list ->
                list.map { req ->
                    AdminQueueItem(
                        id = req.id,
                        name = req.displayName,
                        type = req.requestType,
                        location = req.location,
                        avatarKey = if (req.requestType == "SHOP") "agro_shop" else "avatar_farmer",
                        status = req.status
                    )
                }
            }
            .safeStateIn(emptyList())

    val adminReports: StateFlow<List<AdminReportItem>> =
        (if (isAdminUser) repository.observeModerationReports() else flowOf(emptyList()))
            .map { list ->
                list.map { rep ->
                    AdminReportItem(
                        id = rep.id,
                        title = rep.targetTitle,
                        reason = rep.reason,
                        status = rep.status
                    )
                }
            }
            .safeStateIn(emptyList())

    init {
        registerConnectivityMonitor()
        // Automatically fetch live real-time weather whenever the user's district changes
        viewModelScope.launch {
            userProfile
                .map { it.district.ifBlank { "Nagapattinam" } }
                .distinctUntilChanged()
                .collect { district ->
                    refreshLiveWeather(district)
                }
        }
    }

    private fun registerConnectivityMonitor() {
        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager?.registerNetworkCallback(request, networkCallback)
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
    }

    fun refreshLiveWeather(districtOverride: String? = null, showFeedback: Boolean = false) {
        val targetDistrict = (districtOverride ?: userProfile.value.district).ifBlank { "Nagapattinam" }
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _isWeatherRefreshing.value = true
            val result = LiveWeatherService.fetchLiveWeather(targetDistrict)
            result.onSuccess { report ->
                _liveWeather.value = report
                _weatherNoticeRead.value = false
                if (showFeedback) {
                    _toastMessage.value = "Live forecast updated for ${report.district}"
                }
            }.onFailure { err ->
                // Never fabricate a live reading or turn a failure into an all-clear;
                // show the dated IMD 43347 bulletin and a refresh action.
                _liveWeather.value = LiveWeatherService.imdFallbackBulletin(
                    district = targetDistrict,
                    errorMessage = err.localizedMessage ?: "Live weather refresh failed"
                )
                if (showFeedback) {
                    _toastMessage.value = "Live weather unavailable — showing dated IMD 43347 bulletin"
                }
            }
            _isWeatherRefreshing.value = false
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun refreshConnectivity() {
        val online = checkNetworkOnline(context)
        _isOfflineMode.value = !online
        if (online) {
            refreshLiveWeather()
        }
    }

    fun toggleSimulatedOffline() {
        _isOfflineMode.value = !_isOfflineMode.value
    }

    fun triggerMarketplaceRefresh() {
        viewModelScope.launch {
            _marketLoading.value = true
            val reloaded = DemoMarketCatalog.load(context, forceReload = true)
            _demoListings.value = reloaded.listings
            _demoMandiRecords.value = reloaded.mandiRecords
            kotlinx.coroutines.delay(350)
            _marketLoading.value = false
        }
    }

    fun saveProfile(profile: UserProfile, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveUserProfile(profile)
            if (res.isSuccess) {
                onDone()
            } else {
                _toastMessage.value = "Saved locally — will sync when online"
                onDone()
            }
        }
    }

    fun updateEligibility(input: EligibilityInput) {
        _eligibilityInput.value = input
    }

    fun toggleSchemeDoc(schemeId: String, docName: String) {
        viewModelScope.launch {
            val current = schemeProgressMap.value[schemeId]
            // Store user readiness flags only; NEVER assume any document is pre-checked.
            val existingDocs = current?.checkedDocs ?: emptyList()
            val updated = if (docName in existingDocs) existingDocs - docName else existingDocs + docName
            repository.saveSchemeProgress(schemeId, updated, current?.reminderSet ?: false)
        }
    }

    fun toggleSchemeReminder(schemeId: String) {
        viewModelScope.launch {
            val current = schemeProgressMap.value[schemeId]
            val existingDocs = current?.checkedDocs ?: emptyList()
            val newReminder = !(current?.reminderSet ?: false)
            repository.saveSchemeProgress(schemeId, existingDocs, newReminder)
            _toastMessage.value = if (newReminder) "Notice check reminder set" else "Reminder removed"
        }
    }

    fun toggleBookmark(itemType: String, targetId: String, title: String, subtitle: String) {
        viewModelScope.launch {
            val res = repository.toggleBookmark(itemType, targetId, title, subtitle)
            res.onSuccess { added ->
                _toastMessage.value = if (added) "Saved for offline access" else "Removed from saved items"
            }
        }
    }

    fun isBookmarked(itemType: String, targetId: String): Boolean =
        bookmarks.value.any { it.itemType == itemType && it.targetId == targetId }

    fun publishListing(
        listing: MarketplaceListing,
        draftIdToDelete: String? = null,
        onSuccess: (String) -> Unit,
        onFailure: () -> Unit
    ) {
        viewModelScope.launch {
            if (_isOfflineMode.value) {
                repository.saveDraft(
                    ListingDraft(
                        id = draftIdToDelete.orEmpty(),
                        category = listing.category,
                        title = listing.title,
                        quantity = listing.quantity,
                        quality = listing.quality,
                        price = listing.priceDisplay,
                        location = listing.location,
                        description = listing.description,
                        photoCount = 1
                    )
                )
                onFailure()
                return@launch
            }
            val result = repository.publishListing(listing)
            result.onSuccess { newId ->
                if (!draftIdToDelete.isNullOrBlank()) {
                    repository.deleteDraft(draftIdToDelete)
                }
                onSuccess(newId)
            }.onFailure {
                repository.saveDraft(
                    ListingDraft(
                        id = draftIdToDelete.orEmpty(),
                        category = listing.category,
                        title = listing.title,
                        quantity = listing.quantity,
                        quality = listing.quality,
                        price = listing.priceDisplay,
                        location = listing.location,
                        description = listing.description,
                        photoCount = 1
                    )
                )
                onFailure()
            }
        }
    }

    fun saveDraft(draft: ListingDraft) {
        viewModelScope.launch {
            repository.saveDraft(draft).onSuccess {
                _toastMessage.value = "Draft saved safely"
            }
        }
    }

    fun markListingSold(listingId: String) {
        viewModelScope.launch {
            repository.markListingSold(listingId).onSuccess {
                _toastMessage.value = "Marked as sold"
            }
        }
    }

    fun addExpenseEntry(entry: ExpenseEntry, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.addExpense(entry).onSuccess {
                _toastMessage.value = if (entry.entryType == "INCOME") "Income recorded" else "Expense recorded"
                onDone()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Unable to save entry"
            }
        }
    }

    fun toggleCropTaskDone(task: CropTask) {
        viewModelScope.launch {
            repository.saveCropTask(task.copy(completed = !task.completed))
        }
    }

    fun addCropTask(stageTitle: String, subtitle: String, dateLabel: String) {
        viewModelScope.launch {
            val nextOrder = (cropTasks.value.maxOfOrNull { it.orderIndex } ?: 0) + 1
            repository.saveCropTask(
                CropTask(
                    crop = userProfile.value.crops.firstOrNull() ?: "Paddy",
                    stageTitle = stageTitle,
                    subtitle = subtitle,
                    dateLabel = dateLabel,
                    orderIndex = nextOrder,
                    completed = false,
                    remindEnabled = true
                )
            ).onSuccess {
                _toastMessage.value = "Task added to crop calendar"
            }
        }
    }

    fun postQuestion(cropGroup: String, text: String) {
        viewModelScope.launch {
            val name = userProfile.value.fullName.ifBlank { "Farmer" }
            repository.postQuestion(name, cropGroup, text).onSuccess {
                _toastMessage.value = "Question posted to $cropGroup group"
            }
        }
    }

    fun observeAnswersFor(questionId: String): Flow<List<QuestionAnswer>> =
        repository.observeAnswers(questionId).catch { emit(emptyList()) }

    fun postAnswer(questionId: String, text: String) {
        viewModelScope.launch {
            val p = userProfile.value
            val name = p.fullName.ifBlank { "Farmer" }
            val location = p.village.ifBlank { p.district }
            repository.postAnswer(questionId, name, location, text).onSuccess {
                _toastMessage.value = "Answer posted"
            }
        }
    }

    fun postReview(targetSellerId: String, targetSellerName: String, itemLabel: String, rating: Int, comment: String) {
        viewModelScope.launch {
            val name = userProfile.value.fullName.ifBlank { "Farmer" }
            repository.postReview(
                fromUserName = name,
                targetSellerId = targetSellerId,
                targetSellerName = targetSellerName,
                itemLabel = itemLabel,
                rating = rating,
                comment = comment
            ).onSuccess {
                _toastMessage.value = "Review published"
            }
        }
    }

    fun observeChat(chatId: String): Flow<List<ChatMessage>> =
        repository.observeChatMessages(chatId).catch { emit(emptyList()) }

    fun sendChat(chatId: String, peerName: String, peerRole: String, text: String, type: String = "TEXT", voiceDuration: String? = null) {
        viewModelScope.launch {
            val name = userProfile.value.fullName.ifBlank { "Farmer" }
            repository.sendChatMessage(
                chatId = chatId,
                peerName = peerName,
                peerRole = peerRole,
                senderName = name,
                text = text,
                messageType = type,
                voiceDuration = voiceDuration
            )
        }
    }

    fun reportWrongPrice(shopId: String, shopName: String, reason: String) {
        viewModelScope.launch {
            repository.submitReport("PRICE", shopId, shopName, reason).onSuccess {
                _toastMessage.value = "Price report sent for review"
            }
        }
    }

    fun markAllNotificationsRead() {
        _weatherNoticeRead.value = true
        val unreadCloudIds = notifications.value
            .filter { !it.read && it.id != "live_weather_advisory" }
            .map { it.id }
        if (unreadCloudIds.isNotEmpty()) {
            viewModelScope.launch {
                repository.markAllNotificationsRead(unreadCloudIds)
            }
        }
    }

    fun togglePriceAlert() {
        _priceAlertEnabled.value = !_priceAlertEnabled.value
        _toastMessage.value = if (_priceAlertEnabled.value) "Mandi price alert enabled" else "Price alert turned off"
    }

    fun approveAdminQueueItem(id: String) {
        viewModelScope.launch {
            repository.approveVerificationRequest(id).onSuccess {
                _toastMessage.value = "Verification approved"
            }
        }
    }

    fun resolveAdminReport(id: String) {
        viewModelScope.launch {
            repository.resolveModerationReport(id).onSuccess {
                _toastMessage.value = "Report resolved"
            }
        }
    }

    // --- Thulir Buddy AI Assistant (Text + Voice + Conversation History) ---
    fun setVoiceTranscript(text: String) {
        _voiceTranscript.value = text
    }

    fun setBuddyDraftText(text: String) {
        _buddyDraftText.value = text
    }

    fun setVoiceListening(listening: Boolean) {
        _voiceAiState.value = if (listening) VoiceAiState.Listening else VoiceAiState.Idle
    }

    private fun currentBuddyTimeLabel(): String =
        SimpleDateFormat("h:mm a", Locale.US).format(Date())

    private fun syncActiveBuddySession(turns: List<VoiceConversationTurn>) {
        if (turns.isEmpty()) return
        val sessionId = _activeBuddySessionId.value
        val title = turns.first().query.take(64)
        val updatedAt = turns.last().timestampLabel.ifBlank { currentBuddyTimeLabel() }
        val updatedSession = BuddyConversationSession(
            id = sessionId,
            title = title,
            updatedAtLabel = updatedAt,
            turns = turns
        )
        val remaining = _buddySessions.value.filterNot { it.id == sessionId }
        _buddySessions.value = (listOf(updatedSession) + remaining).take(15)
    }

    fun interpretQueryForSystem(query: String, language: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        _voiceTranscript.value = trimmed
        activeInterpretJob?.cancel()
        activeInterpretJob = viewModelScope.launch {
            _systemInterpretationState.value = InterpretationState.Loading
            val res = voiceAiService.interpretForSystem(trimmed, userProfile.value, language)
            res.onSuccess { interpreted ->
                _systemInterpretationState.value = InterpretationState.Ready(interpreted)
            }.onFailure { err ->
                _systemInterpretationState.value = InterpretationState.Error(
                    err.localizedMessage ?: "Unable to interpret query."
                )
            }
        }
    }

    fun askVoiceAssistant(query: String, language: String, onAnswerReady: (String) -> Unit = {}) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        _voiceTranscript.value = ""
        _pendingBuddyQuery.value = trimmed

        activeInterpretJob?.cancel()
        var latestInterpretation: SystemInterpretation? = null
        activeInterpretJob = viewModelScope.launch {
            _systemInterpretationState.value = InterpretationState.Loading
            voiceAiService.interpretForSystem(trimmed, userProfile.value, language)
                .onSuccess { interpreted ->
                    latestInterpretation = interpreted
                    _systemInterpretationState.value = InterpretationState.Ready(interpreted)
                    val turns = _voiceHistory.value
                    if (turns.isNotEmpty() && turns.last().query == trimmed && turns.last().interpretation == null) {
                        val updatedTurns = turns.dropLast(1) + turns.last().copy(interpretation = interpreted)
                        _voiceHistory.value = updatedTurns
                        syncActiveBuddySession(updatedTurns)
                    }
                }
                .onFailure { err ->
                    _systemInterpretationState.value = InterpretationState.Error(
                        err.localizedMessage ?: "Unable to interpret query."
                    )
                }
        }

        activeVoiceJob?.cancel()
        activeVoiceJob = viewModelScope.launch {
            voiceAiService.askStream(
                query = trimmed,
                profile = userProfile.value,
                language = language,
                expenses = expenses.value,
                cropTasks = cropTasks.value,
                historyTurns = _voiceHistory.value,
                liveWeather = _liveWeather.value
            ).collect { state ->
                _voiceAiState.value = state
                when (state) {
                    is VoiceAiState.Success -> {
                        val nowLabel = currentBuddyTimeLabel()
                        val turn = VoiceConversationTurn(
                            id = "turn_${System.currentTimeMillis()}",
                            query = trimmed,
                            answer = state.answer,
                            language = language,
                            interpretation = latestInterpretation
                                ?: (_systemInterpretationState.value as? InterpretationState.Ready)?.interpretation,
                            timestampLabel = nowLabel
                        )
                        val updatedTurns = (_voiceHistory.value + turn).takeLast(20)
                        _voiceHistory.value = updatedTurns
                        _pendingBuddyQuery.value = null
                        _voiceAiState.value = VoiceAiState.Idle
                        syncActiveBuddySession(updatedTurns)
                        onAnswerReady(state.answer)
                    }
                    is VoiceAiState.Error -> Unit
                    else -> Unit
                }
            }
        }
    }

    fun startNewBuddyConversation() {
        syncActiveBuddySession(_voiceHistory.value)
        activeVoiceJob?.cancel()
        activeInterpretJob?.cancel()
        _activeBuddySessionId.value = "session_${System.currentTimeMillis()}"
        _voiceHistory.value = emptyList()
        _pendingBuddyQuery.value = null
        _voiceTranscript.value = ""
        _voiceAiState.value = VoiceAiState.Idle
        _systemInterpretationState.value = InterpretationState.Idle
    }

    fun selectBuddyConversation(sessionId: String) {
        val target = _buddySessions.value.firstOrNull { it.id == sessionId } ?: return
        syncActiveBuddySession(_voiceHistory.value)
        activeVoiceJob?.cancel()
        activeInterpretJob?.cancel()
        _activeBuddySessionId.value = target.id
        _voiceHistory.value = target.turns
        _pendingBuddyQuery.value = null
        _voiceAiState.value = VoiceAiState.Idle
        _systemInterpretationState.value = InterpretationState.Idle
    }

    fun clearVoiceConversation() {
        startNewBuddyConversation()
    }

    fun resetVoiceAssistant() {
        activeVoiceJob?.cancel()
        activeInterpretJob?.cancel()
        _voiceAiState.value = VoiceAiState.Idle
        _systemInterpretationState.value = InterpretationState.Idle
        if (_voiceAiState.value !is VoiceAiState.Error) {
            _pendingBuddyQuery.value = null
        }
    }

    private fun checkNetworkOnline(ctx: Context): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
