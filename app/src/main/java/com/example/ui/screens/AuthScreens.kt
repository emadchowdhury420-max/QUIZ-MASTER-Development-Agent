package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.auth.PhoneOtpDispatchState
import com.example.ui.components.BrandHeroHeader
import com.example.ui.components.StatusFeedbackBanner
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthEntryScreen(
    authBusy: Boolean,
    statusBanner: String?,
    phoneOtpState: PhoneOtpDispatchState,
    isBackendConfigured: Boolean,
    onDismissBanner: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onMobileLogin: (String, String) -> Unit,
    onMobileRegister: (String, String, String, String, String, Boolean, Boolean) -> Unit,
    onSendPhoneOtp: (Activity, String) -> Unit,
    onVerifyPhoneOtp: (String, String) -> Unit,
    onSendResetOtp: (String) -> Unit,
    onResetPasswordWithOtp: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BrandHeroHeader(
                subtitle = stringResource(R.string.age_notice_18_plus),
                badgeText = "18+ ONLY"
            )

            if (statusBanner != null) {
                StatusFeedbackBanner(
                    message = statusBanner,
                    isError = statusBanner.contains("fail", ignoreCase = true) ||
                        statusBanner.contains("not configured", ignoreCase = true) ||
                        statusBanner.contains("error", ignoreCase = true),
                    onDismiss = onDismissBanner
                )
            }

            // Primary provisioned Google Sign-In via Jetpack Credential Manager
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Instant Secure Sign-In",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Recommended for players and administrators via verified Google Identity.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onGoogleSignIn,
                        enabled = !authBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_signin_button")
                    ) {
                        if (authBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(text = stringResource(R.string.sign_in_with_google))
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    PrimaryTabRow(selectedTabIndex = selectedTab) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Login") })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Register") })
                        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("OTP & Reset") })
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    when (selectedTab) {
                        0 -> MobileLoginTab(
                            authBusy = authBusy,
                            isBackendConfigured = isBackendConfigured,
                            onLogin = onMobileLogin,
                            onSwitchToReset = { selectedTab = 2 }
                        )
                        1 -> MobileRegisterTab(
                            authBusy = authBusy,
                            isBackendConfigured = isBackendConfigured,
                            onRegister = onMobileRegister
                        )
                        else -> OtpAndRecoveryTab(
                            authBusy = authBusy,
                            activity = activity,
                            phoneOtpState = phoneOtpState,
                            isBackendConfigured = isBackendConfigured,
                            onSendPhoneOtp = onSendPhoneOtp,
                            onVerifyPhoneOtp = onVerifyPhoneOtp,
                            onSendResetOtp = onSendResetOtp,
                            onResetPasswordWithOtp = onResetPasswordWithOtp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MobileLoginTab(
    authBusy: Boolean,
    isBackendConfigured: Boolean,
    onLogin: (String, String) -> Unit,
    onSwitchToReset: () -> Unit
) {
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isBackendConfigured) {
            Text(
                text = stringResource(R.string.error_auth_backend_unconfigured),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        OutlinedTextField(
            value = mobile,
            onValueChange = { mobile = it },
            label = { Text("Registered Mobile Number") },
            placeholder = { Text("017XXXXXXXX or +88017XXXXXXXX") },
            leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_mobile_input")
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onSwitchToReset) {
                Text("Forgot Password / OTP")
            }
            Button(
                onClick = { onLogin(mobile, password) },
                enabled = !authBusy && isBackendConfigured,
                modifier = Modifier.testTag("mobile_login_button")
            ) {
                Text("Login")
            }
        }
    }
}

@Composable
private fun MobileRegisterTab(
    authBusy: Boolean,
    isBackendConfigured: Boolean,
    onRegister: (String, String, String, String, String, Boolean, Boolean) -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var referralCode by rememberSaveable { mutableStateOf("") }
    var age18Plus by rememberSaveable { mutableStateOf(false) }
    var termsAccepted by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isBackendConfigured) {
            Text(
                text = "Note: Password-based registration hashes credentials via Argon2id on the configured AUTH_API_BASE_URL server.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("register_name_input")
        )
        OutlinedTextField(
            value = mobile,
            onValueChange = { mobile = it },
            label = { Text("Mobile Number") },
            placeholder = { Text("017XXXXXXXX") },
            leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("register_mobile_input")
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (8+ chars)") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = referralCode,
            onValueChange = { referralCode = it },
            label = { Text("Referral Code (Optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = age18Plus, onCheckedChange = { age18Plus = it })
            Text(
                text = "I confirm I am at least 18 years old.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = termsAccepted, onCheckedChange = { termsAccepted = it })
            Text(
                text = "I accept the Quiz Master Terms & Privacy Policy.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Button(
            onClick = {
                onRegister(fullName, mobile, password, confirmPassword, referralCode, age18Plus, termsAccepted)
            },
            enabled = !authBusy && isBackendConfigured,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("register_submit_button")
        ) {
            Text("Create Account")
        }
    }
}

@Composable
private fun OtpAndRecoveryTab(
    authBusy: Boolean,
    activity: Activity?,
    phoneOtpState: PhoneOtpDispatchState,
    isBackendConfigured: Boolean,
    onSendPhoneOtp: (Activity, String) -> Unit,
    onVerifyPhoneOtp: (String, String) -> Unit,
    onSendResetOtp: (String) -> Unit,
    onResetPasswordWithOtp: (String, String, String) -> Unit
) {
    var phoneInput by rememberSaveable { mutableStateOf("") }
    var smsCode by rememberSaveable { mutableStateOf("") }
    var resetMobile by rememberSaveable { mutableStateOf("") }
    var resetOtp by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Firebase Phone OTP Sign-In",
            style = MaterialTheme.typography.titleSmall
        )
        OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it },
            label = { Text("Mobile Number (+8801...)") },
            leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { activity?.let { onSendPhoneOtp(it, phoneInput) } },
                enabled = !authBusy && activity != null && phoneOtpState !is PhoneOtpDispatchState.Sending
            ) {
                Text(if (phoneOtpState is PhoneOtpDispatchState.Sending) "Sending SMS..." else "Send OTP SMS")
            }
        }

        if (phoneOtpState is PhoneOtpDispatchState.CodeSent) {
            OutlinedTextField(
                value = smsCode,
                onValueChange = { smsCode = it },
                label = { Text("Enter 6-Digit SMS OTP") },
                leadingIcon = { Icon(Icons.Outlined.Sms, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onVerifyPhoneOtp(phoneOtpState.verificationId, smsCode) },
                enabled = !authBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Verify OTP & Sign In")
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text(
            text = "OTP Password Recovery (Server-Side)",
            style = MaterialTheme.typography.titleSmall
        )
        OutlinedTextField(
            value = resetMobile,
            onValueChange = { resetMobile = it },
            label = { Text("Account Mobile Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = { onSendResetOtp(resetMobile) },
            enabled = !authBusy && isBackendConfigured
        ) {
            Text("Send Recovery OTP")
        }
        OutlinedTextField(
            value = resetOtp,
            onValueChange = { resetOtp = it },
            label = { Text("Recovery OTP Code") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Password (8+ chars)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onResetPasswordWithOtp(resetMobile, resetOtp, newPassword) },
            enabled = !authBusy && isBackendConfigured,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset Password")
        }
    }
}

@Composable
fun OnboardingCompletionScreen(
    firebaseUser: FirebaseUser,
    busy: Boolean,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onSubmitOnboarding: (String, String, String, Boolean, Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by rememberSaveable { mutableStateOf(firebaseUser.displayName.orEmpty()) }
    var mobileInput by rememberSaveable { mutableStateOf(firebaseUser.phoneNumber.orEmpty()) }
    var referralCode by rememberSaveable { mutableStateOf("") }
    var age18Plus by rememberSaveable { mutableStateOf(false) }
    var termsAccepted by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BrandHeroHeader(subtitle = "Complete your 18+ player verification to enter Quiz Master.")

            if (statusBanner != null) {
                StatusFeedbackBanner(message = statusBanner, isError = true, onDismiss = onDismissBanner)
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Account Setup & 18+ Compliance", style = MaterialTheme.typography.titleMedium)
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_fullname_input")
                    )
                    OutlinedTextField(
                        value = mobileInput,
                        onValueChange = { mobileInput = it },
                        label = { Text("Mobile Number (for bKash/Nagad & OTP)") },
                        placeholder = { Text("017XXXXXXXX") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_mobile_input")
                    )
                    OutlinedTextField(
                        value = referralCode,
                        onValueChange = { referralCode = it },
                        label = { Text("Referral Code (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_referral_input")
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = age18Plus,
                            onCheckedChange = { age18Plus = it },
                            modifier = Modifier.testTag("onboarding_age18_checkbox")
                        )
                        Text(
                            text = "I confirm I am 18 years of age or older.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            modifier = Modifier.testTag("onboarding_terms_checkbox")
                        )
                        Text(
                            text = "I accept Quiz Master Terms, Fair-Play Rules & Privacy Policy.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(onClick = onSignOut, enabled = !busy) {
                            Text("Switch Account")
                        }
                        Button(
                            onClick = { onSubmitOnboarding(fullName, mobileInput, referralCode, age18Plus, termsAccepted) },
                            enabled = !busy,
                            modifier = Modifier.testTag("onboarding_complete_button")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enter Quiz Master")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuspendedAccountScreen(
    fullName: String,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 460.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.GppBad,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Account Suspended",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "$fullName, your Quiz Master account is currently suspended pending fair-play review.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Button(onClick = onSignOut) {
                    Text(stringResource(R.string.sign_out))
                }
            }
        }
    }
}
