package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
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
    val fullName: String = "Arulselvan R",
    val role: String = "FARMER", // FARMER, BUYER, SHOP_OWNER
    val language: String = "en", // en, ta
    val district: String = "Thanjavur",
    val village: String = "Kandiyur",
    val crops: List<String> = listOf("Paddy", "Banana"),
    val landSizeAcres: Double = 2.0,
    val farmerCategory: String = "Marginal farmer",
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
    val dateLabel: String = "14 Sep",
    val note: String = "",
    val season: String = "Samba paddy · Aug – Dec",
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
    val location: String = "Kandiyur, Thanjavur",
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
    val sellerRating: Double = 4.8,
    val sellerVerified: Boolean = true,
    val category: String = "PRODUCE", // PRODUCE, SEEDS, CATTLE, EQUIPMENT
    val title: String = "",
    val priceDisplay: String = "",
    val priceAmount: Double = 0.0,
    val quantity: String = "",
    val quality: String = "Grade A",
    val location: String = "",
    val distanceKm: Double = 1.2,
    val description: String = "",
    val imageKey: String = "tomatoes",
    val status: String = "ACTIVE", // ACTIVE, SOLD
    val visibility: String = "PUBLIC",
    val viewsCount: Int = 0,
    val enquiriesCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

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

// --- Domain Catalog Models (Schemes, Shops, Mentors, Services, Weather/Mandi) ---

data class GovernmentScheme(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val level: String, // State, Central
    val category: String, // Crop, Subsidy, Insurance
    val shortBenefitEn: String,
    val shortBenefitTa: String,
    val fullBenefitEn: String,
    val fullBenefitTa: String,
    val subsidyHighlightEn: String,
    val subsidyHighlightTa: String,
    val daysLeft: Int,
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
    val helplineNumber: String = "1800-180-1551",
    val lastVerifiedLabel: String = "Verified Dec 2026"
)

data class EligibilityInput(
    val district: String = "Thanjavur",
    val crop: String = "Paddy",
    val landBracket: String = "1 to 2.5 acres",
    val tenure: String = "I own it",
    val completed: Boolean = false
)

enum class EligibilityMatch {
    ELIGIBLE,
    CHECK_DETAILS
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
    val availability: String, // Today, Tomorrow
    val categoryTag: String, // Harvest, Weeding, Planting, Tractor, Harvester, Sprayer
    val rating: Double,
    val imageKey: String,
    val phone: String
)

data class WeatherDay(
    val dayLabel: String,
    val tempC: Int,
    val condition: String // RAIN, DRIZZLE, PARTLY_CLOUDY, SUNNY
)

data class MandiCommodity(
    val cropName: String,
    val variety: String,
    val priceDisplay: String,
    val changeLabel: String,
    val trendPoints: List<Float>,
    val unit: String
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
