package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.ads.StartIoAdsManager
import com.example.core.ads.StartIoBottomBannerSlot
import com.example.core.auth.AuthSessionEvent
import com.example.core.auth.BackendAuthClient
import com.example.core.auth.GoogleAuthHelper
import com.example.core.auth.PhoneOtpHelper
import com.example.core.error.UiState
import com.example.data.repository.AdminRepository
import com.example.data.repository.FirestoreProvider
import com.example.data.repository.QuizRepository
import com.example.data.repository.RewardsLeaderboardRepository
import com.example.data.repository.UserAuthRepository
import com.example.data.repository.WalletWithdrawalRepository
import com.example.domain.model.UserAccount
import com.example.ui.viewmodel.AdminDashboardViewModel
import com.example.ui.viewmodel.MainSessionViewModel
import com.example.ui.viewmodel.QuizEngineViewModel
import com.example.ui.viewmodel.QuizSessionState
import com.example.ui.viewmodel.RewardsWalletViewModel
import com.google.firebase.auth.FirebaseUser

private enum class AppTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(R.string.nav_home, Icons.Filled.Quiz, Icons.Outlined.Quiz),
    LEADERBOARD(R.string.nav_leaderboard, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    WALLET_PROFILE(R.string.nav_wallet, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    ADMIN(R.string.nav_admin, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

@Composable
fun QuizMasterAppRoot(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val db = remember(context) { FirestoreProvider.database(context) }
    val firebaseAuth = remember { FirestoreProvider.auth() }
    val googleAuthHelper = remember { GoogleAuthHelper(firebaseAuth) }
    val phoneOtpHelper = remember { PhoneOtpHelper(firebaseAuth) }
    val backendAuthClient = remember { BackendAuthClient(firebaseAuth) }
    val userAuthRepository = remember(db) { UserAuthRepository(db, firebaseAuth) }
    val quizRepository = remember(db) { QuizRepository(db, firebaseAuth) }
    val rewardsRepository = remember(db) { RewardsLeaderboardRepository(db, firebaseAuth) }
    val walletRepository = remember(db) { WalletWithdrawalRepository(db, firebaseAuth) }
    val adminRepository = remember(db) { AdminRepository(db, firebaseAuth) }

    LaunchedEffect(Unit) {
        StartIoAdsManager.initialize(context)
    }

    val sessionVm: MainSessionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                MainSessionViewModel(
                    googleAuthHelper = googleAuthHelper,
                    phoneOtpHelper = phoneOtpHelper,
                    backendAuthClient = backendAuthClient,
                    userAuthRepository = userAuthRepository,
                    quizRepository = quizRepository
                )
            }
        }
    )

    val authSession by sessionVm.authSession.collectAsStateWithLifecycle()
    val authBusy by sessionVm.authBusy.collectAsStateWithLifecycle()
    val statusBanner by sessionVm.statusBanner.collectAsStateWithLifecycle()
    val phoneOtpState by sessionVm.phoneOtpState.collectAsStateWithLifecycle()
    val userAccountState by sessionVm.userAccountState.collectAsStateWithLifecycle()
    val userProfileState by sessionVm.userProfileState.collectAsStateWithLifecycle()
    val adminDoc by sessionVm.adminAccountState.collectAsStateWithLifecycle()
    val adSettings by sessionVm.advertisementSettings.collectAsStateWithLifecycle()
    val appSettings by sessionVm.appSettings.collectAsStateWithLifecycle()
    val notifications by sessionVm.activeNotifications.collectAsStateWithLifecycle()

    LaunchedEffect(authSession) {
        if (authSession is AuthSessionEvent.Unauthenticated) {
            sessionVm.tryAutoSignIn(context)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val authState = authSession) {
                AuthSessionEvent.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                AuthSessionEvent.Unauthenticated -> {
                    AuthEntryScreen(
                        authBusy = authBusy,
                        statusBanner = statusBanner,
                        phoneOtpState = phoneOtpState,
                        isBackendConfigured = sessionVm.isBackendAuthConfigured,
                        onDismissBanner = { sessionVm.clearBanner() },
                        onGoogleSignIn = { sessionVm.signInWithGoogle(context) },
                        onMobileLogin = { mobile, pass -> sessionVm.loginWithMobilePassword(mobile, pass) },
                        onMobileRegister = { name, mobile, pass, conf, ref, age18, terms ->
                            sessionVm.registerWithMobilePassword(name, mobile, pass, conf, ref, age18, terms)
                        },
                        onSendPhoneOtp = { act, mobile -> sessionVm.sendPhoneOtp(act, mobile) },
                        onVerifyPhoneOtp = { verId, code -> sessionVm.verifyPhoneOtpCode(verId, code, false) },
                        onSendResetOtp = { mobile -> sessionVm.sendPasswordResetOtp(mobile) },
                        onResetPasswordWithOtp = { mobile, otp, newPass ->
                            sessionVm.resetPasswordWithOtp(mobile, otp, newPass)
                        }
                    )
                }

                is AuthSessionEvent.Authenticated -> {
                    val firebaseUser = authState.user
                    when (val acctState = userAccountState) {
                        UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> {
                            AuthEntryScreen(
                                authBusy = authBusy,
                                statusBanner = acctState.message,
                                phoneOtpState = phoneOtpState,
                                isBackendConfigured = sessionVm.isBackendAuthConfigured,
                                onDismissBanner = { sessionVm.clearBanner() },
                                onGoogleSignIn = { sessionVm.signInWithGoogle(context) },
                                onMobileLogin = { m, p -> sessionVm.loginWithMobilePassword(m, p) },
                                onMobileRegister = { n, m, p, c, r, a, t -> sessionVm.registerWithMobilePassword(n, m, p, c, r, a, t) },
                                onSendPhoneOtp = { act, m -> sessionVm.sendPhoneOtp(act, m) },
                                onVerifyPhoneOtp = { v, c -> sessionVm.verifyPhoneOtpCode(v, c, false) },
                                onSendResetOtp = { m -> sessionVm.sendPasswordResetOtp(m) },
                                onResetPasswordWithOtp = { m, o, n -> sessionVm.resetPasswordWithOtp(m, o, n) }
                            )
                        }
                        is UiState.Success -> {
                            val account = acctState.data
                            if (account == null) {
                                OnboardingCompletionScreen(
                                    firebaseUser = firebaseUser,
                                    busy = authBusy,
                                    statusBanner = statusBanner,
                                    onDismissBanner = { sessionVm.clearBanner() },
                                    onSubmitOnboarding = { name, mobile, ref, age18, terms ->
                                        sessionVm.completeOnboarding(firebaseUser, name, mobile, ref, age18, terms)
                                    },
                                    onSignOut = { sessionVm.signOut(context) }
                                )
                            } else if (account.status == "suspended") {
                                SuspendedAccountScreen(
                                    fullName = account.fullName,
                                    onSignOut = { sessionVm.signOut(context) }
                                )
                            } else {
                                val profile = (userProfileState as? UiState.Success)?.data
                                val isAdmin = sessionVm.isCurrentUserAdmin(firebaseUser, account, adminDoc)

                                // Key user-scoped ViewModels on authenticated UID to prevent cross-account stale state
                                key(firebaseUser.uid) {
                                    AuthenticatedWorkspace(
                                        firebaseUser = firebaseUser,
                                        account = account,
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        quizRepository = quizRepository,
                                        rewardsRepository = rewardsRepository,
                                        walletRepository = walletRepository,
                                        adminRepository = adminRepository,
                                        backendAuthClient = backendAuthClient,
                                        sessionVm = sessionVm,
                                        adSettings = adSettings,
                                        appSettings = appSettings,
                                        notifications = notifications,
                                        onSignOut = { sessionVm.signOut(context) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedWorkspace(
    firebaseUser: FirebaseUser,
    account: UserAccount,
    profile: com.example.domain.model.UserProfile?,
    isAdmin: Boolean,
    quizRepository: QuizRepository,
    rewardsRepository: RewardsLeaderboardRepository,
    walletRepository: WalletWithdrawalRepository,
    adminRepository: AdminRepository,
    backendAuthClient: BackendAuthClient,
    sessionVm: MainSessionViewModel,
    adSettings: com.example.domain.model.AdvertisementSettings,
    appSettings: com.example.domain.model.AppSettings,
    notifications: List<com.example.domain.model.NotificationBroadcast>,
    onSignOut: () -> Unit
) {
    val uid = firebaseUser.uid
    val quizVm: QuizEngineViewModel = viewModel(
        key = "quiz_$uid",
        factory = viewModelFactory {
            initializer { QuizEngineViewModel(uid, quizRepository, backendAuthClient, adminRepository) }
        }
    )
    val rewardsVm: RewardsWalletViewModel = viewModel(
        key = "rewards_$uid",
        factory = viewModelFactory {
            initializer { RewardsWalletViewModel(uid, rewardsRepository, walletRepository) }
        }
    )

    val quizSession by quizVm.sessionState.collectAsStateWithLifecycle()
    val modesState by quizVm.quizModesState.collectAsStateWithLifecycle()
    val categoriesState by quizVm.categoriesState.collectAsStateWithLifecycle()
    val subcategories by quizVm.subcategoriesState.collectAsStateWithLifecycle()
    val personalities by quizVm.personalitiesState.collectAsStateWithLifecycle()
    val publishedQuestionsState by quizVm.publishedQuestionsState.collectAsStateWithLifecycle()
    val quizError by quizVm.actionError.collectAsStateWithLifecycle()

    val dailyLeaderboard by rewardsVm.dailyLeaderboard.collectAsStateWithLifecycle()
    val weeklyLeaderboard by rewardsVm.weeklyLeaderboard.collectAsStateWithLifecycle()
    val announcements by rewardsVm.announcements.collectAsStateWithLifecycle()
    val dailyRewards by rewardsVm.dailyRewards.collectAsStateWithLifecycle()
    val weeklyRewards by rewardsVm.weeklyRewards.collectAsStateWithLifecycle()
    val xpTransactions by rewardsVm.xpTransactions.collectAsStateWithLifecycle()
    val referrals by rewardsVm.referrals.collectAsStateWithLifecycle()
    val referralCommissions by rewardsVm.referralCommissions.collectAsStateWithLifecycle()
    val walletState by rewardsVm.walletState.collectAsStateWithLifecycle()
    val withdrawals by rewardsVm.withdrawalsState.collectAsStateWithLifecycle()
    val walletBusy by rewardsVm.busy.collectAsStateWithLifecycle()
    val walletFeedback by rewardsVm.feedback.collectAsStateWithLifecycle()

    val authBusy by sessionVm.authBusy.collectAsStateWithLifecycle()
    val sessionBanner by sessionVm.statusBanner.collectAsStateWithLifecycle()
    val phoneOtpState by sessionVm.phoneOtpState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val visibleTabs = remember(isAdmin) {
        if (isAdmin) AppTab.entries else listOf(AppTab.HOME, AppTab.LEADERBOARD, AppTab.WALLET_PROFILE)
    }
    if (currentTab == AppTab.ADMIN && !isAdmin) {
        currentTab = AppTab.HOME
    }

    val isQuizPlayingOrSubmitting = quizSession is QuizSessionState.Playing || quizSession is QuizSessionState.Submitting

    when (val qState = quizSession) {
        is QuizSessionState.Playing -> {
            QuizPlayScreen(
                state = qState,
                onSelectOption = { qIdx, optIdx -> quizVm.selectAnswer(qIdx, optIdx) },
                onPrevious = { quizVm.goToPreviousQuestion() },
                onNext = { quizVm.goToNextQuestion() },
                onSubmit = { quizVm.submitQuiz(isAdminVerifier = isAdmin, timedOut = false) },
                onAbandon = { quizVm.exitQuizSession() }
            )
            return
        }
        QuizSessionState.Submitting -> {
            QuizSubmittingScreen()
            return
        }
        is QuizSessionState.Completed -> {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    QuizResultScreen(
                        state = qState,
                        adSettings = adSettings,
                        onDone = { quizVm.exitQuizSession() }
                    )
                }
                StartIoBottomBannerSlot(settings = adSettings, isQuizActive = false)
            }
            return
        }
        QuizSessionState.Idle -> Unit
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Column(modifier = contentModifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        AppTab.HOME -> {
                            QuizHomeScreen(
                                profile = profile,
                                modesState = modesState,
                                categoriesState = categoriesState,
                                subcategories = subcategories,
                                personalities = personalities,
                                publishedQuestionsState = publishedQuestionsState,
                                notifications = notifications,
                                isAdmin = isAdmin,
                                errorBanner = quizError,
                                onDismissError = { quizVm.clearError() },
                                onStartQuiz = { mode, cat, subId, pool ->
                                    quizVm.startQuiz(mode, cat, subId, pool)
                                },
                                onOpenAdminCatalog = {
                                    if (isAdmin) currentTab = AppTab.ADMIN
                                }
                            )
                        }
                        AppTab.LEADERBOARD -> {
                            RewardsLeaderboardScreen(
                                account = account,
                                profile = profile,
                                dailyPeriodKey = rewardsVm.dailyPeriodKey,
                                weeklyPeriodKey = rewardsVm.weeklyPeriodKey,
                                dailyLeaderboardState = dailyLeaderboard,
                                weeklyLeaderboardState = weeklyLeaderboard,
                                announcements = announcements,
                                dailyRewards = dailyRewards,
                                weeklyRewards = weeklyRewards,
                                xpTransactions = xpTransactions,
                                referrals = referrals,
                                referralCommissions = referralCommissions
                            )
                        }
                        AppTab.WALLET_PROFILE -> {
                            WalletProfileScreen(
                                account = account,
                                profile = profile,
                                walletState = walletState,
                                withdrawals = withdrawals,
                                appSettings = appSettings,
                                phoneOtpState = phoneOtpState,
                                walletBusy = walletBusy,
                                authBusy = authBusy,
                                feedbackMessage = walletFeedback ?: sessionBanner,
                                onDismissFeedback = {
                                    rewardsVm.clearFeedback()
                                    sessionVm.clearBanner()
                                },
                                onSubmitWithdrawal = { w, minP, amt, method, num ->
                                    rewardsVm.submitWithdrawal(w, minP, amt, method, num)
                                },
                                onUpdateProfile = { name, avatar, bio, lang ->
                                    sessionVm.updateProfile(uid, name, avatar, bio, lang)
                                },
                                onSendLinkPhoneOtp = { act: Activity, mob: String ->
                                    sessionVm.sendPhoneOtp(act, mob)
                                },
                                onVerifyLinkPhoneOtp = { verId, code ->
                                    sessionVm.verifyPhoneOtpCode(verId, code, linkToCurrentUser = true)
                                },
                                onSignOut = onSignOut
                            )
                        }
                        AppTab.ADMIN -> {
                            if (isAdmin) {
                                val adminVm: AdminDashboardViewModel = viewModel(
                                    key = "admin_$uid",
                                    factory = viewModelFactory {
                                        initializer { AdminDashboardViewModel(uid, adminRepository) }
                                    }
                                )
                                AdminDashboardScreen(
                                    adminViewModel = adminVm,
                                    modes = (modesState as? UiState.Success)?.data.orEmpty(),
                                    categories = (categoriesState as? UiState.Success)?.data.orEmpty(),
                                    adSettings = adSettings,
                                    appSettings = appSettings
                                )
                            }
                        }
                    }
                }

                // Start.io Banner at bottom of non-quiz screens (never during active quiz, never incentivized)
                StartIoBottomBannerSlot(
                    settings = adSettings,
                    isQuizActive = isQuizPlayingOrSubmitting || currentTab == AppTab.ADMIN
                )
            }
        }

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail {
                    visibleTabs.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = null) },
                            label = { Text(stringResource(tab.titleRes)) },
                            modifier = Modifier.testTag("nav_tab_${tab.name}")
                        )
                    }
                }
                mainContent(Modifier.weight(1f))
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                mainContent(Modifier.weight(1f))
                NavigationBar(modifier = Modifier.fillMaxWidth()) {
                    visibleTabs.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = null) },
                            label = { Text(stringResource(tab.titleRes)) },
                            modifier = Modifier.testTag("nav_tab_${tab.name}")
                        )
                    }
                }
            }
        }
    }
}
