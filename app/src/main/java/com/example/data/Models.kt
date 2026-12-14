package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// --- Firestore Persisted Models (1:1 parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val role: String = "FARMER", // FARMER, BUYER, SHOP_OWNER
    val language: String = "en", // en, ta
    val district: String = "Nagapattinam",
    val village: String = "Nagapattinam",
    val crops: List<String> = listOf("Paddy"),
    val landSizeAcres: Double = 2.0,
    val farmerCategory: String = "Small / marginal farmer",
    val phoneNumber: String? = null,
    val phonePublic: Boolean = false,
    val onboardingDone: Boolean = false,
    val verified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExpenseEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val entryType: String = "EXPENSE", // EXPENSE, INCOME
    val category: String = "Labour",
    val crop: String = "Paddy",
    val amount: Double = 0.0,
    val dateLabel: String = "",
    val note: String = "",
    val season: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "SCHEME", // SCHEME, LISTING, QUESTION
    val targetId: String = "",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CropTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val crop: String = "Paddy",
    val stageTitle: String = "",
    val subtitle: String = "",
    val dateLabel: String = "",
    val orderIndex: Int = 0,
    val completed: Boolean = false,
    val remindEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ListingDraft(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "PRODUCE",
    val title: String = "",
    val quantity: String = "",
    val quality: String = "Grade A",
    val price: String = "",
    val location: String = "Nagapattinam",
    val description: String = "",
    val photoCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchemeProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val schemeId: String = "",
    val checkedDocs: List<String> = emptyList(),
    val reminderSet: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "SCHEMES", // SCHEMES, WEATHER, CHAT, MARKET
    val title: String = "",
    val subtitle: String = "",
    val timeLabel: String = "Just now",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MarketplaceListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerRating: Double = 0.0,
    val sellerVerified: Boolean = false,
    val category: String = "PRODUCE", // PRODUCE, SEEDS, CATTLE, EQUIPMENT
    val title: String = "",
    val priceDisplay: String = "",
    val priceAmount: Double = 0.0,
    val quantity: String = "",
    val quality: String = "Grade A",
    val location: String = "",
    val distanceKm: Double = 0.0,
    val description: String = "",
    val imageKey: String = "tomatoes",
    val status: String = "ACTIVE", // ACTIVE, SOLD
    val visibility: String = "PUBLIC",
    val viewsCount: Int = 0,
    val enquiriesCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    // Client-only metadata for local Demo Mode dataset — strictly excluded from Firestore writes
    @get:Exclude val titleTa: String = "",
    @get:Exclude val unitLabel: String = "",
    @get:Exclude val retailRange: String = "",
    @get:Exclude val priceSource: String = "",
    @get:Exclude val isDemo: Boolean = false,
    @get:Exclude val contactEnabled: Boolean = true,
    @get:Exclude val thumbnailUrl: String? = null
) {
    fun displayTitle(language: String): String =
        if (language == "ta" && titleTa.isNotBlank()) titleTa else title

    fun secondaryTitle(language: String): String? =
        if (language == "ta" && titleTa.isNotBlank()) title
        else titleTa.takeIf { it.isNotBlank() }
}

@Keep
@IgnoreExtraProperties
data class CommunityQuestion(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val cropGroup: String = "Paddy",
    val question: String = "",
    val imageKey: String = "paddy_field",
    val answersCount: Int = 0,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionAnswer(
    @DocumentId val id: String = "",
    val questionId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorSubtitle: String = "",
    val mentorBadge: Boolean = false,
    val text: String = "",
    val helpfulCount: Int = 0,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SellerReview(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val fromUserName: String = "",
    val targetSellerId: String = "",
    val targetSellerName: String = "",
    val itemLabel: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val helpfulCount: Int = 0,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val peerName: String = "",
    val peerRole: String = "",
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageType: String = "TEXT", // TEXT, PHOTO, VOICE
    val voiceDuration: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "PRICE", // PRICE, LISTING, POST
    val targetId: String = "",
    val targetTitle: String = "",
    val reason: String = "",
    val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VerificationRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val requestType: String = "SELLER", // SELLER, SHOP
    val location: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Verified Public Domain Catalog Models ---

data class GovernmentScheme(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val level: String, // District, State, Central
    val category: String, // Crop, Subsidy, Insurance
    val shortBenefitEn: String,
    val shortBenefitTa: String,
    val fullBenefitEn: String,
    val fullBenefitTa: String,
    val subsidyHighlightEn: String,
    val subsidyHighlightTa: String,
    val daysLeft: Int = 0, // 0 = no verified closing countdown; always show noticeStatus
    val noticeStatusEn: String = "Check current notice",
    val noticeStatusTa: String = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
    val imageKey: String,
    val eligibleDistricts: List<String>,
    val eligibleCrops: List<String>,
    val maxAcres: Double,
    val eligibleTenures: List<String>,
    val requiredDocs: List<String>,
    val requiredDocsTa: List<String>,
    val howToApplyEn: String,
    val howToApplyTa: String,
    val applyUrl: String,
    val portalNameEn: String,
    val portalNameTa: String,
    val sourceCode: String = "R3",
    val sourceUrl: String = MandiFieldData.sourceUrl("R3"),
    val caveatEn: String? = null,
    val caveatTa: String? = null,
    val helplineNumber: String = "1800-180-1551",
    val lastVerifiedLabel: String = "Public catalogue · Verify locally"
)

data class PibProgrammeTopic(
    val key: String,
    val topicEn: String,
    val topicTa: String,
    val excludedFromTn: Boolean = false,
    val noteEn: String = "",
    val noteTa: String = "",
    val sourceCode: String = "R5"
)

data class RiceSeasonCatalog(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val sowingWindowEn: String,
    val sowingWindowTa: String,
    val durationNoteEn: String,
    val durationNoteTa: String,
    val varieties: List<String>,
    val sourceCode: String,
    val caveatEn: String = "",
    val caveatTa: String = ""
)

data class CropSowingPlan(
    val fieldName: String = "",
    val seasonId: String = "",
    val variety: String = "",
    val sowingDateIso: String = "",
    val knownDurationDays: Int? = null
) {
    val isConfigured: Boolean
        get() = fieldName.isNotBlank() && variety.isNotBlank() && sowingDateIso.isNotBlank()
}

data class KvkTrainingRecord(
    val id: String,
    val topicEn: String,
    val topicTa: String,
    val sponsor: String,
    val peopleListed: Int,
    val sourceCode: String = "T3"
)

data class DistrictAgriContact(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val roleEn: String,
    val roleTa: String,
    val address: String,
    val phone: String?,
    val email: String?,
    val noteEn: String,
    val noteTa: String,
    val sourceCode: String,
    val sourceUrl: String
)

data class EligibilityInput(
    val district: String = "Nagapattinam",
    val crop: String = "Paddy",
    val landBracket: String = "1 to 2.5 acres",
    val tenure: String = "I own it",
    val completed: Boolean = false
)

enum class EligibilityMatch {
    ELIGIBLE,       // Displayed as "Topic match · Verify locally"
    CHECK_DETAILS   // Displayed as "Check local notice"
}

data class AgroShop(
    val id: String,
    val name: String,
    val village: String,
    val lat: Double,
    val lng: Double,
    val rating: Double,
    val reviewCount: Int,
    val verified: Boolean,
    val phone: String,
    val updatedLabel: String,
    val products: List<ShopProductPrice>
)

data class ShopProductPrice(
    val id: String,
    val productName: String,
    val category: String, // Seeds, Pesticides
    val packSize: String,
    val price: Int,
    val updatedLabel: String,
    val outdated: Boolean = false
)

data class FarmerMentor(
    val id: String,
    val name: String,
    val cropSpecialty: String,
    val location: String,
    val yearsExperience: Int,
    val rating: Double,
    val avatarKey: String,
    val phone: String
)

data class FarmServiceItem(
    val id: String,
    val serviceType: String, // EQUIPMENT, LABOUR
    val title: String,
    val subtitle: String,
    val rateDisplay: String,
    val distanceKm: Double,
    val availability: String,
    val categoryTag: String,
    val rating: Double,
    val imageKey: String,
    val phone: String
)

fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (r * c * 10).toInt() / 10.0
}
