package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.config.AppConstants
import com.example.domain.model.AdvertisementSettings
import com.example.domain.model.AppSettings
import com.example.domain.model.QuizCategory
import com.example.domain.model.QuizModeConfig
import com.example.ui.components.MetricPillCard
import com.example.ui.components.StatusFeedbackBanner
import com.example.ui.theme.ChampionshipGold500
import com.example.ui.theme.EmeraldWin500
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.AdminDashboardViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

enum class AdminSection(val label: String) {
    OVERVIEW("1. Overview"),
    USERS("2. Users"),
    QUIZ_QUESTIONS("3. Quiz & Bank"),
    RESULTS_XP("4. Results & XP"),
    LEADERBOARD_WINNERS("5. Winners"),
    REWARDS("6. Rewards"),
    REFERRALS("7. Referrals"),
    WITHDRAWALS("8. Withdrawals"),
    ADS("9. Ads"),
    REVENUE("10. Revenue"),
    NOTIFICATIONS("11. Notifications"),
    AUDIT_SECURITY("12. Audit & Security"),
    APP_SETTINGS("13. Settings")
}

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminDashboardViewModel,
    modes: List<QuizModeConfig>,
    categories: List<QuizCategory>,
    adSettings: AdvertisementSettings,
    appSettings: AppSettings,
    modifier: Modifier = Modifier
) {
    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val questions by adminViewModel.questions.collectAsStateWithLifecycle()
    val attempts by adminViewModel.attempts.collectAsStateWithLifecycle()
    val withdrawals by adminViewModel.withdrawals.collectAsStateWithLifecycle()
    val referrals by adminViewModel.referrals.collectAsStateWithLifecycle()
    val revenueSnapshots by adminViewModel.revenueSnapshots.collectAsStateWithLifecycle()
    val auditLogs by adminViewModel.auditLogs.collectAsStateWithLifecycle()
    val admins by adminViewModel.adminAccounts.collectAsStateWithLifecycle()
    val busy by adminViewModel.busy.collectAsStateWithLifecycle()
    val statusMsg by adminViewModel.statusMessage.collectAsStateWithLifecycle()

    var selectedSection by rememberSaveable { mutableStateOf(AdminSection.OVERVIEW) }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Super Admin Control Center (13 Modules)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AdminSection.entries, key = { it.name }) { section ->
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSection = section },
                            label = { Text(section.label) },
                            modifier = Modifier.testTag("admin_section_${section.name}")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (statusMsg != null) {
                item {
                    StatusFeedbackBanner(
                        message = statusMsg.orEmpty(),
                        isError = statusMsg?.contains("fail", ignoreCase = true) == true ||
                            statusMsg?.contains("denied", ignoreCase = true) == true ||
                            statusMsg?.contains("required", ignoreCase = true) == true,
                        onDismiss = { adminViewModel.clearMessage() }
                    )
                }
            }

            when (selectedSection) {
                AdminSection.OVERVIEW -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricPillCard("Users", "${users.size}", Icons.Outlined.Group, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            MetricPillCard("Questions", "${questions.size}", Icons.Outlined.Quiz, EmeraldWin500, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricPillCard("Pending Payouts", "${withdrawals.count { it.status == "pending" }}", Icons.Outlined.Payments, ChampionshipGold500, Modifier.weight(1f))
                            MetricPillCard("Audit Logs", "${auditLogs.size}", Icons.Outlined.Security, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("One-Tap Official Catalog Publisher", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Publishes the 5 configurable quiz modes, 20 Bangla categories, 8 subcategories, 21 historical/contemporary personalities, 49 verified questions + isolated answer keys, ad settings, and daily/weekly BDT prize pools into Firestore.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = { adminViewModel.publishSeedCatalog() },
                                    enabled = !busy,
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_publish_seed_button")
                                ) {
                                    Icon(Icons.Filled.CloudUpload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Publish Official Catalog & 49 Questions")
                                }
                            }
                        }
                    }
                }

                AdminSection.USERS -> {
                    item { Text("User Accounts (${users.size})", style = MaterialTheme.typography.titleLarge) }
                    items(users, key = { it.userId }) { user ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(user.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${user.role.uppercase()} • ${user.status.uppercase()}", style = MaterialTheme.typography.labelSmall)
                                }
                                Text(
                                    text = "UID: ${user.userId.take(12)} • Mobile: ${user.mobileNumber ?: "—"} • Verify: ${user.accountVerificationStatus}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { adminViewModel.verifyUserAccount(user) }, enabled = !busy) {
                                        Text("Mark Verified")
                                    }
                                    Button(onClick = { adminViewModel.toggleUserSuspension(user) }, enabled = !busy) {
                                        Text(if (user.status == "active") "Suspend" else "Reactivate")
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.QUIZ_QUESTIONS -> {
                    item {
                        Button(
                            onClick = { adminViewModel.publishSeedCatalog() },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Sync / Publish Canonical Seed Bank (49 Questions)")
                        }
                    }
                    item { Text("Configurable Quiz Modes", style = MaterialTheme.typography.titleMedium) }
                    items(modes, key = { it.modeKey }) { mode ->
                        var qCountText by rememberSaveable(mode.modeKey, mode.questionCount) { mutableStateOf(mode.questionCount.toString()) }
                        var timeText by rememberSaveable(mode.modeKey, mode.timePerQuestionSeconds) { mutableStateOf(mode.timePerQuestionSeconds.toString()) }
                        var xpText by rememberSaveable(mode.modeKey, mode.xpPerCorrect) { mutableStateOf(mode.xpPerCorrect.toString()) }

                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${mode.title} (${mode.titleBn})", style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily), fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(qCountText, { qCountText = it }, label = { Text("Qs") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(timeText, { timeText = it }, label = { Text("Sec/Q") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(xpText, { xpText = it }, label = { Text("XP/Q") }, modifier = Modifier.weight(1f))
                                }
                                OutlinedButton(
                                    onClick = {
                                        adminViewModel.updateQuizMode(
                                            mode.copy(
                                                questionCount = qCountText.toIntOrNull() ?: mode.questionCount,
                                                timePerQuestionSeconds = timeText.toIntOrNull() ?: mode.timePerQuestionSeconds,
                                                xpPerCorrect = xpText.toIntOrNull() ?: mode.xpPerCorrect
                                            )
                                        )
                                    },
                                    enabled = !busy
                                ) {
                                    Text("Save Mode Settings")
                                }
                            }
                        }
                    }

                    item {
                        NewQuestionAdminCard(
                            categories = categories,
                            busy = busy,
                            onCreateQuestion = { catId, prompt, opts, correctIdx, exp, diff, src, xp ->
                                adminViewModel.createPublishedQuestion(catId, prompt, opts, correctIdx, exp, diff, src, xp, 20)
                            }
                        )
                    }

                    item { Text("Live Published Questions (${questions.size})", style = MaterialTheme.typography.titleMedium) }
                    items(questions.take(25), key = { it.id }) { q ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(q.promptBn, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily), fontWeight = FontWeight.SemiBold)
                                Text("${q.categoryId} • ${q.difficulty} • ${q.status} • Source: ${q.sourceReference}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                AdminSection.RESULTS_XP -> {
                    item { Text("Quiz Attempts Verification Queue", style = MaterialTheme.typography.titleLarge) }
                    items(attempts, key = { it.id }) { attempt ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${attempt.mode.uppercase()} • ${attempt.id}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily))
                                    Text(attempt.status.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Text("User: ${attempt.userId} • Answered: ${attempt.answersCount}/${attempt.questionIds.size}", style = MaterialTheme.typography.bodySmall)
                                if (attempt.status == "submitted") {
                                    Button(onClick = { adminViewModel.verifyAndScoreAttempt(attempt) }, enabled = !busy) {
                                        Text("Verify Answer Keys & Award Competition XP")
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.LEADERBOARD_WINNERS -> {
                    item {
                        AnnouncementPublisherCard(busy = busy) { type, key, title, summary ->
                            adminViewModel.publishAnnouncement(type, key, title, summary)
                        }
                    }
                }

                AdminSection.REWARDS -> {
                    item {
                        RewardsBudgetAdminCard(busy = busy) { isWeekly, tiers, budget ->
                            adminViewModel.updateRewardBudget(isWeekly, tiers, budget)
                        }
                    }
                    item {
                        CreditCashRewardCard(busy = busy) { uid, amountTaka, reason ->
                            adminViewModel.awardCashPrize(uid, amountTaka, reason)
                        }
                    }
                }

                else -> {
                    adminExtendedSections(
                        section = selectedSection,
                        busy = busy,
                        withdrawals = withdrawals,
                        referrals = referrals,
                        revenueSnapshots = revenueSnapshots,
                        auditLogs = auditLogs,
                        admins = admins,
                        adSettings = adSettings,
                        appSettings = appSettings,
                        adminViewModel = adminViewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun NewQuestionAdminCard(
    categories: List<QuizCategory>,
    busy: Boolean,
    onCreateQuestion: (String, String, List<String>, Int, String, String, String, Int) -> Unit
) {
    var catId by rememberSaveable { mutableStateOf(categories.firstOrNull()?.id ?: "cat_bd_history") }
    var prompt by rememberSaveable { mutableStateOf("") }
    var opt0 by rememberSaveable { mutableStateOf("") }
    var opt1 by rememberSaveable { mutableStateOf("") }
    var opt2 by rememberSaveable { mutableStateOf("") }
    var opt3 by rememberSaveable { mutableStateOf("") }
    var correctIdx by rememberSaveable { mutableIntStateOf(0) }
    var explanation by rememberSaveable { mutableStateOf("") }
    var sourceRef by rememberSaveable { mutableStateOf("Banglapedia") }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add Verified Bangla Question", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(catId, { catId = it }, label = { Text("Category ID (e.g., cat_bd_history)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(prompt, { prompt = it }, label = { Text("Question Prompt (Bangla)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(opt0, { opt0 = it }, label = { Text("Option A (Index 0)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(opt1, { opt1 = it }, label = { Text("Option B (Index 1)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(opt2, { opt2 = it }, label = { Text("Option C (Index 2)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(opt3, { opt3 = it }, label = { Text("Option D (Index 3)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..3).forEach { idx ->
                    FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans #$idx") })
                }
            }
            OutlinedTextField(explanation, { explanation = it }, label = { Text("Post-Completion Explanation (Bangla)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(sourceRef, { sourceRef = it }, label = { Text("Verified Source Reference") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onCreateQuestion(catId, prompt, listOf(opt0, opt1, opt2, opt3), correctIdx, explanation, "medium", sourceRef, 12)
                    prompt = ""
                    opt0 = ""
                    opt1 = ""
                    opt2 = ""
                    opt3 = ""
                    explanation = ""
                },
                enabled = !busy && prompt.isNotBlank() && opt0.isNotBlank() && opt1.isNotBlank() && opt2.isNotBlank() && opt3.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Publish Question & Isolated Answer Key")
            }
        }
    }
}

@Composable
private fun AnnouncementPublisherCard(
    busy: Boolean,
    onPublish: (String, String, String, String) -> Unit
) {
    var periodType by rememberSaveable { mutableStateOf("weekly") }
    var periodKey by rememberSaveable { mutableStateOf(AppConstants.currentWeeklyPeriodKey()) }
    var title by rememberSaveable { mutableStateOf("Friday Championship Top-3 Winners") }
    var summary by rememberSaveable { mutableStateOf("") }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Publish Competition Winners (Friday Announcement)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = periodType == "weekly", onClick = { periodType = "weekly" }, label = { Text("Weekly") })
                FilterChip(selected = periodType == "daily", onClick = { periodType = "daily" }, label = { Text("Daily") })
            }
            OutlinedTextField(periodKey, { periodKey = it }, label = { Text("Period Key") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(title, { title = it }, label = { Text("Announcement Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(summary, { summary = it }, label = { Text("Verified Winners Summary") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { onPublish(periodType, periodKey, title, summary) },
                enabled = !busy && summary.length >= 4,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Publish Official Announcement")
            }
        }
    }
}

@Composable
private fun RewardsBudgetAdminCard(
    busy: Boolean,
    onUpdateBudget: (Boolean, List<Long>, Long) -> Unit
) {
    var isWeekly by rememberSaveable { mutableStateOf(false) }
    var budgetTaka by rememberSaveable { mutableStateOf("210") }
    var tiersCsv by rememberSaveable { mutableStateOf("100,50,30,20,10") }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Configure Daily / Weekly BDT Prize Pools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isWeekly,
                    onClick = {
                        isWeekly = false
                        tiersCsv = "100,50,30,20,10"
                        budgetTaka = "210"
                    },
                    label = { Text("Daily Tiers") }
                )
                FilterChip(
                    selected = isWeekly,
                    onClick = {
                        isWeekly = true
                        tiersCsv = "1000,500,300"
                        budgetTaka = "1800"
                    },
                    label = { Text("Weekly Tiers") }
                )
            }
            OutlinedTextField(tiersCsv, { tiersCsv = it }, label = { Text("Prize Tiers BDT CSV") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(budgetTaka, { budgetTaka = it }, label = { Text("Backed Available Budget (BDT ৳)") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val tiers = tiersCsv.split(",").mapNotNull { it.trim().toLongOrNull() }.ifEmpty { listOf(100L) }
                    onUpdateBudget(isWeekly, tiers, budgetTaka.toLongOrNull() ?: tiers.sum())
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Prize Configuration")
            }
        }
    }
}

@Composable
private fun CreditCashRewardCard(
    busy: Boolean,
    onCredit: (String, Long, String) -> Unit
) {
    var targetUid by rememberSaveable { mutableStateOf("") }
    var amountTaka by rememberSaveable { mutableStateOf("100") }
    var reason by rememberSaveable { mutableStateOf("Daily #1 Prize Winner") }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Credit Verified Prize Winner Wallet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(targetUid, { targetUid = it }, label = { Text("Winner User ID") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(amountTaka, { amountTaka = it }, label = { Text("Cash Reward (BDT ৳)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(reason, { reason = it }, label = { Text("Audit Reason") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { onCredit(targetUid.trim(), amountTaka.toLongOrNull() ?: 0L, reason) },
                enabled = !busy && targetUid.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Credit Cash Reward")
            }
        }
    }
}
