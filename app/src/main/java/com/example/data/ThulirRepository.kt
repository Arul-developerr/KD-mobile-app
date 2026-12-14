package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ThulirRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        createConfiguredFirestore(context)
    )

    private val auth = Firebase.auth

    companion object {
        private fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(dbId)
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                instance.firestoreSettings = settings
            } catch (_: IllegalStateException) {
                // Settings already applied on this Firestore instance.
            }
            return instance
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.guardFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- 1. User Profile ---
    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existingSnap = docRef.get().await()
            val cleanName = profile.fullName.trim().ifBlank { auth.currentUser?.displayName ?: "Farmer" }.take(80)
            val safeRole = if (profile.role in listOf("FARMER", "BUYER", "SHOP_OWNER")) profile.role else "FARMER"
            val safeLang = if (profile.language in listOf("en", "ta")) profile.language else "en"
            val safeCrops = profile.crops.take(10)

            if (!existingSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to cleanName,
                    "role" to safeRole,
                    "language" to safeLang,
                    "district" to profile.district.take(60),
                    "village" to profile.village.take(60),
                    "crops" to safeCrops,
                    "landSizeAcres" to profile.landSizeAcres.coerceIn(0.0, 1000.0),
                    "farmerCategory" to profile.farmerCategory.take(60),
                    "phoneNumber" to profile.phoneNumber?.take(20),
                    "phonePublic" to profile.phonePublic,
                    "onboardingDone" to profile.onboardingDone,
                    "verified" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "fullName" to cleanName,
                    "role" to safeRole,
                    "language" to safeLang,
                    "district" to profile.district.take(60),
                    "village" to profile.village.take(60),
                    "crops" to safeCrops,
                    "landSizeAcres" to profile.landSizeAcres.coerceIn(0.0, 1000.0),
                    "farmerCategory" to profile.farmerCategory.take(60),
                    "phonePublic" to profile.phonePublic,
                    "onboardingDone" to profile.onboardingDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profile.phoneNumber?.let { updatePayload["phoneNumber"] = it.take(20) }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 2. Season Expenses & Income ---
    fun observeExpenses(): Flow<List<ExpenseEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/expenses"
        emitAll(
            db.collection("users").document(uid).collection("expenses")
                .snapshots()
                .map { snap -> snap.toObjects(ExpenseEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addExpense(entry: ExpenseEntry): Result<Unit> {
        var path = "users/unauthenticated/expenses"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("expenses").document()
            path = docRef.path
            val safeType = if (entry.entryType in listOf("EXPENSE", "INCOME")) entry.entryType else "EXPENSE"
            val payload = mapOf(
                "userId" to uid,
                "entryType" to safeType,
                "category" to entry.category.trim().ifBlank { "Other" }.take(40),
                "crop" to entry.crop.trim().ifBlank { "Paddy" }.take(40),
                "amount" to entry.amount.coerceIn(1.0, 10_000_000.0),
                "dateLabel" to entry.dateLabel.trim().ifBlank { "Today" }.take(30),
                "note" to entry.note.trim().take(240),
                "season" to entry.season.trim().ifBlank { "Current season" }.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 3. Bookmarks ---
    fun observeBookmarks(): Flow<List<BookmarkItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snap -> snap.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun toggleBookmark(itemType: String, targetId: String, title: String, subtitle: String): Result<Boolean> {
        val safeDocId = "${itemType.lowercase()}_${targetId.replace(Regex("[^a-zA-Z0-9_-]"), "_")}".take(120)
        var path = "users/unauthenticated/bookmarks/$safeDocId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(safeDocId)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "itemType" to itemType,
                    "targetId" to targetId.take(128),
                    "title" to title.ifBlank { "Saved item" }.take(120),
                    "subtitle" to subtitle.take(180),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 4. Crop Calendar Tasks ---
    fun observeCropTasks(): Flow<List<CropTask>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/cropTasks"
        emitAll(
            db.collection("users").document(uid).collection("cropTasks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CropTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveCropTask(task: CropTask): Result<Unit> {
        var path = "users/unauthenticated/cropTasks"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("cropTasks")
            val docRef = if (task.id.isNotBlank()) col.document(task.id) else col.document()
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "crop" to task.crop.ifBlank { "Paddy" }.take(40),
                    "stageTitle" to task.stageTitle.ifBlank { "Field check" }.take(80),
                    "subtitle" to task.subtitle.take(160),
                    "dateLabel" to task.dateLabel.ifBlank { "Today" }.take(30),
                    "orderIndex" to task.orderIndex.coerceIn(0, 50),
                    "completed" to task.completed,
                    "remindEnabled" to task.remindEnabled,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "stageTitle" to task.stageTitle.ifBlank { "Field check" }.take(80),
                        "subtitle" to task.subtitle.take(160),
                        "dateLabel" to task.dateLabel.ifBlank { "Today" }.take(30),
                        "orderIndex" to task.orderIndex.coerceIn(0, 50),
                        "completed" to task.completed,
                        "remindEnabled" to task.remindEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 5. Scheme Checklist & Reminder Progress ---
    fun observeSchemeProgress(): Flow<List<SchemeProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/schemeProgress"
        emitAll(
            db.collection("users").document(uid).collection("schemeProgress")
                .snapshots()
                .map { snap -> snap.toObjects(SchemeProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveSchemeProgress(schemeId: String, checkedDocs: List<String>, reminderSet: Boolean): Result<Unit> {
        var path = "users/unauthenticated/schemeProgress/$schemeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("schemeProgress").document(schemeId)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "schemeId" to schemeId,
                        "checkedDocs" to checkedDocs.take(10),
                        "reminderSet" to reminderSet,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "checkedDocs" to checkedDocs.take(10),
                        "reminderSet" to reminderSet,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 6. Listing Drafts ---
    fun observeDrafts(): Flow<List<ListingDraft>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/drafts"
        emitAll(
            db.collection("users").document(uid).collection("drafts")
                .snapshots()
                .map { snap -> snap.toObjects(ListingDraft::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveDraft(draft: ListingDraft): Result<Unit> {
        var path = "users/unauthenticated/drafts"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("drafts")
            val docRef = if (draft.id.isNotBlank()) col.document(draft.id) else col.document()
            path = docRef.path
            val snap = docRef.get().await()
            val safeCat = if (draft.category in listOf("PRODUCE", "SEEDS", "CATTLE", "EQUIPMENT")) draft.category else "PRODUCE"
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "category" to safeCat,
                        "title" to draft.title.take(100),
                        "quantity" to draft.quantity.take(40),
                        "quality" to draft.quality.take(40),
                        "price" to draft.price.take(40),
                        "location" to draft.location.take(80),
                        "description" to draft.description.take(500),
                        "photoCount" to draft.photoCount.coerceIn(0, 6),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "category" to safeCat,
                        "title" to draft.title.take(100),
                        "quantity" to draft.quantity.take(40),
                        "quality" to draft.quality.take(40),
                        "price" to draft.price.take(40),
                        "location" to draft.location.take(80),
                        "description" to draft.description.take(500),
                        "photoCount" to draft.photoCount.coerceIn(0, 6),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(draftId: String): Result<Unit> {
        var path = "users/unauthenticated/drafts/$draftId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("drafts").document(draftId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 7. Marketplace Listings (Aligned with visibility == PUBLIC / sellerId == uid) ---
    fun observePublicListings(): Flow<List<MarketplaceListing>> = flow {
        val uid = requireUserId()
        val path = "listings"
        emitAll(
            db.collection("listings")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(MarketplaceListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyListings(): Flow<List<MarketplaceListing>> = flow {
        val uid = requireUserId()
        val path = "listings"
        emitAll(
            db.collection("listings")
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(MarketplaceListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun publishListing(listing: MarketplaceListing): Result<String> {
        var path = "listings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("listings").document()
            path = docRef.path
            val safeCat = if (listing.category in listOf("PRODUCE", "SEEDS", "CATTLE", "EQUIPMENT")) listing.category else "PRODUCE"
            val payload = mapOf(
                "sellerId" to uid,
                "sellerName" to listing.sellerName.ifBlank { "Farmer" }.take(80),
                "sellerRating" to listing.sellerRating.coerceIn(0.0, 5.0),
                "sellerVerified" to listing.sellerVerified,
                "category" to safeCat,
                "title" to listing.title.trim().ifBlank { "Fresh produce" }.take(100),
                "priceDisplay" to listing.priceDisplay.trim().ifBlank { "₹28/kg" }.take(40),
                "priceAmount" to listing.priceAmount.coerceIn(0.0, 10_000_000.0),
                "quantity" to listing.quantity.trim().take(40),
                "quality" to listing.quality.trim().take(40),
                "location" to listing.location.trim().ifBlank { "Nagapattinam" }.take(80),
                "distanceKm" to listing.distanceKm.coerceIn(0.0, 500.0),
                "description" to listing.description.trim().take(500),
                "imageKey" to listing.imageKey.ifBlank { "tomatoes" }.take(60),
                "status" to "ACTIVE",
                "visibility" to "PUBLIC",
                "viewsCount" to 0,
                "enquiriesCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markListingSold(listingId: String): Result<Unit> {
        val path = "listings/$listingId"
        return try {
            requireUserId()
            db.collection("listings").document(listingId).update(
                mapOf("status" to "SOLD", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 8. Community Questions & Answers ---
    fun observeQuestions(): Flow<List<CommunityQuestion>> = flow {
        val uid = requireUserId()
        val path = "questions"
        emitAll(
            db.collection("questions")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(CommunityQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun postQuestion(authorName: String, cropGroup: String, questionText: String, imageKey: String = "paddy_field"): Result<Unit> {
        var path = "questions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("questions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.ifBlank { "Farmer" }.take(80),
                    "cropGroup" to cropGroup.ifBlank { "Paddy" }.take(40),
                    "question" to questionText.trim().take(300),
                    "imageKey" to imageKey.take(60),
                    "answersCount" to 0,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeAnswers(questionId: String): Flow<List<QuestionAnswer>> = flow {
        val uid = requireUserId()
        val path = "questions/$questionId/answers"
        emitAll(
            db.collection("questions").document(questionId).collection("answers")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(QuestionAnswer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun postAnswer(questionId: String, authorName: String, authorSubtitle: String, text: String): Result<Unit> {
        var path = "questions/$questionId/answers"
        return try {
            val uid = requireUserId()
            val qRef = db.collection("questions").document(questionId)
            val ansRef = qRef.collection("answers").document()
            path = ansRef.path
            ansRef.set(
                mapOf(
                    "questionId" to questionId,
                    "authorId" to uid,
                    "authorName" to authorName.ifBlank { "Farmer" }.take(80),
                    "authorSubtitle" to authorSubtitle.take(80),
                    "mentorBadge" to false,
                    "text" to text.trim().take(600),
                    "helpfulCount" to 0,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            qRef.update(
                mapOf(
                    "answersCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 9. Seller Reviews ---
    fun observeReviews(): Flow<List<SellerReview>> = flow {
        val uid = requireUserId()
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(SellerReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun postReview(
        fromUserName: String,
        targetSellerId: String,
        targetSellerName: String,
        itemLabel: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        var path = "reviews"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("reviews").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "fromUserId" to uid,
                    "fromUserName" to fromUserName.ifBlank { "Farmer" }.take(80),
                    "targetSellerId" to targetSellerId.take(128),
                    "targetSellerName" to targetSellerName.take(80),
                    "itemLabel" to itemLabel.take(100),
                    "rating" to rating.coerceIn(1, 5),
                    "comment" to comment.trim().take(400),
                    "helpfulCount" to 0,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 10. Participant-Scoped Chats ---
    fun observeChatMessages(chatId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendChatMessage(
        chatId: String,
        peerName: String,
        peerRole: String,
        senderName: String,
        text: String,
        messageType: String = "TEXT",
        voiceDuration: String? = null
    ): Result<Unit> {
        var path = "chats/$chatId/messages"
        return try {
            val uid = requireUserId()
            val threadRef = db.collection("chats").document(chatId)
            val threadSnap = threadRef.get().await()
            val participants = listOf(uid)
            if (!threadSnap.exists()) {
                threadRef.set(
                    mapOf(
                        "participantIds" to participants,
                        "peerName" to peerName.take(80),
                        "peerRole" to peerRole.take(60),
                        "lastMessage" to text.take(300),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                threadRef.update(
                    mapOf(
                        "lastMessage" to text.take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val msgRef = threadRef.collection("messages").document()
            path = msgRef.path
            val payload = mapOf(
                "participantIds" to participants,
                "senderId" to uid,
                "senderName" to senderName.ifBlank { "Farmer" }.take(80),
                "text" to text.trim().ifBlank { "Voice note" }.take(500),
                "messageType" to messageType,
                "voiceDuration" to voiceDuration?.take(20),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 11. Reports & Verification Requests ---
    suspend fun submitReport(targetType: String, targetId: String, targetTitle: String, reason: String): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("reports").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType,
                    "targetId" to targetId.take(128),
                    "targetTitle" to targetTitle.take(120),
                    "reason" to reason.trim().ifBlank { "Outdated price" }.take(300),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitVerificationRequest(displayName: String, requestType: String, location: String): Result<Unit> {
        var path = "verificationRequests"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("verificationRequests").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.take(80),
                    "requestType" to requestType,
                    "location" to location.take(80),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 12. Real-time User Notifications ---
    fun observeNotifications(): Flow<List<NotificationRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun markAllNotificationsRead(ids: List<String>): Result<Unit> {
        var path = "users/unauthenticated/notifications"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("notifications")
            ids.forEach { id ->
                if (id.isNotBlank()) {
                    path = "users/$uid/notifications/$id"
                    col.document(id).update(
                        mapOf(
                            "read" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 13. Real-time Admin Moderation & Verification Streams ---
    fun observeVerificationRequests(): Flow<List<VerificationRequest>> = flow {
        val uid = requireUserId()
        val path = "verificationRequests"
        emitAll(
            db.collection("verificationRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VerificationRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun approveVerificationRequest(requestId: String): Result<Unit> {
        val path = "verificationRequests/$requestId"
        return try {
            requireUserId()
            db.collection("verificationRequests").document(requestId).update(
                mapOf("status" to "APPROVED", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeModerationReports(): Flow<List<ModerationReport>> = flow {
        val uid = requireUserId()
        val path = "reports"
        emitAll(
            db.collection("reports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun resolveModerationReport(reportId: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf("status" to "RESOLVED", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}

