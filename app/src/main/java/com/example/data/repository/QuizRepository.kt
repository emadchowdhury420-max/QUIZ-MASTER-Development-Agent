package com.example.data.repository

import com.example.core.config.AppConstants
import com.example.core.config.FirestoreCollections
import com.example.core.error.OperationType
import com.example.core.error.handleFirestoreError
import com.example.domain.model.AdvertisementSettings
import com.example.domain.model.AppSettings
import com.example.domain.model.HistoricalPersonality
import com.example.domain.model.NotificationBroadcast
import com.example.domain.model.Question
import com.example.domain.model.QuizAttempt
import com.example.domain.model.QuizCategory
import com.example.domain.model.QuizModeConfig
import com.example.domain.model.QuizResult
import com.example.domain.model.QuizSubcategory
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

class QuizRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    fun observeActiveQuizModes(): Flow<List<QuizModeConfig>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUIZ_MODES)
            .whereEqualTo("active", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUIZ_MODES, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { d ->
                    QuizModeConfig(
                        id = d.id,
                        modeKey = d.getString("modeKey") ?: d.id,
                        title = d.getString("title").orEmpty(),
                        titleBn = d.getString("titleBn").orEmpty(),
                        description = d.getString("description").orEmpty(),
                        questionCount = (d.getLong("questionCount") ?: 5L).toInt(),
                        timePerQuestionSeconds = (d.getLong("timePerQuestionSeconds") ?: 20L).toInt(),
                        xpPerCorrect = (d.getLong("xpPerCorrect") ?: 10L).toInt(),
                        revealAnswersDuringQuiz = d.getBoolean("revealAnswersDuringQuiz") ?: false,
                        competitive = d.getBoolean("competitive") ?: true,
                        sortOrder = (d.getLong("sortOrder") ?: 0L).toInt(),
                        active = d.getBoolean("active") ?: true,
                        updatedByAdminId = d.getString("updatedByAdminId").orEmpty(),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }.sortedBy { it.sortOrder }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observeActiveCategories(): Flow<List<QuizCategory>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUIZ_CATEGORIES)
            .whereEqualTo("active", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUIZ_CATEGORIES, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { d ->
                    QuizCategory(
                        id = d.id,
                        slug = d.getString("slug").orEmpty(),
                        title = d.getString("title").orEmpty(),
                        titleBn = d.getString("titleBn").orEmpty(),
                        description = d.getString("description").orEmpty(),
                        iconKey = d.getString("iconKey") ?: "school",
                        accentHex = d.getString("accentHex") ?: "#1A2D68",
                        sortOrder = (d.getLong("sortOrder") ?: 0L).toInt(),
                        active = d.getBoolean("active") ?: true,
                        questionCount = (d.getLong("questionCount") ?: 0L).toInt(),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }.sortedBy { it.sortOrder }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observeActiveSubcategories(): Flow<List<QuizSubcategory>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUIZ_SUBCATEGORIES)
            .whereEqualTo("active", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUIZ_SUBCATEGORIES, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { d ->
                    QuizSubcategory(
                        id = d.id,
                        categoryId = d.getString("categoryId").orEmpty(),
                        title = d.getString("title").orEmpty(),
                        titleBn = d.getString("titleBn").orEmpty(),
                        description = d.getString("description").orEmpty(),
                        sortOrder = (d.getLong("sortOrder") ?: 0L).toInt(),
                        active = d.getBoolean("active") ?: true,
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }.sortedBy { it.sortOrder }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observeActivePersonalities(): Flow<List<HistoricalPersonality>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.HISTORICAL_PERSONALITIES)
            .whereEqualTo("active", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.HISTORICAL_PERSONALITIES, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { d ->
                    HistoricalPersonality(
                        id = d.id,
                        nameBn = d.getString("nameBn").orEmpty(),
                        nameEn = d.getString("nameEn").orEmpty(),
                        categoryId = d.getString("categoryId").orEmpty(),
                        subcategoryId = d.getString("subcategoryId").orEmpty(),
                        periodLabel = d.getString("periodLabel").orEmpty(),
                        roleSummary = d.getString("roleSummary").orEmpty(),
                        verifiedContext = d.getString("verifiedContext").orEmpty(),
                        disputedNotes = d.getString("disputedNotes"),
                        sourceReference = d.getString("sourceReference").orEmpty(),
                        sortOrder = (d.getLong("sortOrder") ?: 0L).toInt(),
                        active = d.getBoolean("active") ?: true,
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }.sortedBy { it.sortOrder }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observePublishedQuestions(): Flow<List<Question>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUESTIONS)
            .whereEqualTo("active", true)
            .whereEqualTo("status", "published")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUESTIONS, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { d ->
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
                        status = d.getString("status") ?: "published",
                        xpReward = (d.getLong("xpReward") ?: 10L).toInt(),
                        timeLimitSeconds = (d.getLong("timeLimitSeconds") ?: 20L).toInt(),
                        active = d.getBoolean("active") ?: true,
                        createdByAdminId = d.getString("createdByAdminId").orEmpty(),
                        approvedByAdminId = d.getString("approvedByAdminId"),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observeUserQuizResults(uid: String): Flow<List<QuizResult>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.QUIZ_RESULTS)
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.QUIZ_RESULTS, auth))
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty().map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val summaries = (d.get("explanationSummaries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    QuizResult(
                        id = d.id,
                        attemptId = d.getString("attemptId").orEmpty(),
                        userId = d.getString("userId").orEmpty(),
                        categoryId = d.getString("categoryId").orEmpty(),
                        mode = d.getString("mode") ?: "quick",
                        competitionId = d.getString("competitionId"),
                        totalQuestions = (d.getLong("totalQuestions") ?: 0L).toInt(),
                        correctCount = (d.getLong("correctCount") ?: 0L).toInt(),
                        incorrectCount = (d.getLong("incorrectCount") ?: 0L).toInt(),
                        accuracyPercent = (d.getLong("accuracyPercent") ?: 0L).toInt(),
                        xpAwarded = (d.getLong("xpAwarded") ?: 0L).toInt(),
                        cashRewardPaisa = d.getLong("cashRewardPaisa") ?: 0L,
                        explanationSummaries = summaries,
                        verifiedByServer = d.getBoolean("verifiedByServer") ?: false,
                        verifiedAt = d.getTimestamp("verifiedAt", est),
                        createdAt = d.getTimestamp("createdAt", est)
                    )
                }
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    fun observeActiveNotifications(): Flow<List<NotificationBroadcast>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.NOTIFICATIONS)
            .whereEqualTo("active", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.NOTIFICATIONS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    NotificationBroadcast(
                        id = d.id,
                        title = d.getString("title").orEmpty(),
                        message = d.getString("message").orEmpty(),
                        audience = d.getString("audience") ?: "all_users",
                        active = d.getBoolean("active") ?: true,
                        createdByAdminId = d.getString("createdByAdminId").orEmpty(),
                        createdAt = d.getTimestamp("createdAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdvertisementSettings(): Flow<AdvertisementSettings> = callbackFlow {
        val reg = db.collection(FirestoreCollections.ADVERTISEMENT_SETTINGS)
            .document(AppConstants.DEFAULT_AD_CONFIG_DOC_ID)
            .addSnapshotListener { d, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.GET, "${FirestoreCollections.ADVERTISEMENT_SETTINGS}/default", auth))
                    return@addSnapshotListener
                }
                val config = if (d != null && d.exists()) {
                    AdvertisementSettings(
                        id = d.id,
                        providerName = d.getString("providerName") ?: "Start.io",
                        bannerEnabled = d.getBoolean("bannerEnabled") ?: true,
                        interstitialEnabled = d.getBoolean("interstitialEnabled") ?: true,
                        rewardedEnabled = d.getBoolean("rewardedEnabled") ?: false,
                        interstitialCooldownSec = (d.getLong("interstitialCooldownSec") ?: 120L).toInt(),
                        maxRewardedAdsPerDay = (d.getLong("maxRewardedAdsPerDay") ?: 0L).toInt(),
                        adUnitConfigNote = d.getString("adUnitConfigNote").orEmpty(),
                        updatedByAdminId = d.getString("updatedByAdminId").orEmpty(),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                } else {
                    AdvertisementSettings()
                }
                trySend(config)
            }
        awaitClose { reg.remove() }
    }

    fun observeAppSettings(): Flow<AppSettings> = callbackFlow {
        val reg = db.collection(FirestoreCollections.APP_SETTINGS)
            .document(AppConstants.GLOBAL_SETTINGS_DOC_ID)
            .addSnapshotListener { d, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.GET, "${FirestoreCollections.APP_SETTINGS}/global", auth))
                    return@addSnapshotListener
                }
                val settings = if (d != null && d.exists()) {
                    AppSettings(
                        id = d.id,
                        minAgeYears = (d.getLong("minAgeYears") ?: 18L).toInt(),
                        maintenanceMode = d.getBoolean("maintenanceMode") ?: false,
                        minWithdrawalPaisa = d.getLong("minWithdrawalPaisa") ?: AppConstants.DEFAULT_MIN_WITHDRAWAL_PAISA,
                        maxDailyWithdrawalPaisa = d.getLong("maxDailyWithdrawalPaisa") ?: AppConstants.DEFAULT_MAX_DAILY_WITHDRAWAL_PAISA,
                        referralCommissionPaisa = d.getLong("referralCommissionPaisa") ?: AppConstants.DEFAULT_REFERRAL_COMMISSION_PAISA,
                        xpPerCorrectAnswer = (d.getLong("xpPerCorrectAnswer") ?: 10L).toInt(),
                        termsVersion = d.getString("termsVersion") ?: AppConstants.TERMS_VERSION,
                        updatedByAdminId = d.getString("updatedByAdminId").orEmpty(),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                } else {
                    AppSettings()
                }
                trySend(settings)
            }
        awaitClose { reg.remove() }
    }

    suspend fun startQuizAttempt(
        userId: String,
        categoryId: String,
        subcategoryId: String?,
        modeConfig: QuizModeConfig,
        questions: List<Question>
    ): Result<QuizAttempt> {
        if (questions.isEmpty()) {
            return Result.failure(IllegalStateException("No published questions available for this selection yet."))
        }
        val attemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val questionIds = questions.map { it.id }
        val initialSelections = List(questionIds.size) { -1 }
        val totalAllowedSeconds = (questionIds.size * modeConfig.timePerQuestionSeconds.coerceAtLeast(10))
            .coerceIn(30, 7200)
        val expiresAt = Timestamp(Date(System.currentTimeMillis() + totalAllowedSeconds * 1000L))

        val payload = mutableMapOf<String, Any>(
            "userId" to userId,
            "categoryId" to categoryId,
            "mode" to modeConfig.modeKey,
            "status" to "in_progress",
            "questionIds" to questionIds,
            "selectedOptions" to initialSelections,
            "answersCount" to 0,
            "timedOut" to false,
            "durationSeconds" to 0,
            "expiresAt" to expiresAt,
            "startedAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        subcategoryId?.takeIf { AppConstants.isValidDocumentId(it) }?.let { payload["subcategoryId"] = it }

        return try {
            db.collection(FirestoreCollections.QUIZ_ATTEMPTS).document(attemptId).set(payload).await()
            Result.success(
                QuizAttempt(
                    id = attemptId,
                    userId = userId,
                    categoryId = categoryId,
                    subcategoryId = subcategoryId,
                    mode = modeConfig.modeKey,
                    status = "in_progress",
                    questionIds = questionIds,
                    selectedOptions = initialSelections,
                    answersCount = 0,
                    timedOut = false,
                    durationSeconds = 0,
                    expiresAt = expiresAt
                )
            )
        } catch (t: Throwable) {
            Result.failure(
                handleFirestoreError(t, OperationType.CREATE, "${FirestoreCollections.QUIZ_ATTEMPTS}/$attemptId", auth)
            )
        }
    }

    suspend fun submitQuizAttempt(
        attemptId: String,
        selectedOptions: List<Int>,
        durationSeconds: Int,
        timedOut: Boolean
    ): Result<Unit> {
        val answeredCount = selectedOptions.count { it in 0..3 }
        val safeDuration = durationSeconds.coerceIn(0, 7200)
        val payload = mapOf(
            "selectedOptions" to selectedOptions,
            "answersCount" to answeredCount,
            "timedOut" to timedOut,
            "durationSeconds" to safeDuration,
            "status" to "submitted",
            "submittedAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            db.collection(FirestoreCollections.QUIZ_ATTEMPTS).document(attemptId).update(payload).await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(
                handleFirestoreError(t, OperationType.UPDATE, "${FirestoreCollections.QUIZ_ATTEMPTS}/$attemptId", auth)
            )
        }
    }
}
