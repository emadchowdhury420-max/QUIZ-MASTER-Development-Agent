package com.example.ui.viewmodel

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.auth.AuthSessionEvent
import com.example.core.auth.BackendAuthClient
import com.example.core.auth.BackendRegisterRequest
import com.example.core.auth.GoogleAuthHelper
import com.example.core.auth.PhoneOtpDispatchState
import com.example.core.auth.PhoneOtpHelper
import com.example.core.auth.SignInCancelledException
import com.example.core.config.AppConstants
import com.example.core.error.OperationType
import com.example.core.error.UiState
import com.example.core.error.asUiState
import com.example.data.repository.QuizRepository
import com.example.data.repository.UserAuthRepository
import com.example.domain.model.AdminAccount
import com.example.domain.model.AdvertisementSettings
import com.example.domain.model.AppSettings
import com.example.domain.model.NotificationBroadcast
import com.example.domain.model.UserAccount
import com.example.domain.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainSessionViewModel(
    private val googleAuthHelper: GoogleAuthHelper,
    private val phoneOtpHelper: PhoneOtpHelper,
    private val backendAuthClient: BackendAuthClient,
    private val userAuthRepository: UserAuthRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {

    val authSession: StateFlow<AuthSessionEvent> = googleAuthHelper.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthSessionEvent.Loading)

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _phoneOtpState = MutableStateFlow<PhoneOtpDispatchState>(PhoneOtpDispatchState.Idle)
    val phoneOtpState: StateFlow<PhoneOtpDispatchState> = _phoneOtpState.asStateFlow()

    val isBackendAuthConfigured: Boolean
        get() = backendAuthClient.isConfigured()

    val userAccountState: StateFlow<UiState<UserAccount?>> = authSession
        .flatMapLatest { session ->
            when (session) {
                AuthSessionEvent.Loading -> flowOf(UiState.Loading)
                AuthSessionEvent.Unauthenticated -> flowOf(UiState.Success(null))
                is AuthSessionEvent.Authenticated ->
                    userAuthRepository.observeUserAccount(session.user.uid)
                        .asUiState(OperationType.GET, "users/${session.user.uid}")
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val userProfileState: StateFlow<UiState<UserProfile?>> = authSession
        .flatMapLatest { session ->
            when (session) {
                AuthSessionEvent.Loading -> flowOf(UiState.Loading)
                AuthSessionEvent.Unauthenticated -> flowOf(UiState.Success(null))
                is AuthSessionEvent.Authenticated ->
                    userAuthRepository.observeUserProfile(session.user.uid)
                        .asUiState(OperationType.GET, "user_profiles/${session.user.uid}")
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val adminAccountState: StateFlow<AdminAccount?> = authSession
        .flatMapLatest { session ->
            when (session) {
                is AuthSessionEvent.Authenticated ->
                    userAuthRepository.observeAdminAccount(session.user.uid)
                        .asUiState(OperationType.GET, "admins/${session.user.uid}")
                        .map { state -> (state as? UiState.Success)?.data }
                else -> flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val advertisementSettings: StateFlow<AdvertisementSettings> = authSession
        .flatMapLatest { session ->
            if (session is AuthSessionEvent.Authenticated) {
                quizRepository.observeAdvertisementSettings()
                    .asUiState(OperationType.GET, "advertisement_settings/default")
                    .map { (it as? UiState.Success)?.data ?: AdvertisementSettings() }
            } else {
                flowOf(AdvertisementSettings())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AdvertisementSettings())

    val appSettings: StateFlow<AppSettings> = authSession
        .flatMapLatest { session ->
            if (session is AuthSessionEvent.Authenticated) {
                quizRepository.observeAppSettings()
                    .asUiState(OperationType.GET, "app_settings/global")
                    .map { (it as? UiState.Success)?.data ?: AppSettings() }
            } else {
                flowOf(AppSettings())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val activeNotifications: StateFlow<List<NotificationBroadcast>> = authSession
        .flatMapLatest { session ->
            if (session is AuthSessionEvent.Authenticated) {
                quizRepository.observeActiveNotifications()
                    .asUiState(OperationType.LIST, "notifications")
                    .map { (it as? UiState.Success)?.data ?: emptyList() }
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun isCurrentUserAdmin(firebaseUser: FirebaseUser?, account: UserAccount?, adminDoc: AdminAccount?): Boolean {
        val emailMatch = firebaseUser?.email?.equals(AppConstants.SUPER_ADMIN_EMAIL, ignoreCase = true) == true &&
            firebaseUser.isEmailVerified
        val activeAdminDoc = adminDoc?.active == true
        val roleSuperAdmin = account?.role == "super_admin"
        return emailMatch || activeAdminDoc || roleSuperAdmin
    }

    fun tryAutoSignIn(context: Context) {
        viewModelScope.launch {
            googleAuthHelper.attemptAutoSignIn(context).onSuccess { user ->
                if (user != null) {
                    userAuthRepository.recordLoginTimestamp(user.uid, user.email)
                }
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        if (_authBusy.value) return
        viewModelScope.launch {
            _authBusy.value = true
            _statusBanner.value = null
            googleAuthHelper.onGoogleSignInClicked(context)
                .onSuccess { user ->
                    userAuthRepository.recordLoginTimestamp(user.uid, user.email)
                }
                .onFailure { err ->
                    if (err !is SignInCancelledException) {
                        _statusBanner.value = err.localizedMessage ?: "Google Sign-In failed."
                    }
                }
            _authBusy.value = false
        }
    }

    fun registerWithMobilePassword(
        fullName: String,
        mobileRaw: String,
        password: String,
        confirmPassword: String,
        referralCode: String?,
        age18Plus: Boolean,
        termsAccepted: Boolean
    ) {
        viewModelScope.launch {
            if (!age18Plus || !termsAccepted) {
                _statusBanner.value = "You must confirm age 18+ and accept the Terms & Privacy Policy."
                return@launch
            }
            if (fullName.trim().length < 2) {
                _statusBanner.value = "Enter your full name (at least 2 characters)."
                return@launch
            }
            val normalizedMobile = AppConstants.normalizeBangladeshOrE164Mobile(mobileRaw)
            if (!AppConstants.isValidMobileE164(normalizedMobile)) {
                _statusBanner.value = "Enter a valid mobile number (e.g., 017XXXXXXXX or +88017XXXXXXXX)."
                return@launch
            }
            if (password.length < 8) {
                _statusBanner.value = "Password must be at least 8 characters."
                return@launch
            }
            if (password != confirmPassword) {
                _statusBanner.value = "Passwords do not match."
                return@launch
            }
            _authBusy.value = true
            backendAuthClient.registerWithMobilePassword(
                BackendRegisterRequest(
                    fullName = fullName.trim(),
                    mobileE164 = normalizedMobile,
                    password = password,
                    referralCode = referralCode?.trim()?.takeIf { it.isNotEmpty() },
                    age18PlusConfirmed = true,
                    termsAccepted = true,
                    termsVersion = AppConstants.TERMS_VERSION
                )
            ).onSuccess {
                _statusBanner.value = "Account created cleanly. Verify mobile OTP to unlock withdrawals."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage
            }
            _authBusy.value = false
        }
    }

    fun loginWithMobilePassword(mobileRaw: String, password: String) {
        viewModelScope.launch {
            val normalizedMobile = AppConstants.normalizeBangladeshOrE164Mobile(mobileRaw)
            if (!AppConstants.isValidMobileE164(normalizedMobile) || password.isBlank()) {
                _statusBanner.value = "Enter a valid registered mobile number and password."
                return@launch
            }
            _authBusy.value = true
            backendAuthClient.loginWithMobilePassword(normalizedMobile, password)
                .onSuccess { user ->
                    userAuthRepository.recordLoginTimestamp(user.uid, user.email)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage
                }
            _authBusy.value = false
        }
    }

    fun sendPhoneOtp(
        activity: Activity,
        mobileRaw: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null
    ) {
        val normalized = AppConstants.normalizeBangladeshOrE164Mobile(mobileRaw)
        if (!AppConstants.isValidMobileE164(normalized)) {
            _statusBanner.value = "Enter a valid E.164 or Bangladesh mobile number (01XXXXXXXXX)."
            return
        }
        phoneOtpHelper.sendOtp(activity, normalized, resendToken) { state ->
            _phoneOtpState.value = state
            if (state is PhoneOtpDispatchState.Failed) {
                _statusBanner.value = state.message
            }
        }
    }

    fun verifyPhoneOtpCode(
        verificationId: String,
        smsCode: String,
        linkToCurrentUser: Boolean
    ) {
        if (smsCode.trim().length < 4) {
            _statusBanner.value = "Enter the SMS verification code."
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            phoneOtpHelper.verifyOtpCode(verificationId, smsCode, linkToCurrentUser)
                .onSuccess {
                    _phoneOtpState.value = PhoneOtpDispatchState.Idle
                    _statusBanner.value = "Mobile number credential verified."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Invalid or expired OTP code."
                }
            _authBusy.value = false
        }
    }

    fun sendPasswordResetOtp(mobileRaw: String) {
        viewModelScope.launch {
            val normalized = AppConstants.normalizeBangladeshOrE164Mobile(mobileRaw)
            if (!AppConstants.isValidMobileE164(normalized)) {
                _statusBanner.value = "Enter a valid registered mobile number."
                return@launch
            }
            _authBusy.value = true
            backendAuthClient.sendPasswordResetOtp(normalized)
                .onSuccess { res ->
                    _statusBanner.value = "OTP sent (expires in ${res.expiresInSeconds}s)."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage
                }
            _authBusy.value = false
        }
    }

    fun resetPasswordWithOtp(mobileRaw: String, otpCode: String, newPassword: String) {
        viewModelScope.launch {
            val normalized = AppConstants.normalizeBangladeshOrE164Mobile(mobileRaw)
            if (!AppConstants.isValidMobileE164(normalized) || otpCode.isBlank() || newPassword.length < 8) {
                _statusBanner.value = "Provide valid mobile, OTP code, and an 8+ character password."
                return@launch
            }
            _authBusy.value = true
            backendAuthClient.resetPasswordWithOtp(normalized, otpCode.trim(), newPassword)
                .onSuccess {
                    _statusBanner.value = "Password updated and signed in securely."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage
                }
            _authBusy.value = false
        }
    }

    fun completeOnboarding(
        firebaseUser: FirebaseUser,
        fullName: String,
        mobileInput: String,
        referralCode: String,
        age18PlusConfirmed: Boolean,
        termsAccepted: Boolean
    ) {
        viewModelScope.launch {
            _authBusy.value = true
            _statusBanner.value = null
            userAuthRepository.completeUserOnboarding(
                firebaseUser = firebaseUser,
                fullNameInput = fullName,
                mobileInput = mobileInput,
                referralCodeInput = referralCode,
                age18PlusConfirmed = age18PlusConfirmed,
                termsAccepted = termsAccepted
            ).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save profile."
            }
            _authBusy.value = false
        }
    }

    fun updateProfile(
        uid: String,
        displayName: String,
        avatarUrl: String?,
        bio: String?,
        preferredLanguage: String
    ) {
        viewModelScope.launch {
            _authBusy.value = true
            userAuthRepository.updateProfile(uid, displayName, avatarUrl, bio, preferredLanguage)
                .onSuccess { _statusBanner.value = "Profile saved." }
                .onFailure { _statusBanner.value = it.localizedMessage }
            _authBusy.value = false
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            _authBusy.value = true
            googleAuthHelper.signOut(context)
            _phoneOtpState.value = PhoneOtpDispatchState.Idle
            _statusBanner.value = null
            _authBusy.value = false
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }
}
