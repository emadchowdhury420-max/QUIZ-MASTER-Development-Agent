package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.config.AppConstants
import com.example.domain.model.AdminAccount
import com.example.domain.model.AdvertisementSettings
import com.example.domain.model.AppSettings
import com.example.domain.model.AuditLog
import com.example.domain.model.Referral
import com.example.domain.model.RevenueSnapshot
import com.example.domain.model.WithdrawalRequest
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AdminDashboardViewModel

fun LazyListScope.adminExtendedSections(
    section: AdminSection,
    busy: Boolean,
    withdrawals: List<WithdrawalRequest>,
    referrals: List<Referral>,
    revenueSnapshots: List<RevenueSnapshot>,
    auditLogs: List<AuditLog>,
    admins: List<AdminAccount>,
    adSettings: AdvertisementSettings,
    appSettings: AppSettings,
    adminViewModel: AdminDashboardViewModel
) {
    when (section) {
        AdminSection.REFERRALS -> {
            item { Text("Referral & ৳5 Commission Management (${referrals.size})", style = MaterialTheme.typography.titleLarge) }
            items(referrals, key = { it.id }) { ref ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Code: ${ref.referralCodeUsed}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(ref.status.uppercase(), style = MaterialTheme.typography.labelSmall)
                        }
                        Text("Referrer: ${ref.referrerUserId.take(10)} -> Referred: ${ref.referredUserId.take(10)}", style = MaterialTheme.typography.bodySmall)
                        Text("Mobile Verified: ${ref.referredMobileVerified} • Quizzes: ${ref.validQuizzesCompleted}/5", style = MaterialTheme.typography.bodySmall)
                        if (ref.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { adminViewModel.processReferral(ref, true, null) }, enabled = !busy) {
                                    Text("Qualify & Pay ৳5")
                                }
                                OutlinedButton(
                                    onClick = { adminViewModel.processReferral(ref, false, "Failed 7-day validation") },
                                    enabled = !busy
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }

        AdminSection.WITHDRAWALS -> {
            item { Text("bKash & Nagad Withdrawal Queue (${withdrawals.size})", style = MaterialTheme.typography.titleLarge) }
            items(withdrawals, key = { it.id }) { wd ->
                var txIdInput by rememberSaveable(wd.id) { mutableStateOf(wd.transactionId.orEmpty()) }
                var noteInput by rememberSaveable(wd.id) { mutableStateOf(wd.reviewNote.orEmpty()) }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${wd.method.uppercase()} • ${wd.paymentNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(AppConstants.formatBdt(wd.amountPaisa), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily))
                        }
                        Text("Status: ${wd.status.uppercase()} • UID: ${wd.userId}", style = MaterialTheme.typography.bodySmall)
                        if (wd.status in listOf("pending", "approved", "processing")) {
                            OutlinedTextField(txIdInput, { txIdInput = it }, label = { Text("bKash/Nagad Transaction ID") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(noteInput, { noteInput = it }, label = { Text("Review Note") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { adminViewModel.reviewWithdrawal(wd, "processing", null, noteInput) }, enabled = !busy) {
                                    Text("Processing")
                                }
                                Button(onClick = { adminViewModel.reviewWithdrawal(wd, "paid", txIdInput, noteInput) }, enabled = !busy) {
                                    Text("Mark Paid")
                                }
                                OutlinedButton(onClick = { adminViewModel.reviewWithdrawal(wd, "rejected", null, noteInput) }, enabled = !busy) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }

        AdminSection.ADS -> {
            item {
                var bannerEnabled by rememberSaveable(adSettings.bannerEnabled) { mutableStateOf(adSettings.bannerEnabled) }
                var interstitialEnabled by rememberSaveable(adSettings.interstitialEnabled) { mutableStateOf(adSettings.interstitialEnabled) }
                var cooldownText by rememberSaveable(adSettings.interstitialCooldownSec) { mutableStateOf(adSettings.interstitialCooldownSec.toString()) }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Advertisement Management (Start.io App 211152589)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Policy Lock: Ads NEVER display during an active quiz, rewarded ad-click incentives are permanently disabled, and Advertica 728x90 HTML tag remains disabled until WebView permission is verified.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Enable Bottom Banner Ads")
                            Switch(checked = bannerEnabled, onCheckedChange = { bannerEnabled = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Enable Post-Result Interstitial Ads")
                            Switch(checked = interstitialEnabled, onCheckedChange = { interstitialEnabled = it })
                        }
                        OutlinedTextField(cooldownText, { cooldownText = it }, label = { Text("Interstitial Frequency Cooldown (sec)") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                adminViewModel.updateAdSettings(
                                    adSettings.copy(
                                        bannerEnabled = bannerEnabled,
                                        interstitialEnabled = interstitialEnabled,
                                        interstitialCooldownSec = cooldownText.toIntOrNull() ?: 120
                                    )
                                )
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Ad Settings")
                        }
                    }
                }
            }
        }

        AdminSection.REVENUE -> {
            item {
                var periodKey by rememberSaveable { mutableStateOf(AppConstants.currentCompetitionDate()) }
                var adRev by rememberSaveable { mutableStateOf("0") }
                var prizeLiab by rememberSaveable { mutableStateOf("210") }
                var refLiab by rememberSaveable { mutableStateOf("0") }
                var settled by rememberSaveable { mutableStateOf("0") }
                var notes by rememberSaveable { mutableStateOf("") }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Record Revenue & Liability Snapshot (BDT ৳)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(periodKey, { periodKey = it }, label = { Text("Period Key") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(adRev, { adRev = it }, label = { Text("Ad Rev ৳") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(prizeLiab, { prizeLiab = it }, label = { Text("Prize Liab ৳") }, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(refLiab, { refLiab = it }, label = { Text("Ref Liab ৳") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(settled, { settled = it }, label = { Text("Settled ৳") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                adminViewModel.recordRevenue(
                                    periodKey,
                                    adRev.toLongOrNull() ?: 0L,
                                    prizeLiab.toLongOrNull() ?: 0L,
                                    refLiab.toLongOrNull() ?: 0L,
                                    settled.toLongOrNull() ?: 0L,
                                    notes
                                )
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Revenue Snapshot")
                        }
                    }
                }
            }
            items(revenueSnapshots, key = { it.id }) { rev ->
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(rev.periodKey, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Ad Rev: ${AppConstants.formatBdt(rev.adRevenuePaisa)} • Prize Liab: ${AppConstants.formatBdt(rev.prizeLiabilityPaisa)} • Settled: ${AppConstants.formatBdt(rev.payoutsSettledPaisa)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        AdminSection.NOTIFICATIONS -> {
            item {
                var title by rememberSaveable { mutableStateOf("") }
                var message by rememberSaveable { mutableStateOf("") }
                var audience by rememberSaveable { mutableStateOf("all_users") }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Broadcast In-App Notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("all_users", "competition_winners", "maintenance").forEach { aud ->
                                FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud) })
                            }
                        }
                        OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(message, { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                adminViewModel.broadcastNotification(title, message, audience)
                                title = ""
                                message = ""
                            },
                            enabled = !busy && title.length >= 2 && message.length >= 4,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Publish Notification")
                        }
                    }
                }
            }
        }

        AdminSection.AUDIT_SECURITY -> {
            item { Text("Registered Admins (${admins.size}) & Security Audit Trail", style = MaterialTheme.typography.titleLarge) }
            items(auditLogs, key = { it.id }) { log ->
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${log.action.uppercase()} • ${log.targetCollection}/${log.targetDocumentId}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily))
                        Text(log.summary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        AdminSection.APP_SETTINGS -> {
            item {
                var minWdTaka by rememberSaveable(appSettings.minWithdrawalPaisa) { mutableStateOf((appSettings.minWithdrawalPaisa / 100L).toString()) }
                var maxDailyTaka by rememberSaveable(appSettings.maxDailyWithdrawalPaisa) { mutableStateOf((appSettings.maxDailyWithdrawalPaisa / 100L).toString()) }
                var refCommTaka by rememberSaveable(appSettings.referralCommissionPaisa) { mutableStateOf((appSettings.referralCommissionPaisa / 100L).toString()) }
                var xpRate by rememberSaveable(appSettings.xpPerCorrectAnswer) { mutableStateOf(appSettings.xpPerCorrectAnswer.toString()) }
                var maintenance by rememberSaveable(appSettings.maintenanceMode) { mutableStateOf(appSettings.maintenanceMode) }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Global Application Settings (18+ & BDT Limits)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Maintenance Mode")
                            Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                        }
                        OutlinedTextField(minWdTaka, { minWdTaka = it }, label = { Text("Min Withdrawal (BDT ৳, >= 100)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(maxDailyTaka, { maxDailyTaka = it }, label = { Text("Max Daily Withdrawal (BDT ৳)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(refCommTaka, { refCommTaka = it }, label = { Text("Referral Commission (BDT ৳)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(xpRate, { xpRate = it }, label = { Text("Base XP Per Correct Answer") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                adminViewModel.saveAppSettings(
                                    appSettings.copy(
                                        maintenanceMode = maintenance,
                                        minWithdrawalPaisa = (minWdTaka.toLongOrNull() ?: 100L) * 100L,
                                        maxDailyWithdrawalPaisa = (maxDailyTaka.toLongOrNull() ?: 5000L) * 100L,
                                        referralCommissionPaisa = (refCommTaka.toLongOrNull() ?: 5L) * 100L,
                                        xpPerCorrectAnswer = xpRate.toIntOrNull() ?: 10
                                    )
                                )
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Global Settings")
                        }
                    }
                }
            }
        }

        else -> {}
    }
}
