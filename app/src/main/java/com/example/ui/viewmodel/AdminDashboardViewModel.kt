package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.error.OperationType
import com.example.core.error.UiState
import com.example.core.error.asUiState
import com.example.data.repository.AdminRepository
import com.example.domain.model.AdminAccount
import com.example.domain.model.AdvertisementSettings
import com.example.domain.model.AppSettings
import com.example.domain.model.AuditLog
import com.example.domain.model.Question
import com.example.domain.model.QuizAttempt
import com.example.domain.model.QuizModeConfig
import com.example.domain.model.Referral
import com.example.domain.model.RevenueSnapshot
import com.example.domain.model.UserAccount
import com.example.domain.model.WithdrawalRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminDashboardViewModel(
    private val adminId: String,
    private val adminRepo: AdminRepository
) : ViewModel() {

    val users: StateFlow<List<UserAccount>> = adminRepo.observeAllUsers()
        .asUiState(OperationType.LIST, "users")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val questions: StateFlow<List<Question>> = adminRepo.observeAllQuestions()
        .asUiState(OperationType.LIST, "questions")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val attempts: StateFlow<List<QuizAttempt>> = adminRepo.observeSubmittedAttempts()
        .asUiState(OperationType.LIST, "quiz_attempts")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequest>> = adminRepo.observeAllWithdrawals()
        .asUiState(OperationType.LIST, "withdrawals")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val referrals: StateFlow<List<Referral>> = adminRepo.observeAllReferrals()
        .asUiState(OperationType.LIST, "referrals")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val revenueSnapshots: StateFlow<List<RevenueSnapshot>> = adminRepo.observeRevenueSnapshots()
        .asUiState(OperationType.LIST, "revenue_snapshots")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = adminRepo.observeAuditLogs()
        .asUiState(OperationType.LIST, "audit_logs")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val adminAccounts: StateFlow<List<AdminAccount>> = adminRepo.observeAdmins()
        .asUiState(OperationType.LIST, "admins")
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun publishSeedCatalog() {
        runAction("Official catalog (5 modes, 20 categories, 21 personalities, 49 questions) published!") {
            adminRepo.publishFullSeedCatalog(adminId)
        }
    }

    fun createPublishedQuestion(
        categoryId: String,
        promptBn: String,
        optionsBn: List<String>,
        correctIndex: Int,
        explanationBn: String,
        difficulty: String,
        sourceReference: String,
        xpReward: Int,
        timeLimitSeconds: Int
    ) {
        runAction("Question published to bank.") {
            adminRepo.createOrPublishQuestion(
                adminId = adminId,
                categoryId = categoryId,
                promptBn = promptBn,
                optionsBn = optionsBn,
                correctOptionIndex = correctIndex,
                explanationBn = explanationBn,
                difficulty = difficulty,
                sourceReference = sourceReference,
                xpReward = xpReward,
                timeLimitSeconds = timeLimitSeconds
            )
        }
    }

    fun updateQuizMode(mode: QuizModeConfig) {
        runAction("Updated mode ${mode.title}.") {
            adminRepo.updateQuizMode(adminId, mode)
        }
    }

    fun verifyAndScoreAttempt(attempt: QuizAttempt) {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.scoreAndVerifySubmittedAttempt(adminId, attempt)
                .onSuccess { xp -> _statusMessage.value = "Attempt verified (+$xp XP)." }
                .onFailure { err -> _statusMessage.value = err.localizedMessage }
            _busy.value = false
        }
    }

    fun toggleUserSuspension(user: UserAccount) {
        val nextStatus = if (user.status == "active") "suspended" else "active"
        val nextVerify = if (nextStatus == "suspended") "suspended" else if (user.mobileVerified) "verified" else "unverified"
        runAction("Updated ${user.fullName} status to $nextStatus.") {
            adminRepo.updateUserStatus(adminId, user, nextStatus, nextVerify, user.mobileVerified)
        }
    }

    fun verifyUserAccount(user: UserAccount) {
        runAction("Marked ${user.fullName} as verified.") {
            adminRepo.updateUserStatus(adminId, user, "active", "verified", true)
        }
    }

    fun awardCashPrize(targetUserId: String, amountTaka: Long, reason: String) {
        runAction("Credited ৳$amountTaka cash reward.") {
            adminRepo.awardUserCashReward(adminId, targetUserId, amountTaka * 100L, reason)
        }
    }

    fun reviewWithdrawal(
        withdrawal: WithdrawalRequest,
        newStatus: String,
        transactionId: String?,
        reviewNote: String?
    ) {
        runAction("Withdrawal marked $newStatus.") {
            adminRepo.reviewAndSettleWithdrawal(adminId, withdrawal, newStatus, transactionId, reviewNote)
        }
    }

    fun processReferral(referral: Referral, approve: Boolean, rejectionReason: String?) {
        runAction(if (approve) "Referral qualified & ৳5 credited." else "Referral rejected.") {
            adminRepo.qualifyAndCreditReferral(adminId, referral, approve, rejectionReason)
        }
    }

    fun publishAnnouncement(periodType: String, periodKey: String, title: String, winnerSummary: String) {
        runAction("Competition announcement published.") {
            adminRepo.publishAnnouncement(adminId, periodType, periodKey, title, winnerSummary)
        }
    }

    fun updateRewardBudget(isWeekly: Boolean, tiersTaka: List<Long>, totalBudgetTaka: Long) {
        runAction("Updated reward tiers and budget.") {
            adminRepo.saveDailyOrWeeklyBudget(
                adminId = adminId,
                isWeekly = isWeekly,
                prizeTiersPaisa = tiersTaka.map { it * 100L },
                availableBudgetPaisa = totalBudgetTaka * 100L
            )
        }
    }

    fun updateAdSettings(settings: AdvertisementSettings) {
        runAction("Advertisement settings saved.") {
            adminRepo.saveAdvertisementSettings(adminId, settings)
        }
    }

    fun recordRevenue(
        periodKey: String,
        adRevenueTaka: Long,
        prizeLiabilityTaka: Long,
        referralLiabilityTaka: Long,
        payoutsSettledTaka: Long,
        notes: String?
    ) {
        runAction("Recorded revenue snapshot for $periodKey.") {
            adminRepo.recordRevenueSnapshot(
                adminId = adminId,
                periodKey = periodKey,
                adRevenuePaisa = adRevenueTaka * 100L,
                prizeLiabilityPaisa = prizeLiabilityTaka * 100L,
                referralLiabilityPaisa = referralLiabilityTaka * 100L,
                payoutsSettledPaisa = payoutsSettledTaka * 100L,
                notes = notes
            )
        }
    }

    fun broadcastNotification(title: String, message: String, audience: String) {
        runAction("Notification broadcast published.") {
            adminRepo.broadcastNotification(adminId, title, message, audience)
        }
    }

    fun saveAppSettings(settings: AppSettings) {
        runAction("Global app settings saved.") {
            adminRepo.saveAppSettings(adminId, settings)
        }
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _busy.value = true
            block()
                .onSuccess { _statusMessage.value = successMessage }
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Admin action failed." }
            _busy.value = false
        }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }
}
