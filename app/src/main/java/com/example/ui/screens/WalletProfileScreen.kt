package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.auth.PhoneOtpDispatchState
import com.example.core.config.AppConstants
import com.example.core.error.UiState
import com.example.domain.model.AppSettings
import com.example.domain.model.UserAccount
import com.example.domain.model.UserProfile
import com.example.domain.model.Wallet
import com.example.domain.model.WithdrawalRequest
import com.example.ui.components.MetricPillCard
import com.example.ui.components.StatusFeedbackBanner
import com.example.ui.theme.ChampionshipGold500
import com.example.ui.theme.EmeraldWin500
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WalletProfileScreen(
    account: UserAccount?,
    profile: UserProfile?,
    walletState: UiState<Wallet?>,
    withdrawals: List<WithdrawalRequest>,
    appSettings: AppSettings,
    phoneOtpState: PhoneOtpDispatchState,
    walletBusy: Boolean,
    authBusy: Boolean,
    feedbackMessage: String?,
    onDismissFeedback: () -> Unit,
    onSubmitWithdrawal: (Wallet?, Long, String, String, String) -> Unit,
    onUpdateProfile: (String, String?, String?, String) -> Unit,
    onSendLinkPhoneOtp: (Activity, String) -> Unit,
    onVerifyLinkPhoneOtp: (String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val wallet = (walletState as? UiState.Success)?.data
    val effectiveMinPaisa = maxOf(appSettings.minWithdrawalPaisa, AppConstants.DEFAULT_MIN_WITHDRAWAL_PAISA)

    var selectedMethod by rememberSaveable { mutableStateOf("bkash") }
    var paymentNumber by rememberSaveable { mutableStateOf(account?.mobileNumber.orEmpty()) }
    var amountTaka by rememberSaveable { mutableStateOf("100") }

    var editName by rememberSaveable(profile?.displayName) { mutableStateOf(profile?.displayName ?: account?.fullName.orEmpty()) }
    var editBio by rememberSaveable(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var selectedAvatarUri by rememberSaveable(profile?.avatarUrl) { mutableStateOf(profile?.avatarUrl) }
    var preferredLanguage by rememberSaveable(profile?.preferredLanguage) { mutableStateOf(profile?.preferredLanguage ?: "bn") }
    var otpMobileInput by rememberSaveable(account?.mobileNumber) { mutableStateOf(account?.mobileNumber.orEmpty()) }
    var otpCodeInput by rememberSaveable { mutableStateOf("") }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedAvatarUri = uri.toString().take(500)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (feedbackMessage != null) {
            item {
                StatusFeedbackBanner(
                    message = feedbackMessage,
                    isError = feedbackMessage.contains("fail", ignoreCase = true) ||
                        feedbackMessage.contains("insufficient", ignoreCase = true) ||
                        feedbackMessage.contains("minimum", ignoreCase = true) ||
                        feedbackMessage.contains("valid", ignoreCase = true),
                    onDismiss = onDismissFeedback
                )
            }
        }

        // Phase 5 User Wallet: 5 Separated BDT Balances
        item {
            Text("BDT Wallet (বাংলাদেশি টাকা)", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricPillCard(
                        label = "Available Balance",
                        value = AppConstants.formatBdt(wallet?.availableBalancePaisa ?: 0L),
                        icon = Icons.Filled.AccountBalanceWallet,
                        accentColor = EmeraldWin500,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPillCard(
                        label = "Pending Balance",
                        value = AppConstants.formatBdt(wallet?.pendingBalancePaisa ?: 0L),
                        icon = Icons.Outlined.HourglassTop,
                        accentColor = ChampionshipGold500,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricPillCard(
                        label = "Cash Rewards",
                        value = AppConstants.formatBdt(wallet?.cashRewardsPaisa ?: 0L),
                        icon = Icons.Outlined.Payments,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPillCard(
                        label = "Referral Comm.",
                        value = AppConstants.formatBdt(wallet?.referralCommissionPaisa ?: 0L),
                        icon = Icons.Outlined.Payments,
                        modifier = Modifier.weight(1f)
                    )
                }
                MetricPillCard(
                    label = "Total Withdrawn (Lifetime)",
                    value = AppConstants.formatBdt(wallet?.totalWithdrawnPaisa ?: 0L),
                    icon = Icons.Filled.CheckCircle,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // bKash & Nagad Withdrawal Submission Form
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Request Withdrawal (bKash / Nagad)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Minimum withdrawal: ${AppConstants.formatBdt(effectiveMinPaisa)}. Payouts are manually verified and paid by Super Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = selectedMethod == "bkash",
                            onClick = { selectedMethod = "bkash" },
                            label = { Text("bKash") },
                            modifier = Modifier.testTag("method_bkash_chip")
                        )
                        FilterChip(
                            selected = selectedMethod == "nagad",
                            onClick = { selectedMethod = "nagad" },
                            label = { Text("Nagad") },
                            modifier = Modifier.testTag("method_nagad_chip")
                        )
                    }
                    OutlinedTextField(
                        value = paymentNumber,
                        onValueChange = { paymentNumber = it },
                        label = { Text("${selectedMethod.uppercase()} Account Number") },
                        placeholder = { Text("017XXXXXXXX") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("withdrawal_number_input")
                    )
                    OutlinedTextField(
                        value = amountTaka,
                        onValueChange = { amountTaka = it },
                        label = { Text("Amount (BDT ৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("withdrawal_amount_input")
                    )
                    Button(
                        onClick = {
                            onSubmitWithdrawal(wallet, effectiveMinPaisa, amountTaka, selectedMethod, paymentNumber)
                        },
                        enabled = !walletBusy && wallet != null && !wallet.frozen,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("withdrawal_submit_button")
                    ) {
                        Text("Submit Withdrawal Request")
                    }
                }
            }
        }

        // Withdrawal History
        item { Text("Withdrawal History", style = MaterialTheme.typography.titleMedium) }
        if (withdrawals.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "No withdrawal requests yet.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    )
                }
            }
        } else {
            items(withdrawals, key = { it.id }) { wd ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "${wd.method.uppercase()} • ${wd.paymentNumber}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = AppConstants.formatBdt(wd.amountPaisa),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Status: ${wd.status.uppercase()}${wd.transactionId?.let { " • TxID: $it" }.orEmpty()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (wd.status == "paid") EmeraldWin500 else MaterialTheme.colorScheme.primary
                        )
                        if (!wd.reviewNote.isNullOrBlank()) {
                            Text("Admin Note: ${wd.reviewNote}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp)) }

        // Complete User Profile (Phase 2)
        item { Text("Player Profile & Security", style = MaterialTheme.typography.titleLarge) }
        item {
            val regDate = account?.createdAt?.toDate()?.let {
                SimpleDateFormat("dd MMM yyyy", Locale.US).format(it)
            } ?: "Just registered"

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (!selectedAvatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = selectedAvatarUri,
                                contentDescription = stringResource(R.string.cd_profile_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.quiz_master_emblem),
                                contentDescription = stringResource(R.string.cd_profile_avatar),
                                modifier = Modifier.size(64.dp).clip(CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(account?.fullName ?: "Quiz Player", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "UID: ${account?.userId?.take(12) ?: "—"}…",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                            )
                            Text(
                                text = "Referral: ${account?.referralCode ?: "—"} • Joined $regDate",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Badge, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Verification: ${account?.accountVerificationStatus?.uppercase() ?: "UNVERIFIED"} • Mobile: ${account?.mobileNumber ?: "Unlinked"}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("pick_profile_photo_button")
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Profile Photo (Photo Picker)")
                    }

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Bio / Study Focus") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = preferredLanguage == "bn",
                            onClick = { preferredLanguage = "bn" },
                            label = { Text("বাংলা (BN)") }
                        )
                        FilterChip(
                            selected = preferredLanguage == "en",
                            onClick = { preferredLanguage = "en" },
                            label = { Text("English (EN)") }
                        )
                    }
                    Button(
                        onClick = { onUpdateProfile(editName, selectedAvatarUri, editBio, preferredLanguage) },
                        enabled = !authBusy,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button")
                    ) {
                        Text("Save Profile Changes")
                    }

                    if (account?.mobileVerified != true) {
                        HorizontalDivider()
                        Text("Link & Verify Mobile Credential (Firebase Phone OTP)", style = MaterialTheme.typography.labelLarge)
                        OutlinedTextField(
                            value = otpMobileInput,
                            onValueChange = { otpMobileInput = it },
                            label = { Text("Mobile (+8801XXXXXXXXX)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { activity?.let { onSendLinkPhoneOtp(it, otpMobileInput) } },
                            enabled = activity != null && !authBusy
                        ) {
                            Icon(Icons.Outlined.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send Real SMS OTP")
                        }
                        if (phoneOtpState is PhoneOtpDispatchState.CodeSent) {
                            OutlinedTextField(
                                value = otpCodeInput,
                                onValueChange = { otpCodeInput = it },
                                label = { Text("Enter SMS Code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onVerifyLinkPhoneOtp(phoneOtpState.verificationId, otpCodeInput) },
                                enabled = !authBusy
                            ) {
                                Text("Confirm OTP")
                            }
                        }
                    }

                    HorizontalDivider()
                    OutlinedButton(
                        onClick = onSignOut,
                        enabled = !authBusy,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sign_out))
                    }
                }
            }
        }
    }
}
