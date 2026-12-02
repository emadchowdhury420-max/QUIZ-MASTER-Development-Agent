package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class XpTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amount: Long = 0L,
    val bucket: String = "competition_xp",
    val sourceType: String = "quiz_win",
    val referenceId: String = "",
    val countsTowardWeekly: Boolean = true,
    val balanceAfter: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val periodKey: String = "",
    val periodType: String = "daily",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val competitionXp: Long = 0L,
    val rank: Int = 1,
    val winsCount: Int = 0,
    val archived: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompetitionAnnouncement(
    @DocumentId val id: String = "",
    val periodKey: String = "",
    val periodType: String = "weekly",
    val title: String = "",
    val announcementDay: String = "Friday",
    val winnerSummary: String = "",
    val winnerUserIds: List<String> = emptyList(),
    val publishedByAdminId: String = "",
    @ServerTimestamp val publishedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyReward(
    @DocumentId val id: String = "",
    val competitionDate: String = "",
    val title: String = "",
    val prizePoolPaisa: Long = 21_000L,
    val availableBudgetPaisa: Long = 21_000L,
    val prizeTiersPaisa: List<Long> = listOf(10_000L, 5_000L, 3_000L, 2_000L, 1_000L),
    val topWinnersCount: Int = 5,
    val entryFeeXp: Int = 0,
    val status: String = "active",
    val startsAt: Timestamp? = null,
    val endsAt: Timestamp? = null,
    val settledAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WeeklyReward(
    @DocumentId val id: String = "",
    val weekKey: String = "",
    val title: String = "",
    val prizePoolPaisa: Long = 180_000L,
    val availableBudgetPaisa: Long = 180_000L,
    val prizeTiersPaisa: List<Long> = listOf(100_000L, 50_000L, 30_000L),
    val topWinnersCount: Int = 3,
    val minQuizzesRequired: Int = 5,
    val announcementDay: String = "Friday",
    val status: String = "active",
    val startsAt: Timestamp? = null,
    val endsAt: Timestamp? = null,
    val settledAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Referral(
    @DocumentId val id: String = "",
    val referrerUserId: String = "",
    val referredUserId: String = "",
    val referralCodeUsed: String = "",
    val referredMobileVerified: Boolean = false,
    val validQuizzesCompleted: Int = 0,
    val validationDaysRequired: Int = 7,
    val status: String = "pending",
    val rejectionReason: String? = null,
    val qualifiedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralCommission(
    @DocumentId val id: String = "",
    val referrerUserId: String = "",
    val referredUserId: String = "",
    val referralId: String = "",
    val sourceTxId: String = "",
    val amountPaisa: Long = 500L,
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Wallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cashRewardsPaisa: Long = 0L,
    val referralCommissionPaisa: Long = 0L,
    val pendingBalancePaisa: Long = 0L,
    val availableBalancePaisa: Long = 0L,
    val totalWithdrawnPaisa: Long = 0L,
    val currency: String = "BDT",
    val frozen: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountPaisa: Long = 10_000L,
    val method: String = "bkash",
    val paymentNumber: String = "",
    val status: String = "pending",
    val transactionId: String? = null,
    val reviewedByAdminId: String? = null,
    val reviewNote: String? = null,
    val paidAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
