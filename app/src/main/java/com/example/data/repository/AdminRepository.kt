package com.example.data.repository

import com.example.core.config.AppConstants
import com.example.core.config.FirestoreCollections
import com.example.core.error.OperationType
import com.example.core.error.handleFirestoreError
import com.example.domain.model.AdminAccount
import com.example.domain.model.AdvertisementSettings
import com.example.domain.model.AppSettings
import com.example.domain.model.AuditLog
import com.example.domain.model.CompetitionAnnouncement
import com.example.domain.model.DailyReward
import com.example.domain.model.Question
import com.example.domain.model.QuestionAnswerKey
import com.example.domain.model.QuizAttempt
import com.example.domain.model.QuizCatalogSeed
import com.example.domain.model.QuizModeConfig
import com.example.domain.model.Referral
import com.example.domain.model.RevenueSnapshot
import com.example.domain.model.UserAccount
import com.example.domain.model.WeeklyReward
import com.example.domain.model.WithdrawalRequest
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private suspend fun writeAuditLog(
        actorId: String,
        action: String,
        targetCollection: String,
        targetDocumentId: String,
        summary: String
    ) {
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val payload = mapOf(
            "actorId" to actorId,
            "actorRole" to "super_admin",
            "action" to action.take(80),
            "targetCollection" to targetCollection.take(64),
            "targetDocumentId" to targetDocumentId.take(128),
            "summary" to summary.take(300),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection(FirestoreCollections.AUDIT_LOGS).document(logId).set(payload).await()
    }

    fun observeAllUsers(): Flow<List<UserAccount>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.USERS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.USERS, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { s ->
                    UserAccount(
                        id = s.id,
                        userId = s.getString("userId") ?: s.id,
                        fullName = s.getString("fullName").orEmpty(),
                        email = s.getString("email"),
                        mobileNumber = s.getString("mobileNumber"),
                        mobileVerified = s.getBoolean("mobileVerified") ?: false,
                        accountVerificationStatus = s.getString("accountVerificationStatus") ?: "unverified",
                        role = s.getString("role") ?: "user",
                        status = s.getString("status") ?: "active",
                        age18PlusConfirmed = s.getBoolean("age18PlusConfirmed") ?: false,
                        termsAccepted = s.getBoolean("termsAccepted") ?: false,
                        termsVersion = s.getString("termsVersion") ?: AppConstants.TERMS_VERSION,
                        referralCode = s.getString("referralCode").orEmpty(),
                        referredByUserId = s.getString("referredByUserId"),
                        lastLoginAt = s.getTimestamp("lastLoginAt", est),
                        createdAt = s.getTimestamp("createdAt", est),
                        updatedAt = s.getTimestamp("updatedAt", est)
                    )
                }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observeAllQuestions(): Flow<List<Question>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUESTIONS)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(150)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUESTIONS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val opts = (d.get("optionsBn") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    Question(
                        id = d.id,
                        categoryId = d.getString("categoryId").orEmpty(),
                        subcategoryId = d.getString("subcategoryId"),
                        personalityId = d.getString("personalityId"),
                        promptBn = d.getString("promptBn").orEmpty(),
                        optionsBn = opts,
                        difficulty = d.getString("difficulty") ?: "medium",
                        historicalPeriod = d.getString("historicalPeriod"),
                        sourceReference = d.getString("sourceReference").orEmpty(),
                        status = d.getString("status") ?: "draft",
                        xpReward = (d.getLong("xpReward") ?: 10L).toInt(),
                        timeLimitSeconds = (d.getLong("timeLimitSeconds") ?: 20L).toInt(),
                        active = d.getBoolean("active") ?: true,
                        createdByAdminId = d.getString("createdByAdminId").orEmpty(),
                        approvedByAdminId = d.getString("approvedByAdminId"),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeSubmittedAttempts(): Flow<List<QuizAttempt>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUIZ_ATTEMPTS)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUIZ_ATTEMPTS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val qIds = (d.get("questionIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    @Suppress("UNCHECKED_CAST")
                    val sel = (d.get("selectedOptions") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()
                    QuizAttempt(
                        id = d.id,
                        userId = d.getString("userId").orEmpty(),
                        categoryId = d.getString("categoryId").orEmpty(),
                        subcategoryId = d.getString("subcategoryId"),
                        competitionId = d.getString("competitionId"),
                        mode = d.getString("mode") ?: "quick",
                        status = d.getString("status") ?: "in_progress",
                        questionIds = qIds,
                        selectedOptions = sel,
                        answersCount = (d.getLong("answersCount") ?: 0L).toInt(),
                        timedOut = d.getBoolean("timedOut") ?: false,
                        durationSeconds = (d.getLong("durationSeconds") ?: 0L).toInt(),
                        expiresAt = d.getTimestamp("expiresAt"),
                        startedAt = d.getTimestamp("startedAt", est),
                        submittedAt = d.getTimestamp("submittedAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.WITHDRAWALS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.WITHDRAWALS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    WithdrawalRequest(
                        id = d.id,
                        userId = d.getString("userId").orEmpty(),
                        amountPaisa = d.getLong("amountPaisa") ?: 0L,
                        method = d.getString("method") ?: "bkash",
                        paymentNumber = d.getString("paymentNumber").orEmpty(),
                        status = d.getString("status") ?: "pending",
                        transactionId = d.getString("transactionId"),
                        reviewedByAdminId = d.getString("reviewedByAdminId"),
                        reviewNote = d.getString("reviewNote"),
                        paidAt = d.getTimestamp("paidAt", est),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAllReferrals(): Flow<List<Referral>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.REFERRALS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.REFERRALS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    Referral(
                        id = d.id,
                        referrerUserId = d.getString("referrerUserId").orEmpty(),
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

    fun observeRevenueSnapshots(): Flow<List<RevenueSnapshot>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.REVENUE_SNAPSHOTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.REVENUE_SNAPSHOTS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    RevenueSnapshot(
                        id = d.id,
                        periodKey = d.getString("periodKey").orEmpty(),
                        adRevenuePaisa = d.getLong("adRevenuePaisa") ?: 0L,
                        prizeLiabilityPaisa = d.getLong("prizeLiabilityPaisa") ?: 0L,
                        referralLiabilityPaisa = d.getLong("referralLiabilityPaisa") ?: 0L,
                        payoutsSettledPaisa = d.getLong("payoutsSettledPaisa") ?: 0L,
                        notes = d.getString("notes"),
                        recordedByAdminId = d.getString("recordedByAdminId").orEmpty(),
                        createdAt = d.getTimestamp("createdAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAuditLogs(): Flow<List<AuditLog>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.AUDIT_LOGS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.AUDIT_LOGS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    AuditLog(
                        id = d.id,
                        actorId = d.getString("actorId").orEmpty(),
                        actorRole = d.getString("actorRole") ?: "super_admin",
                        action = d.getString("action").orEmpty(),
                        targetCollection = d.getString("targetCollection").orEmpty(),
                        targetDocumentId = d.getString("targetDocumentId").orEmpty(),
                        summary = d.getString("summary").orEmpty(),
                        createdAt = d.getTimestamp("createdAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdmins(): Flow<List<AdminAccount>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.ADMINS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.ADMINS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    AdminAccount(
                        id = d.id,
                        userId = d.getString("userId") ?: d.id,
                        email = d.getString("email").orEmpty(),
                        role = d.getString("role") ?: "moderator",
                        active = d.getBoolean("active") ?: false,
                        grantedBy = d.getString("grantedBy").orEmpty(),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun publishFullSeedCatalog(adminId: String): Result<Unit> {
        return try {
            // Stage 1: Modes, 20 Categories, Global Settings, Ad Settings, Daily & Weekly Rewards
            val stage1 = db.batch()
            QuizCatalogSeed.defaultModes(adminId).forEach { mode ->
                val data = mapOf(
                    "modeKey" to mode.modeKey,
                    "title" to mode.title,
                    "titleBn" to mode.titleBn,
                    "description" to mode.description,
                    "questionCount" to mode.questionCount,
                    "timePerQuestionSeconds" to mode.timePerQuestionSeconds,
                    "xpPerCorrect" to mode.xpPerCorrect,
                    "revealAnswersDuringQuiz" to mode.revealAnswersDuringQuiz,
                    "competitive" to mode.competitive,
                    "sortOrder" to mode.sortOrder,
                    "active" to mode.active,
                    "updatedByAdminId" to adminId,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stage1.set(db.collection(FirestoreCollections.QUIZ_MODES).document(mode.id), data)
            }

            QuizCatalogSeed.defaultCategories.forEach { cat ->
                val data = mapOf(
                    "slug" to cat.slug,
                    "title" to cat.title,
                    "titleBn" to cat.titleBn,
                    "description" to cat.description,
                    "iconKey" to cat.iconKey,
                    "accentHex" to cat.accentHex,
                    "sortOrder" to cat.sortOrder,
                    "active" to cat.active,
                    "questionCount" to cat.questionCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stage1.set(db.collection(FirestoreCollections.QUIZ_CATEGORIES).document(cat.id), data)
            }

            stage1.set(
                db.collection(FirestoreCollections.APP_SETTINGS).document(AppConstants.GLOBAL_SETTINGS_DOC_ID),
                mapOf(
                    "minAgeYears" to 18,
                    "maintenanceMode" to false,
                    "minWithdrawalPaisa" to AppConstants.DEFAULT_MIN_WITHDRAWAL_PAISA,
                    "maxDailyWithdrawalPaisa" to AppConstants.DEFAULT_MAX_DAILY_WITHDRAWAL_PAISA,
                    "referralCommissionPaisa" to AppConstants.DEFAULT_REFERRAL_COMMISSION_PAISA,
                    "xpPerCorrectAnswer" to 10,
                    "termsVersion" to AppConstants.TERMS_VERSION,
                    "updatedByAdminId" to adminId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            stage1.set(
                db.collection(FirestoreCollections.ADVERTISEMENT_SETTINGS).document(AppConstants.DEFAULT_AD_CONFIG_DOC_ID),
                mapOf(
                    "providerName" to "Start.io",
                    "bannerEnabled" to true,
                    "interstitialEnabled" to true,
                    "rewardedEnabled" to false,
                    "interstitialCooldownSec" to 120,
                    "maxRewardedAdsPerDay" to 0,
                    "adUnitConfigNote" to "Start.io App ID 211152589; Advertica HTML tag unverified",
                    "updatedByAdminId" to adminId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val compDate = AppConstants.currentCompetitionDate()
            val nowTs = Timestamp(Date())
            val endDaily = Timestamp(Date(System.currentTimeMillis() + 86_400_000L))
            stage1.set(
                db.collection(FirestoreCollections.DAILY_REWARDS).document("daily_$compDate"),
                mapOf(
                    "competitionDate" to compDate,
                    "title" to "Daily Leaderboard Rewards ($compDate)",
                    "prizePoolPaisa" to 21_000L,
                    "availableBudgetPaisa" to 21_000L,
                    "prizeTiersPaisa" to AppConstants.DEFAULT_DAILY_PRIZE_TIERS_PAISA,
                    "topWinnersCount" to 5,
                    "entryFeeXp" to 0,
                    "status" to "active",
                    "startsAt" to nowTs,
                    "endsAt" to endDaily,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val weekKey = AppConstants.currentWeekShortKey()
            val endWeekly = Timestamp(Date(System.currentTimeMillis() + 7L * 86_400_000L))
            stage1.set(
                db.collection(FirestoreCollections.WEEKLY_REWARDS).document("weekly_$weekKey"),
                mapOf(
                    "weekKey" to weekKey,
                    "title" to "Weekly Championship ($weekKey)",
                    "prizePoolPaisa" to 180_000L,
                    "availableBudgetPaisa" to 180_000L,
                    "prizeTiersPaisa" to AppConstants.DEFAULT_WEEKLY_PRIZE_TIERS_PAISA,
                    "topWinnersCount" to 3,
                    "minQuizzesRequired" to 5,
                    "announcementDay" to "Friday",
                    "status" to "active",
                    "startsAt" to nowTs,
                    "endsAt" to endWeekly,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            stage1.commit().await()

            // Stage 2: Subcategories (after categories exist for rule exists(...) check)
            val stage2 = db.batch()
            QuizCatalogSeed.defaultSubcategories.forEach { sub ->
                stage2.set(
                    db.collection(FirestoreCollections.QUIZ_SUBCATEGORIES).document(sub.id),
                    mapOf(
                        "categoryId" to sub.categoryId,
                        "title" to sub.title,
                        "titleBn" to sub.titleBn,
                        "description" to sub.description,
                        "sortOrder" to sub.sortOrder,
                        "active" to sub.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            QuizCatalogSeed.defaultPersonalities.forEach { p ->
                val map = mutableMapOf<String, Any>(
                    "nameBn" to p.nameBn,
                    "nameEn" to p.nameEn,
                    "categoryId" to p.categoryId,
                    "subcategoryId" to p.subcategoryId,
                    "periodLabel" to p.periodLabel,
                    "roleSummary" to p.roleSummary,
                    "verifiedContext" to p.verifiedContext,
                    "sourceReference" to p.sourceReference,
                    "sortOrder" to p.sortOrder,
                    "active" to p.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                p.disputedNotes?.let { map["disputedNotes"] = it }
                stage2.set(db.collection(FirestoreCollections.HISTORICAL_PERSONALITIES).document(p.id), map)
            }
            QuizCatalogSeed.defaultQuestionBank(adminId).forEach { bundle ->
                val q = bundle.question
                val qMap = mutableMapOf<String, Any>(
                    "categoryId" to q.categoryId,
                    "promptBn" to q.promptBn,
                    "optionsBn" to q.optionsBn,
                    "difficulty" to q.difficulty,
                    "sourceReference" to q.sourceReference,
                    "status" to q.status,
                    "xpReward" to q.xpReward,
                    "timeLimitSeconds" to q.timeLimitSeconds,
                    "active" to q.active,
                    "createdByAdminId" to adminId,
                    "approvedByAdminId" to adminId,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                q.subcategoryId?.let { qMap["subcategoryId"] = it }
                q.personalityId?.let { qMap["personalityId"] = it }
                q.historicalPeriod?.let { qMap["historicalPeriod"] = it }
                stage2.set(db.collection(FirestoreCollections.QUESTIONS).document(bundle.id), qMap)
            }
            stage2.commit().await()

            // Stage 3: Isolated Question Answer Keys (after questions exist)
            val stage3 = db.batch()
            QuizCatalogSeed.defaultQuestionBank(adminId).forEach { bundle ->
                val key = bundle.answerKey
                stage3.set(
                    db.collection(FirestoreCollections.QUESTION_ANSWER_KEYS).document(bundle.id),
                    mapOf(
                        "questionId" to bundle.id,
                        "correctOptionIndex" to key.correctOptionIndex,
                        "explanationBn" to key.explanationBn,
                        "sourceReference" to key.sourceReference,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            stage3.commit().await()

            writeAuditLog(
                actorId = adminId,
                action = "seed_catalog",
                targetCollection = FirestoreCollections.QUESTIONS,
                targetDocumentId = "catalog_seed_49",
                summary = "Published 5 quiz modes, 20 categories, 21 personalities, and 49 sourced Bangla questions."
            )
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, FirestoreCollections.QUESTIONS, auth))
        }
    }

    suspend fun createOrPublishQuestion(
        adminId: String,
        categoryId: String,
        promptBn: String,
        optionsBn: List<String>,
        correctOptionIndex: Int,
        explanationBn: String,
        difficulty: String,
        sourceReference: String,
        xpReward: Int,
        timeLimitSeconds: Int,
        status: String = "published"
    ): Result<Unit> {
        if (optionsBn.size != 4 || optionsBn.any { it.isBlank() }) {
            return Result.failure(IllegalArgumentException("All 4 answer options are required."))
        }
        val qId = "q_custom_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        return try {
            db.collection(FirestoreCollections.QUESTIONS).document(qId).set(
                mapOf(
                    "categoryId" to categoryId,
                    "promptBn" to promptBn.trim(),
                    "optionsBn" to optionsBn.map { it.trim() },
                    "difficulty" to difficulty,
                    "sourceReference" to sourceReference.trim(),
                    "status" to status,
                    "xpReward" to xpReward.coerceIn(1, 1000),
                    "timeLimitSeconds" to timeLimitSeconds.coerceIn(5, 300),
                    "active" to true,
                    "createdByAdminId" to adminId,
                    "approvedByAdminId" to adminId,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection(FirestoreCollections.QUESTION_ANSWER_KEYS).document(qId).set(
                mapOf(
                    "questionId" to qId,
                    "correctOptionIndex" to correctOptionIndex.coerceIn(0, 3),
                    "explanationBn" to explanationBn.trim(),
                    "sourceReference" to sourceReference.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            writeAuditLog(adminId, "publish_question", FirestoreCollections.QUESTIONS, qId, "Published question in $categoryId")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.CREATE, "${FirestoreCollections.QUESTIONS}/$qId", auth))
        }
    }

    suspend fun updateQuizMode(adminId: String, mode: QuizModeConfig): Result<Unit> {
        return try {
            db.collection(FirestoreCollections.QUIZ_MODES).document(mode.id).update(
                mapOf(
                    "title" to mode.title.trim(),
                    "titleBn" to mode.titleBn.trim(),
                    "description" to mode.description.trim(),
                    "questionCount" to mode.questionCount.coerceIn(1, 100),
                    "timePerQuestionSeconds" to mode.timePerQuestionSeconds.coerceIn(5, 300),
                    "xpPerCorrect" to mode.xpPerCorrect.coerceIn(1, 1000),
                    "revealAnswersDuringQuiz" to mode.revealAnswersDuringQuiz,
                    "competitive" to mode.competitive,
                    "sortOrder" to mode.sortOrder,
                    "active" to mode.active,
                    "updatedByAdminId" to adminId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(adminId, "update_quiz_mode", FirestoreCollections.QUIZ_MODES, mode.id, "Updated mode ${mode.modeKey}: ${mode.questionCount}Q, ${mode.xpPerCorrect}XP")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.UPDATE, "${FirestoreCollections.QUIZ_MODES}/${mode.id}", auth))
        }
    }

    suspend fun scoreAndVerifySubmittedAttempt(adminId: String, attempt: QuizAttempt): Result<Int> {
        return try {
            val resultId = "res_${attempt.id}"
            val existingResult = db.collection(FirestoreCollections.QUIZ_RESULTS).document(resultId).get().await()
            if (existingResult.exists()) {
                return Result.failure(IllegalStateException("Attempt ${attempt.id} has already been verified and scored."))
            }

            var correct = 0
            val explanations = mutableListOf<String>()
            attempt.questionIds.forEachIndexed { idx, qId ->
                val keySnap = db.collection(FirestoreCollections.QUESTION_ANSWER_KEYS).document(qId).get().await()
                if (keySnap.exists()) {
                    val correctIdx = (keySnap.getLong("correctOptionIndex") ?: -1L).toInt()
                    val selectedIdx = attempt.selectedOptions.getOrNull(idx) ?: -1
                    if (selectedIdx == correctIdx) correct++
                    val exp = keySnap.getString("explanationBn").orEmpty()
                    if (exp.isNotBlank()) explanations.add(exp)
                }
            }
            val total = attempt.questionIds.size.coerceAtLeast(1)
            val incorrect = (total - correct).coerceAtLeast(0)
            val accuracy = ((correct * 100.0) / total).toInt().coerceIn(0, 100)
            val xpPerCorrect = when (attempt.mode) {
                "daily" -> 12
                "challenge" -> 15
                "premium" -> 18
                "special_championship" -> 25
                else -> 10
            }
            val xpAwarded = correct * xpPerCorrect

            val profileSnap = db.collection(FirestoreCollections.USER_PROFILES).document(attempt.userId).get().await()
            val prevDaily = profileSnap.getLong("dailyXp") ?: 0L
            val prevWeekly = profileSnap.getLong("weeklyXp") ?: 0L
            val prevTotal = profileSnap.getLong("totalXp") ?: 0L
            val prevQuizzes = (profileSnap.getLong("quizzesCompleted") ?: 0L).toInt()
            val displayName = profileSnap.getString("displayName") ?: "Quiz Player"

            val newDaily = prevDaily + xpAwarded
            val newWeekly = prevWeekly + xpAwarded
            val newTotal = prevTotal + xpAwarded

            val batch = db.batch()
            batch.set(
                db.collection(FirestoreCollections.QUIZ_RESULTS).document(resultId),
                mapOf(
                    "attemptId" to attempt.id,
                    "userId" to attempt.userId,
                    "categoryId" to attempt.categoryId,
                    "mode" to attempt.mode,
                    "totalQuestions" to total,
                    "correctCount" to correct,
                    "incorrectCount" to incorrect,
                    "accuracyPercent" to accuracy,
                    "xpAwarded" to xpAwarded,
                    "cashRewardPaisa" to 0L,
                    "explanationSummaries" to explanations.take(50),
                    "verifiedByServer" to true,
                    "verifiedAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection(FirestoreCollections.QUIZ_ATTEMPTS).document(attempt.id),
                mapOf(
                    "status" to "verified",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txId = "xp_${attempt.id}"
            batch.set(
                db.collection(FirestoreCollections.XP_TRANSACTIONS).document(txId),
                mapOf(
                    "userId" to attempt.userId,
                    "amount" to xpAwarded.toLong(),
                    "bucket" to "competition_xp",
                    "sourceType" to "quiz_win",
                    "referenceId" to attempt.id,
                    "countsTowardWeekly" to true,
                    "balanceAfter" to newTotal,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection(FirestoreCollections.USER_PROFILES).document(attempt.userId),
                mapOf(
                    "dailyXp" to newDaily,
                    "weeklyXp" to newWeekly,
                    "totalXp" to newTotal,
                    "currentLevel" to (1 + (newTotal / 500L).toInt()),
                    "quizzesCompleted" to (prevQuizzes + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val dailyKey = AppConstants.currentDailyPeriodKey()
            val weeklyKey = AppConstants.currentWeeklyPeriodKey()
            batch.set(
                db.collection(FirestoreCollections.LEADERBOARDS).document(dailyKey)
                    .collection(FirestoreCollections.LEADERBOARD_ENTRIES).document(attempt.userId),
                mapOf(
                    "periodKey" to dailyKey,
                    "periodType" to "daily",
                    "userId" to attempt.userId,
                    "displayName" to displayName,
                    "competitionXp" to newDaily,
                    "rank" to 1,
                    "winsCount" to (prevQuizzes + 1),
                    "archived" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection(FirestoreCollections.LEADERBOARDS).document(weeklyKey)
                    .collection(FirestoreCollections.LEADERBOARD_ENTRIES).document(attempt.userId),
                mapOf(
                    "periodKey" to weeklyKey,
                    "periodType" to "weekly",
                    "userId" to attempt.userId,
                    "displayName" to displayName,
                    "competitionXp" to newWeekly,
                    "rank" to 1,
                    "winsCount" to (prevQuizzes + 1),
                    "archived" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            writeAuditLog(adminId, "verify_quiz_attempt", FirestoreCollections.QUIZ_RESULTS, resultId, "Verified attempt ${attempt.id}: $correct/$total, +$xpAwarded XP")
            Result.success(xpAwarded)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, "${FirestoreCollections.QUIZ_ATTEMPTS}/${attempt.id}", auth))
        }
    }

    suspend fun updateUserStatus(
        adminId: String,
        targetUser: UserAccount,
        newStatus: String,
        newVerificationStatus: String,
        mobileVerified: Boolean
    ): Result<Unit> {
        return try {
            db.collection(FirestoreCollections.USERS).document(targetUser.userId).update(
                mapOf(
                    "status" to newStatus,
                    "accountVerificationStatus" to newVerificationStatus,
                    "mobileVerified" to mobileVerified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(adminId, "update_user_status", FirestoreCollections.USERS, targetUser.userId, "Set status=$newStatus, verified=$newVerificationStatus")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.UPDATE, "${FirestoreCollections.USERS}/${targetUser.userId}", auth))
        }
    }

    suspend fun awardUserCashReward(
        adminId: String,
        targetUserId: String,
        amountPaisa: Long,
        reason: String
    ): Result<Unit> {
        if (amountPaisa <= 0L) return Result.failure(IllegalArgumentException("Reward amount must be positive."))
        return try {
            val walletRef = db.collection(FirestoreCollections.WALLETS).document(targetUserId)
            val snap = walletRef.get().await()
            if (!snap.exists()) {
                walletRef.set(
                    mapOf(
                        "userId" to targetUserId,
                        "cashRewardsPaisa" to amountPaisa,
                        "referralCommissionPaisa" to 0L,
                        "pendingBalancePaisa" to 0L,
                        "availableBalancePaisa" to amountPaisa,
                        "totalWithdrawnPaisa" to 0L,
                        "currency" to AppConstants.CURRENCY_CODE,
                        "frozen" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val curCash = snap.getLong("cashRewardsPaisa") ?: 0L
                val curAvail = snap.getLong("availableBalancePaisa") ?: 0L
                walletRef.update(
                    mapOf(
                        "cashRewardsPaisa" to (curCash + amountPaisa),
                        "availableBalancePaisa" to (curAvail + amountPaisa),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeAuditLog(adminId, "credit_cash_reward", FirestoreCollections.WALLETS, targetUserId, "Credited ${AppConstants.formatBdt(amountPaisa)}: $reason")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, "${FirestoreCollections.WALLETS}/$targetUserId", auth))
        }
    }

    suspend fun reviewAndSettleWithdrawal(
        adminId: String,
        withdrawal: WithdrawalRequest,
        newStatus: String,
        transactionId: String?,
        reviewNote: String?
    ): Result<Unit> {
        if (newStatus !in listOf("approved", "processing", "paid", "rejected")) {
            return Result.failure(IllegalArgumentException("Unsupported withdrawal status: $newStatus"))
        }
        if (newStatus == "paid" && transactionId.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Transaction ID is required when marking payout as Paid."))
        }
        return try {
            val wdRef = db.collection(FirestoreCollections.WITHDRAWALS).document(withdrawal.id)
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "reviewedByAdminId" to adminId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            transactionId?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["transactionId"] = it }
            reviewNote?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["reviewNote"] = it }
            if (newStatus == "paid") {
                updates["paidAt"] = FieldValue.serverTimestamp()
            }

            if (newStatus == "paid") {
                val walletRef = db.collection(FirestoreCollections.WALLETS).document(withdrawal.userId)
                val walletSnap = walletRef.get().await()
                val curAvail = walletSnap.getLong("availableBalancePaisa") ?: 0L
                val curWithdrawn = walletSnap.getLong("totalWithdrawnPaisa") ?: 0L
                if (curAvail < withdrawal.amountPaisa) {
                    return Result.failure(IllegalStateException("User wallet available balance is lower than payout amount."))
                }
                val batch = db.batch()
                batch.update(wdRef, updates)
                batch.update(
                    walletRef,
                    mapOf(
                        "availableBalancePaisa" to (curAvail - withdrawal.amountPaisa),
                        "totalWithdrawnPaisa" to (curWithdrawn + withdrawal.amountPaisa),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                wdRef.update(updates).await()
            }

            writeAuditLog(
                adminId,
                "withdrawal_$newStatus",
                FirestoreCollections.WITHDRAWALS,
                withdrawal.id,
                "${withdrawal.method.uppercase()} ${AppConstants.formatBdt(withdrawal.amountPaisa)} -> $newStatus"
            )
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.UPDATE, "${FirestoreCollections.WITHDRAWALS}/${withdrawal.id}", auth))
        }
    }

    suspend fun qualifyAndCreditReferral(
        adminId: String,
        referral: Referral,
        approve: Boolean,
        rejectionReason: String?
    ): Result<Unit> {
        return try {
            if (approve) {
                val commissionPaisa = AppConstants.DEFAULT_REFERRAL_COMMISSION_PAISA // ৳5
                val commId = "comm_${referral.id}"
                val walletRef = db.collection(FirestoreCollections.WALLETS).document(referral.referrerUserId)
                val walletSnap = walletRef.get().await()

                val batch = db.batch()
                batch.update(
                    db.collection(FirestoreCollections.REFERRALS).document(referral.id),
                    mapOf(
                        "referredMobileVerified" to true,
                        "validQuizzesCompleted" to maxOf(referral.validQuizzesCompleted, AppConstants.REFERRAL_MIN_VALID_QUIZZES),
                        "validationDaysRequired" to AppConstants.REFERRAL_VALIDATION_DAYS,
                        "status" to "qualified",
                        "qualifiedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection(FirestoreCollections.REFERRAL_COMMISSIONS).document(commId),
                    mapOf(
                        "referrerUserId" to referral.referrerUserId,
                        "referredUserId" to referral.referredUserId,
                        "referralId" to referral.id,
                        "sourceTxId" to "admin_$commId",
                        "amountPaisa" to commissionPaisa,
                        "status" to "credited",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (!walletSnap.exists()) {
                    batch.set(
                        walletRef,
                        mapOf(
                            "userId" to referral.referrerUserId,
                            "cashRewardsPaisa" to 0L,
                            "referralCommissionPaisa" to commissionPaisa,
                            "pendingBalancePaisa" to 0L,
                            "availableBalancePaisa" to commissionPaisa,
                            "totalWithdrawnPaisa" to 0L,
                            "currency" to AppConstants.CURRENCY_CODE,
                            "frozen" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val curComm = walletSnap.getLong("referralCommissionPaisa") ?: 0L
                    val curAvail = walletSnap.getLong("availableBalancePaisa") ?: 0L
                    batch.update(
                        walletRef,
                        mapOf(
                            "referralCommissionPaisa" to (curComm + commissionPaisa),
                            "availableBalancePaisa" to (curAvail + commissionPaisa),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                // Referral XP bonus NEVER counts toward weekly competition leaderboard
                val refProfileSnap = db.collection(FirestoreCollections.USER_PROFILES).document(referral.referrerUserId).get().await()
                val curRefXp = refProfileSnap.getLong("referralXp") ?: 0L
                val curTotalXp = refProfileSnap.getLong("totalXp") ?: 0L
                batch.set(
                    db.collection(FirestoreCollections.XP_TRANSACTIONS).document("xp_$commId"),
                    mapOf(
                        "userId" to referral.referrerUserId,
                        "amount" to 25L,
                        "bucket" to "referral_xp",
                        "sourceType" to "referral_bonus",
                        "referenceId" to referral.id,
                        "countsTowardWeekly" to false,
                        "balanceAfter" to (curTotalXp + 25L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    db.collection(FirestoreCollections.USER_PROFILES).document(referral.referrerUserId),
                    mapOf(
                        "referralXp" to (curRefXp + 25L),
                        "totalXp" to (curTotalXp + 25L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                writeAuditLog(adminId, "qualify_referral", FirestoreCollections.REFERRALS, referral.id, "Qualified referral & credited ৳5")
            } else {
                db.collection(FirestoreCollections.REFERRALS).document(referral.id).update(
                    mapOf(
                        "status" to "rejected",
                        "rejectionReason" to (rejectionReason?.trim()?.take(120) ?: "Failed 7-day/verification validation"),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(adminId, "reject_referral", FirestoreCollections.REFERRALS, referral.id, "Rejected referral: ${rejectionReason ?: "invalid"}")
            }
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, "${FirestoreCollections.REFERRALS}/${referral.id}", auth))
        }
    }

    suspend fun publishAnnouncement(
        adminId: String,
        periodType: String,
        periodKey: String,
        title: String,
        winnerSummary: String
    ): Result<Unit> {
        val annId = "ann_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        return try {
            db.collection(FirestoreCollections.COMPETITION_ANNOUNCEMENTS).document(annId).set(
                mapOf(
                    "periodKey" to periodKey.trim(),
                    "periodType" to periodType,
                    "title" to title.trim(),
                    "announcementDay" to "Friday",
                    "winnerSummary" to winnerSummary.trim(),
                    "winnerUserIds" to emptyList<String>(),
                    "publishedByAdminId" to adminId,
                    "publishedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(adminId, "publish_announcement", FirestoreCollections.COMPETITION_ANNOUNCEMENTS, annId, "Published $periodType announcement")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.CREATE, FirestoreCollections.COMPETITION_ANNOUNCEMENTS, auth))
        }
    }

    suspend fun saveDailyOrWeeklyBudget(
        adminId: String,
        isWeekly: Boolean,
        prizeTiersPaisa: List<Long>,
        availableBudgetPaisa: Long
    ): Result<Unit> {
        val pool = prizeTiersPaisa.sum()
        if (availableBudgetPaisa < pool) {
            return Result.failure(IllegalArgumentException("Available budget (${AppConstants.formatBdt(availableBudgetPaisa)}) must cover full prize pool (${AppConstants.formatBdt(pool)})."))
        }
        val nowTs = Timestamp(Date())
        return try {
            if (isWeekly) {
                val wk = AppConstants.currentWeekShortKey()
                db.collection(FirestoreCollections.WEEKLY_REWARDS).document("weekly_$wk").set(
                    mapOf(
                        "weekKey" to wk,
                        "title" to "Weekly Championship ($wk)",
                        "prizePoolPaisa" to pool,
                        "availableBudgetPaisa" to availableBudgetPaisa,
                        "prizeTiersPaisa" to prizeTiersPaisa,
                        "topWinnersCount" to prizeTiersPaisa.size,
                        "minQuizzesRequired" to 5,
                        "announcementDay" to "Friday",
                        "status" to "active",
                        "startsAt" to nowTs,
                        "endsAt" to Timestamp(Date(System.currentTimeMillis() + 7L * 86_400_000L)),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(adminId, "update_weekly_rewards", FirestoreCollections.WEEKLY_REWARDS, "weekly_$wk", "Updated weekly pool to ${AppConstants.formatBdt(pool)}")
            } else {
                val dt = AppConstants.currentCompetitionDate()
                db.collection(FirestoreCollections.DAILY_REWARDS).document("daily_$dt").set(
                    mapOf(
                        "competitionDate" to dt,
                        "title" to "Daily Leaderboard Rewards ($dt)",
                        "prizePoolPaisa" to pool,
                        "availableBudgetPaisa" to availableBudgetPaisa,
                        "prizeTiersPaisa" to prizeTiersPaisa,
                        "topWinnersCount" to prizeTiersPaisa.size,
                        "entryFeeXp" to 0,
                        "status" to "active",
                        "startsAt" to nowTs,
                        "endsAt" to Timestamp(Date(System.currentTimeMillis() + 86_400_000L)),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(adminId, "update_daily_rewards", FirestoreCollections.DAILY_REWARDS, "daily_$dt", "Updated daily pool to ${AppConstants.formatBdt(pool)}")
            }
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, FirestoreCollections.DAILY_REWARDS, auth))
        }
    }

    suspend fun saveAdvertisementSettings(adminId: String, settings: AdvertisementSettings): Result<Unit> {
        return try {
            db.collection(FirestoreCollections.ADVERTISEMENT_SETTINGS).document(AppConstants.DEFAULT_AD_CONFIG_DOC_ID)
                .set(
                    mapOf(
                        "providerName" to settings.providerName.trim(),
                        "bannerEnabled" to settings.bannerEnabled,
                        "interstitialEnabled" to settings.interstitialEnabled,
                        "rewardedEnabled" to false, // Strictly disabled: never reward ad clicks/impressions
                        "interstitialCooldownSec" to settings.interstitialCooldownSec.coerceIn(30, 3600),
                        "maxRewardedAdsPerDay" to 0,
                        "adUnitConfigNote" to settings.adUnitConfigNote.take(200),
                        "updatedByAdminId" to adminId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            writeAuditLog(adminId, "update_ad_settings", FirestoreCollections.ADVERTISEMENT_SETTINGS, AppConstants.DEFAULT_AD_CONFIG_DOC_ID, "Banner=${settings.bannerEnabled}, Interstitial=${settings.interstitialEnabled}")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.UPDATE, FirestoreCollections.ADVERTISEMENT_SETTINGS, auth))
        }
    }

    suspend fun recordRevenueSnapshot(
        adminId: String,
        periodKey: String,
        adRevenuePaisa: Long,
        prizeLiabilityPaisa: Long,
        referralLiabilityPaisa: Long,
        payoutsSettledPaisa: Long,
        notes: String?
    ): Result<Unit> {
        val snapId = "rev_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val payload = mutableMapOf<String, Any>(
            "periodKey" to periodKey.trim(),
            "adRevenuePaisa" to adRevenuePaisa.coerceAtLeast(0L),
            "prizeLiabilityPaisa" to prizeLiabilityPaisa.coerceAtLeast(0L),
            "referralLiabilityPaisa" to referralLiabilityPaisa.coerceAtLeast(0L),
            "payoutsSettledPaisa" to payoutsSettledPaisa.coerceAtLeast(0L),
            "recordedByAdminId" to adminId,
            "createdAt" to FieldValue.serverTimestamp()
        )
        notes?.trim()?.takeIf { it.isNotEmpty() }?.let { payload["notes"] = it.take(300) }
        return try {
            db.collection(FirestoreCollections.REVENUE_SNAPSHOTS).document(snapId).set(payload).await()
            writeAuditLog(adminId, "record_revenue_snapshot", FirestoreCollections.REVENUE_SNAPSHOTS, snapId, "Recorded $periodKey revenue analytics")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.CREATE, FirestoreCollections.REVENUE_SNAPSHOTS, auth))
        }
    }

    suspend fun broadcastNotification(
        adminId: String,
        title: String,
        message: String,
        audience: String
    ): Result<Unit> {
        val id = "notif_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        return try {
            db.collection(FirestoreCollections.NOTIFICATIONS).document(id).set(
                mapOf(
                    "title" to title.trim(),
                    "message" to message.trim(),
                    "audience" to audience,
                    "active" to true,
                    "createdByAdminId" to adminId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(adminId, "broadcast_notification", FirestoreCollections.NOTIFICATIONS, id, "Sent notification: ${title.take(60)}")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.CREATE, FirestoreCollections.NOTIFICATIONS, auth))
        }
    }

    suspend fun saveAppSettings(adminId: String, settings: AppSettings): Result<Unit> {
        return try {
            db.collection(FirestoreCollections.APP_SETTINGS).document(AppConstants.GLOBAL_SETTINGS_DOC_ID).set(
                mapOf(
                    "minAgeYears" to settings.minAgeYears.coerceIn(18, 21),
                    "maintenanceMode" to settings.maintenanceMode,
                    "minWithdrawalPaisa" to settings.minWithdrawalPaisa.coerceAtLeast(10_000L),
                    "maxDailyWithdrawalPaisa" to maxOf(settings.maxDailyWithdrawalPaisa, settings.minWithdrawalPaisa),
                    "referralCommissionPaisa" to settings.referralCommissionPaisa.coerceIn(0L, 100_000L),
                    "xpPerCorrectAnswer" to settings.xpPerCorrectAnswer.coerceIn(1, 500),
                    "termsVersion" to settings.termsVersion.trim(),
                    "updatedByAdminId" to adminId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(adminId, "update_app_settings", FirestoreCollections.APP_SETTINGS, AppConstants.GLOBAL_SETTINGS_DOC_ID, "Updated global app settings")
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, FirestoreCollections.APP_SETTINGS, auth))
        }
    }
}
