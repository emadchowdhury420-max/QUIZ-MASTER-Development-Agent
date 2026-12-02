package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class QuizModeConfig(
    @DocumentId val id: String = "",
    val modeKey: String = "quick",
    val title: String = "Quick Quiz",
    val titleBn: String = "দ্রুত কুইজ",
    val description: String = "",
    val questionCount: Int = 5,
    val timePerQuestionSeconds: Int = 20,
    val xpPerCorrect: Int = 10,
    val revealAnswersDuringQuiz: Boolean = false,
    val competitive: Boolean = true,
    val sortOrder: Int = 0,
    val active: Boolean = true,
    val updatedByAdminId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizCategory(
    @DocumentId val id: String = "",
    val slug: String = "",
    val title: String = "",
    val titleBn: String = "",
    val description: String = "",
    val iconKey: String = "school",
    val accentHex: String = "#1A2D68",
    val sortOrder: Int = 0,
    val active: Boolean = true,
    val questionCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizSubcategory(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val title: String = "",
    val titleBn: String = "",
    val description: String = "",
    val sortOrder: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HistoricalPersonality(
    @DocumentId val id: String = "",
    val nameBn: String = "",
    val nameEn: String = "",
    val categoryId: String = "",
    val subcategoryId: String = "",
    val periodLabel: String = "",
    val roleSummary: String = "",
    val verifiedContext: String = "",
    val disputedNotes: String? = null,
    val sourceReference: String = "",
    val sortOrder: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val subcategoryId: String? = null,
    val personalityId: String? = null,
    val promptBn: String = "",
    val optionsBn: List<String> = emptyList(),
    val difficulty: String = "medium",
    val historicalPeriod: String? = null,
    val sourceReference: String = "",
    val status: String = "published",
    val xpReward: Int = 10,
    val timeLimitSeconds: Int = 20,
    val active: Boolean = true,
    val createdByAdminId: String = "",
    val approvedByAdminId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionAnswerKey(
    @DocumentId val id: String = "",
    val questionId: String = "",
    val correctOptionIndex: Int = 0,
    val explanationBn: String = "",
    val sourceReference: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val categoryId: String = "",
    val subcategoryId: String? = null,
    val competitionId: String? = null,
    val mode: String = "quick",
    val status: String = "in_progress",
    val questionIds: List<String> = emptyList(),
    val selectedOptions: List<Int> = emptyList(),
    val answersCount: Int = 0,
    val timedOut: Boolean = false,
    val durationSeconds: Int = 0,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val startedAt: Timestamp? = null,
    val submittedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val attemptId: String = "",
    val userId: String = "",
    val categoryId: String = "",
    val mode: String = "quick",
    val competitionId: String? = null,
    val totalQuestions: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val accuracyPercent: Int = 0,
    val xpAwarded: Int = 0,
    val cashRewardPaisa: Long = 0L,
    val explanationSummaries: List<String> = emptyList(),
    val verifiedByServer: Boolean = false,
    val verifiedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)
