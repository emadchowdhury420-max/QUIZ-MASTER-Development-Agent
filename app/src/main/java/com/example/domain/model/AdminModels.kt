package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class AdvertisementSettings(
    @DocumentId val id: String = "",
    val providerName: String = "Start.io",
    val bannerEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val rewardedEnabled: Boolean = false,
    val interstitialCooldownSec: Int = 120,
    val maxRewardedAdsPerDay: Int = 0,
    val adUnitConfigNote: String = "Start.io App ID 211152589; Advertica HTML tag unverified",
    val updatedByAdminId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RevenueSnapshot(
    @DocumentId val id: String = "",
    val periodKey: String = "",
    val adRevenuePaisa: Long = 0L,
    val prizeLiabilityPaisa: Long = 0L,
    val referralLiabilityPaisa: Long = 0L,
    val payoutsSettledPaisa: Long = 0L,
    val notes: String? = null,
    val recordedByAdminId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationBroadcast(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val audience: String = "all_users",
    val active: Boolean = true,
    val createdByAdminId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "super_admin",
    val active: Boolean = true,
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorRole: String = "super_admin",
    val action: String = "",
    val targetCollection: String = "",
    val targetDocumentId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val minAgeYears: Int = 18,
    val maintenanceMode: Boolean = false,
    val minWithdrawalPaisa: Long = 10_000L,
    val maxDailyWithdrawalPaisa: Long = 500_000L,
    val referralCommissionPaisa: Long = 500L,
    val xpPerCorrectAnswer: Int = 10,
    val termsVersion: String = "v1.0-2026",
    val updatedByAdminId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
