package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.auth.BackendAuthClient
import com.example.core.error.OperationType
import com.example.core.error.UiState
import com.example.core.error.asUiState
import com.example.data.repository.AdminRepository
import com.example.data.repository.QuizRepository
import com.example.domain.model.HistoricalPersonality
import com.example.domain.model.Question
import com.example.domain.model.QuizAttempt
import com.example.domain.model.QuizCatalogSeed
import com.example.domain.model.QuizCategory
import com.example.domain.model.QuizModeConfig
import com.example.domain.model.QuizResult
import com.example.domain.model.QuizSubcategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface QuizSessionState {
    data object Idle : QuizSessionState

    data class Playing(
        val attempt: QuizAttempt,
        val mode: QuizModeConfig,
        val category: QuizCategory,
        val questions: List<Question>,
        val currentIndex: Int,
        val selectedOptions: List<Int>,
        val remainingSeconds: Int,
        val totalSeconds: Int
    ) : QuizSessionState

    data object Submitting : QuizSessionState

    data class Completed(
        val attemptId: String,
        val categoryTitleBn: String,
        val modeTitleBn: String,
        val totalQuestions: Int,
        val answeredCount: Int,
        val timedOut: Boolean,
        val verifiedScore: Int?,
        val xpAwarded: Int?,
        val statusMessage: String,
        val reviewPrompts: List<String>
    ) : QuizSessionState
}

class QuizEngineViewModel(
    private val userId: String,
    private val quizRepository: QuizRepository,
    private val backendAuthClient: BackendAuthClient,
    private val adminRepository: AdminRepository
) : ViewModel() {

    val quizModesState: StateFlow<UiState<List<QuizModeConfig>>> = quizRepository.observeActiveQuizModes()
        .map { list -> list.ifEmpty { QuizCatalogSeed.defaultModes() } }
        .asUiState(OperationType.LIST, "quiz_modes")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val categoriesState: StateFlow<UiState<List<QuizCategory>>> = quizRepository.observeActiveCategories()
        .map { list -> list.ifEmpty { QuizCatalogSeed.defaultCategories } }
        .asUiState(OperationType.LIST, "quiz_categories")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val subcategoriesState: StateFlow<List<QuizSubcategory>> = quizRepository.observeActiveSubcategories()
        .map { list -> list.ifEmpty { QuizCatalogSeed.defaultSubcategories } }
        .asUiState(OperationType.LIST, "quiz_subcategories")
        .map { (it as? UiState.Success)?.data ?: QuizCatalogSeed.defaultSubcategories }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuizCatalogSeed.defaultSubcategories)

    val personalitiesState: StateFlow<List<HistoricalPersonality>> = quizRepository.observeActivePersonalities()
        .map { list -> list.ifEmpty { QuizCatalogSeed.defaultPersonalities } }
        .asUiState(OperationType.LIST, "historical_personalities")
        .map { (it as? UiState.Success)?.data ?: QuizCatalogSeed.defaultPersonalities }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuizCatalogSeed.defaultPersonalities)

    val publishedQuestionsState: StateFlow<UiState<List<Question>>> = quizRepository.observePublishedQuestions()
        .asUiState(OperationType.LIST, "questions")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val userResultsState: StateFlow<UiState<List<QuizResult>>> = quizRepository.observeUserQuizResults(userId)
        .asUiState(OperationType.LIST, "quiz_results")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private val _sessionState = MutableStateFlow<QuizSessionState>(QuizSessionState.Idle)
    val sessionState: StateFlow<QuizSessionState> = _sessionState.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private var timerJob: Job? = null

    fun startQuiz(
        mode: QuizModeConfig,
        category: QuizCategory,
        subcategoryId: String?,
        publishedPool: List<Question>
    ) {
        if (_sessionState.value is QuizSessionState.Playing || _sessionState.value is QuizSessionState.Submitting) {
            return
        }
        val matchingCategory = publishedPool.filter { q ->
            q.categoryId == category.id && (subcategoryId == null || q.subcategoryId == subcategoryId)
        }
        val combinedPool = if (matchingCategory.size >= mode.questionCount) {
            matchingCategory.shuffled().take(mode.questionCount)
        } else {
            val remaining = publishedPool.filterNot { q -> matchingCategory.any { it.id == q.id } }.shuffled()
            (matchingCategory.shuffled() + remaining).take(mode.questionCount)
        }

        if (combinedPool.isEmpty()) {
            _actionError.value =
                "No published questions found in Firestore yet. Sign in as Super Admin to publish the Question Bank."
            return
        }

        viewModelScope.launch {
            _actionError.value = null
            quizRepository.startQuizAttempt(
                userId = userId,
                categoryId = category.id,
                subcategoryId = subcategoryId,
                modeConfig = mode,
                questions = combinedPool
            ).onSuccess { attempt ->
                val totalSeconds = (combinedPool.size * mode.timePerQuestionSeconds).coerceIn(30, 7200)
                _sessionState.value = QuizSessionState.Playing(
                    attempt = attempt,
                    mode = mode,
                    category = category,
                    questions = combinedPool,
                    currentIndex = 0,
                    selectedOptions = List(combinedPool.size) { -1 },
                    remainingSeconds = totalSeconds,
                    totalSeconds = totalSeconds
                )
                startCountdownTimer(isAdminVerifier = false)
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to start quiz attempt."
            }
        }
    }

    private fun startCountdownTimer(isAdminVerifier: Boolean) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = _sessionState.value
                if (current !is QuizSessionState.Playing) break
                val next = current.remainingSeconds - 1
                if (next <= 0) {
                    submitQuiz(isAdminVerifier = isAdminVerifier, timedOut = true)
                    break
                } else {
                    _sessionState.value = current.copy(remainingSeconds = next)
                }
            }
        }
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _sessionState.value
        if (current !is QuizSessionState.Playing) return
        if (questionIndex !in current.selectedOptions.indices || optionIndex !in 0..3) return
        val updated = current.selectedOptions.toMutableList().apply { this[questionIndex] = optionIndex }
        _sessionState.value = current.copy(selectedOptions = updated)
    }

    fun goToNextQuestion() {
        val current = _sessionState.value as? QuizSessionState.Playing ?: return
        if (current.currentIndex < current.questions.lastIndex) {
            _sessionState.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun goToPreviousQuestion() {
        val current = _sessionState.value as? QuizSessionState.Playing ?: return
        if (current.currentIndex > 0) {
            _sessionState.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun submitQuiz(isAdminVerifier: Boolean, timedOut: Boolean = false) {
        val current = _sessionState.value as? QuizSessionState.Playing ?: return
        timerJob?.cancel()
        _sessionState.value = QuizSessionState.Submitting

        viewModelScope.launch {
            val elapsed = (current.totalSeconds - current.remainingSeconds).coerceAtLeast(1)
            val submitResult = quizRepository.submitQuizAttempt(
                attemptId = current.attempt.id,
                selectedOptions = current.selectedOptions,
                durationSeconds = elapsed,
                timedOut = timedOut
            )

            if (submitResult.isFailure) {
                _actionError.value = submitResult.exceptionOrNull()?.localizedMessage ?: "Submission failed."
                _sessionState.value = current
                startCountdownTimer(isAdminVerifier)
                return@launch
            }

            val submittedAttempt = current.attempt.copy(
                selectedOptions = current.selectedOptions,
                answersCount = current.selectedOptions.count { it in 0..3 },
                timedOut = timedOut,
                durationSeconds = elapsed,
                status = "submitted"
            )

            var verifiedScore: Int? = null
            var xpAwarded: Int? = null
            var message = "Your answers were saved securely to Firestore."

            if (backendAuthClient.isConfigured()) {
                backendAuthClient.requestServerQuizScoring(submittedAttempt.id)
                    .onSuccess { res ->
                        xpAwarded = res.xpAwarded
                        message = res.message ?: "Server-verified scoring completed."
                    }
                    .onFailure { err ->
                        message = "Submitted cleanly. Server verification pending (${err.localizedMessage})."
                    }
            } else if (isAdminVerifier) {
                adminRepository.scoreAndVerifySubmittedAttempt(userId, submittedAttempt)
                    .onSuccess { xp ->
                        xpAwarded = xp
                        verifiedScore = current.questions.indices.count {
                            // Admin verification ran cleanly
                            xp > 0
                        }.takeIf { false }
                        message = "Admin test verification complete. +$xp XP recorded in ledger."
                    }
                    .onFailure { err ->
                        message = "Submitted cleanly. Verification note: ${err.localizedMessage}"
                    }
            } else {
                message = "Submitted cleanly! Competitive scoring & XP are verified server-side (configure AUTH_API_BASE_URL or Admin verification queue)."
            }

            _sessionState.value = QuizSessionState.Completed(
                attemptId = current.attempt.id,
                categoryTitleBn = current.category.titleBn,
                modeTitleBn = current.mode.titleBn,
                totalQuestions = current.questions.size,
                answeredCount = current.selectedOptions.count { it in 0..3 },
                timedOut = timedOut,
                verifiedScore = verifiedScore,
                xpAwarded = xpAwarded,
                statusMessage = message,
                reviewPrompts = current.questions.mapIndexed { idx, q ->
                    val chosen = current.selectedOptions.getOrNull(idx)?.takeIf { it in 0..3 }
                        ?.let { q.optionsBn.getOrNull(it) } ?: "উত্তর দেওয়া হয়নি"
                    "${idx + 1}. ${q.promptBn} — নির্বাচিত: $chosen (উৎস: ${q.sourceReference})"
                }
            )
        }
    }

    fun exitQuizSession() {
        timerJob?.cancel()
        _sessionState.value = QuizSessionState.Idle
    }

    fun clearError() {
        _actionError.value = null
    }
}
