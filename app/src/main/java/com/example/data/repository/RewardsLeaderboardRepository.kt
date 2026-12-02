package com.example.data.repository

import com.example.core.config.AppConstants
import com.example.core.config.FirestoreCollections
import com.example.core.error.OperationType
import com.example.core.error.handleFirestoreError
import com.example.domain.model.CompetitionAnnouncement
import com.example.domain.model.DailyReward
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.Referral
import com.example.domain.model.ReferralCommission
import com.example.domain.model.WeeklyReward
import com.example.domain.model.XpTransaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class RewardsLeaderboardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    fun observeLeaderboard(periodKey: String): Flow<List<LeaderboardEntry>> = callbackFlow {
        val colPath = "${FirestoreCollections.LEADERBOARDS}/$periodKey/${FirestoreCollections.LEADERBOARD_ENTRIES}"
        val reg = db.collection(FirestoreCollections.LEADERBOARDS)
            .document(periodKey)
            .collection(FirestoreCollections.LEADERBOARD_ENTRIES)
            .whereEqualTo("periodKey", periodKey)
            .orderBy("competitionXp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, colPath, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().mapIndexed { index, d ->
                    LeaderboardEntry(
                        id = d.id,
                        periodKey = d.getString("periodKey") ?: periodKey,
                        periodType = d.getString("periodType") ?: "daily",
                        userId = d.getString("userId") ?: d.id,
                        displayName = d.getString("displayName").orEmpty(),
                        avatarUrl = d.getString("avatarUrl"),
                        competitionXp = d.getLong("competitionXp") ?: 0L,
                        rank = (d.getLong("rank") ?: (index + 1).toLong()).toInt(),
                        winsCount = (d.getLong("winsCount") ?: 0L).toInt(),
                        archived = d.getBoolean("archived") ?: false,
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAnnouncements(): Flow<List<CompetitionAnnouncement>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.COMPETITION_ANNOUNCEMENTS)
            .whereIn("periodType", listOf("daily", "weekly"))
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.COMPETITION_ANNOUNCEMENTS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val winners = (d.get("winnerUserIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    CompetitionAnnouncement(
                        id = d.id,
                        periodKey = d.getString("periodKey").orEmpty(),
                        periodType = d.getString("periodType") ?: "weekly",
                        title = d.getString("title").orEmpty(),
                        announcementDay = d.getString("announcementDay") ?: "Friday",
                        winnerSummary = d.getString("winnerSummary").orEmpty(),
                        winnerUserIds = winners,
                        publishedByAdminId = d.getString("publishedByAdminId").orEmpty(),
                        publishedAt = d.getTimestamp("publishedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeDailyRewards(): Flow<List<DailyReward>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.DAILY_REWARDS)
            .whereIn("status", listOf("scheduled", "active", "settling", "settled"))
            .orderBy("competitionDate", Query.Direction.DESCENDING)
            .limit(7)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.DAILY_REWARDS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val tiers = (d.get("prizeTiersPaisa") as? List<*>)
                        ?.mapNotNull { (it as? Number)?.toLong() }
                        ?: AppConstants.DEFAULT_DAILY_PRIZE_TIERS_PAISA
                    DailyReward(
                        id = d.id,
                        competitionDate = d.getString("competitionDate").orEmpty(),
                        title = d.getString("title").orEmpty(),
                        prizePoolPaisa = d.getLong("prizePoolPaisa") ?: 21_000L,
                        availableBudgetPaisa = d.getLong("availableBudgetPaisa") ?: 21_000L,
                        prizeTiersPaisa = tiers,
                        topWinnersCount = (d.getLong("topWinnersCount") ?: 5L).toInt(),
                        entryFeeXp = (d.getLong("entryFeeXp") ?: 0L).toInt(),
                        status = d.getString("status") ?: "active",
                        startsAt = d.getTimestamp("startsAt"),
                        endsAt = d.getTimestamp("endsAt"),
                        settledAt = d.getTimestamp("settledAt", est),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeWeeklyRewards(): Flow<List<WeeklyReward>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.WEEKLY_REWARDS)
            .whereIn("status", listOf("scheduled", "active", "settling", "settled"))
            .orderBy("weekKey", Query.Direction.DESCENDING)
            .limit(6)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.WEEKLY_REWARDS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val tiers = (d.get("prizeTiersPaisa") as? List<*>)
                        ?.mapNotNull { (it as? Number)?.toLong() }
                        ?: AppConstants.DEFAULT_WEEKLY_PRIZE_TIERS_PAISA
                    WeeklyReward(
                        id = d.id,
                        weekKey = d.getString("weekKey").orEmpty(),
                        title = d.getString("title").orEmpty(),
                        prizePoolPaisa = d.getLong("prizePoolPaisa") ?: 180_000L,
                        availableBudgetPaisa = d.getLong("availableBudgetPaisa") ?: 180_000L,
                        prizeTiersPaisa = tiers,
                        topWinnersCount = (d.getLong("topWinnersCount") ?: 3L).toInt(),
                        minQuizzesRequired = (d.getLong("minQuizzesRequired") ?: 5L).toInt(),
                        announcementDay = d.getString("announcementDay") ?: "Friday",
                        status = d.getString("status") ?: "active",
                        startsAt = d.getTimestamp("startsAt"),
                        endsAt = d.getTimestamp("endsAt"),
                        settledAt = d.getTimestamp("settledAt", est),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeXpTransactions(uid: String): Flow<List<XpTransaction>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.XP_TRANSACTIONS)
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.XP_TRANSACTIONS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    XpTransaction(
                        id = d.id,
                        userId = d.getString("userId") ?: uid,
                        amount = d.getLong("amount") ?: 0L,
                        bucket = d.getString("bucket") ?: "competition_xp",
                        sourceType = d.getString("sourceType") ?: "quiz_win",
                        referenceId = d.getString("referenceId").orEmpty(),
                        countsTowardWeekly = d.getBoolean("countsTowardWeekly") ?: true,
                        balanceAfter = d.getLong("balanceAfter") ?: 0L,
                        createdAt = d.getTimestamp("createdAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeReferralsByReferrer(uid: String): Flow<List<Referral>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.REFERRALS)
            .whereEqualTo("referrerUserId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.REFERRALS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    Referral(
                        id = d.id,
                        referrerUserId = d.getString("referrerUserId") ?: uid,
                        referredUserId = d.getString("referredUserId").orEmpty(),
                        referralCodeUsed = d.getString("referralCodeUsed").orEmpty(),
                        referredMobileVerified = d.getBoolean("referredMobileVerified") ?: false,
                        validQuizzesCompleted = (d.getLong("validQuizzesCompleted") ?: 0L).toInt(),
                        validationDaysRequired = (d.getLong("validationDaysRequired") ?: 7L).toInt(),
                        status = d.getString("status") ?: "pending",
                        rejectionReason = d.getString("rejectionReason"),
                        qualifiedAt = d.getTimestamp("qualifiedAt", est),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeReferralCommissions(uid: String): Flow<List<ReferralCommission>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.REFERRAL_COMMISSIONS)
            .whereEqualTo("referrerUserId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.REFERRAL_COMMISSIONS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    ReferralCommission(
                        id = d.id,
                        referrerUserId = d.getString("referrerUserId") ?: uid,
                        referredUserId = d.getString("referredUserId").orEmpty(),
                        referralId = d.getString("referralId").orEmpty(),
                        sourceTxId = d.getString("sourceTxId").orEmpty(),
                        amountPaisa = d.getLong("amountPaisa") ?: 0L,
                        status = d.getString("status") ?: "pending",
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }
}
