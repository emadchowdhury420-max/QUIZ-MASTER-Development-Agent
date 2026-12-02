package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.config.AppConstants
import com.example.core.error.OperationType
import com.example.core.error.UiState
import com.example.core.error.asUiState
import com.example.data.repository.RewardsLeaderboardRepository
import com.example.data.repository.WalletWithdrawalRepository
import com.example.domain.model.CompetitionAnnouncement
import com.example.domain.model.DailyReward
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.Referral
import com.example.domain.model.ReferralCommission
import com.example.domain.model.Wallet
import com.example.domain.model.WeeklyReward
import com.example.domain.model.WithdrawalRequest
import com.example.domain.model.XpTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RewardsWalletViewModel(
    private val userId: String,
    rewardsRepo: RewardsLeaderboardRepository,
    private val walletRepo: WalletWithdrawalRepository
) : ViewModel() {

    val dailyPeriodKey: String = AppConstants.currentDailyPeriodKey()
    val weeklyPeriodKey: String = AppConstants.currentWeeklyPeriodKey()

    val dailyLeaderboard: StateFlow<UiState<List<LeaderboardEntry>>> =
        rewardsRepo.observeLeaderboard(dailyPeriodKey)
            .asUiState(OperationType.LIST, "leaderboards/$dailyPeriodKey/entries")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val weeklyLeaderboard: StateFlow<UiState<List<LeaderboardEntry>>> =
        rewardsRepo.observeLeaderboard(weeklyPeriodKey)
            .asUiState(OperationType.LIST, "leaderboards/$weeklyPeriodKey/entries")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val announcements: StateFlow<List<CompetitionAnnouncement>> =
        rewardsRepo.observeAnnouncements()
            .asUiState(OperationType.LIST, "competition_announcements")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dailyRewards: StateFlow<List<DailyReward>> =
        rewardsRepo.observeDailyRewards()
            .asUiState(OperationType.LIST, "daily_rewards")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val weeklyRewards: StateFlow<List<WeeklyReward>> =
        rewardsRepo.observeWeeklyRewards()
            .asUiState(OperationType.LIST, "weekly_rewards")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val xpTransactions: StateFlow<List<XpTransaction>> =
        rewardsRepo.observeXpTransactions(userId)
            .asUiState(OperationType.LIST, "xp_transactions")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val referrals: StateFlow<List<Referral>> =
        rewardsRepo.observeReferralsByReferrer(userId)
            .asUiState(OperationType.LIST, "referrals")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val referralCommissions: StateFlow<List<ReferralCommission>> =
        rewardsRepo.observeReferralCommissions(userId)
            .asUiState(OperationType.LIST, "referral_commissions")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val walletState: StateFlow<UiState<Wallet?>> =
        walletRepo.observeWallet(userId)
            .asUiState(OperationType.GET, "wallets/$userId")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val withdrawalsState: StateFlow<List<WithdrawalRequest>> =
        walletRepo.observeUserWithdrawals(userId)
            .asUiState(OperationType.LIST, "withdrawals")
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    fun submitWithdrawal(
        wallet: Wallet?,
        minWithdrawalPaisa: Long,
        amountTakaText: String,
        method: String,
        paymentNumber: String
    ) {
        val amountTaka = amountTakaText.trim().toLongOrNull()
        if (amountTaka == null || amountTaka <= 0L) {
            _feedback.value = "Enter a valid whole BDT amount."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            walletRepo.submitWithdrawalRequest(
                uid = userId,
                wallet = wallet,
                minWithdrawalPaisa = minWithdrawalPaisa,
                amountTaka = amountTaka,
                method = method,
                paymentNumber = paymentNumber
            ).onSuccess {
                _feedback.value = "Withdrawal request submitted via ${method.uppercase()}. Pending Admin review."
            }.onFailure { err ->
                _feedback.value = err.localizedMessage ?: "Withdrawal submission failed."
            }
            _busy.value = false
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}
