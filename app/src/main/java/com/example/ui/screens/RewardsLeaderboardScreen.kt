package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.config.AppConstants
import com.example.core.error.UiState
import com.example.domain.model.CompetitionAnnouncement
import com.example.domain.model.DailyReward
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.Referral
import com.example.domain.model.ReferralCommission
import com.example.domain.model.UserAccount
import com.example.domain.model.UserProfile
import com.example.domain.model.WeeklyReward
import com.example.domain.model.XpTransaction
import com.example.ui.components.MetricPillCard
import com.example.ui.theme.ChampionshipGold500
import com.example.ui.theme.EmeraldWin500
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsLeaderboardScreen(
    account: UserAccount?,
    profile: UserProfile?,
    dailyPeriodKey: String,
    weeklyPeriodKey: String,
    dailyLeaderboardState: UiState<List<LeaderboardEntry>>,
    weeklyLeaderboardState: UiState<List<LeaderboardEntry>>,
    announcements: List<CompetitionAnnouncement>,
    dailyRewards: List<DailyReward>,
    weeklyRewards: List<WeeklyReward>,
    xpTransactions: List<XpTransaction>,
    referrals: List<Referral>,
    referralCommissions: List<ReferralCommission>,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Leaderboards") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("BDT Prizes") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Refer & Earn") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // XP Breakdown Banner (Referral XP isolated from Weekly XP)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPillCard("Daily XP", "${profile?.dailyXp ?: 0}", Icons.Filled.EmojiEvents, ChampionshipGold500, Modifier.weight(1f))
                        MetricPillCard("Weekly Comp XP", "${profile?.weeklyXp ?: 0}", Icons.Filled.MilitaryTech, EmeraldWin500, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPillCard("Referral XP", "${profile?.referralXp ?: 0}", Icons.Outlined.GroupAdd, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        MetricPillCard("Total XP", "${profile?.totalXp ?: 0}", Icons.Filled.EmojiEvents, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                    Text(
                        text = "Fair Play Policy: Referral XP is tracked in a separate bucket and never counts toward Daily/Weekly Competition Leaderboards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    val dailyList = (dailyLeaderboardState as? UiState.Success)?.data.orEmpty()
                    val weeklyList = (weeklyLeaderboardState as? UiState.Success)?.data.orEmpty()

                    item {
                        Text("Weekly Championship ($weeklyPeriodKey)", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Top 3 winners are announced every Friday and historical rankings are archived.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (weeklyList.isEmpty()) {
                        item {
                            EmptySectionCard("No weekly leaderboard entries recorded yet for $weeklyPeriodKey.")
                        }
                    } else {
                        items(weeklyList.take(10), key = { "w_${it.id}" }) { entry ->
                            LeaderboardRowCard(entry)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Daily Leaderboard ($dailyPeriodKey)", style = MaterialTheme.typography.titleLarge)
                    }
                    if (dailyList.isEmpty()) {
                        item {
                            EmptySectionCard("No daily competition entries recorded yet for $dailyPeriodKey.")
                        }
                    } else {
                        items(dailyList.take(15), key = { "d_${it.id}" }) { entry ->
                            LeaderboardRowCard(entry)
                        }
                    }

                    if (xpTransactions.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Verified XP Ledger", style = MaterialTheme.typography.titleMedium)
                        }
                        items(xpTransactions.take(15), key = { it.id }) { tx ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${tx.sourceType} (${tx.bucket})", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = if (tx.countsTowardWeekly) "Counts toward Weekly Leaderboard" else "Excluded from Weekly Leaderboard",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "+${tx.amount} XP",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = EmeraldWin500,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Text("Daily BDT Rewards (৳)", style = MaterialTheme.typography.titleLarge)
                    }
                    val activeDaily = dailyRewards.firstOrNull()
                    val dailyTiers = activeDaily?.prizeTiersPaisa ?: AppConstants.DEFAULT_DAILY_PRIZE_TIERS_PAISA
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = activeDaily?.title ?: "Standard Daily Competition Prizes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                dailyTiers.forEachIndexed { idx, paisa ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Rank #${idx + 1}", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = AppConstants.formatBdt(paisa),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = EmeraldWin500,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "Pool: ${AppConstants.formatBdt(dailyTiers.sum())} • Backed Budget: ${AppConstants.formatBdt(activeDaily?.availableBudgetPaisa ?: dailyTiers.sum())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Text("Weekly BDT Championship (Friday Announcement)", style = MaterialTheme.typography.titleLarge)
                    }
                    val activeWeekly = weeklyRewards.firstOrNull()
                    val weeklyTiers = activeWeekly?.prizeTiersPaisa ?: AppConstants.DEFAULT_WEEKLY_PRIZE_TIERS_PAISA
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = activeWeekly?.title ?: "Weekly Top 3 Champions",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                weeklyTiers.forEachIndexed { idx, paisa ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Weekly #${idx + 1}", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = AppConstants.formatBdt(paisa),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "Winners verified & announced on ${activeWeekly?.announcementDay ?: "Friday"} • Pool capped by available funds.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item {
                        Text("Official Result Announcements", style = MaterialTheme.typography.titleMedium)
                    }
                    if (announcements.isEmpty()) {
                        item { EmptySectionCard("Friday Top-3 winner announcements will appear here once published by Super Admin.") }
                    } else {
                        items(announcements, key = { it.id }) { ann ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Outlined.Campaign, contentDescription = null, tint = ChampionshipGold500)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("${ann.title} (${ann.announcementDay})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(ann.winnerSummary, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val refCode = account?.referralCode.orEmpty()
                    val inviteLink = "https://quizmaster.app/invite/$refCode"

                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Earn ৳5 Per Qualified Referral", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Your friend must: (1) verify their mobile number, (2) complete 5 valid quizzes, and (3) pass 7-day anti-fraud validation. Self-referrals and duplicates are automatically rejected.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Your Referral Code", style = MaterialTheme.typography.labelSmall)
                                            Text(
                                                text = refCode.ifEmpty { "—" },
                                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { clipboard.setText(AnnotatedString(refCode)) },
                                                enabled = refCode.isNotEmpty(),
                                                modifier = Modifier.testTag("copy_referral_code_button")
                                            ) {
                                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Copy")
                                            }
                                            Button(
                                                onClick = {
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "Join QUIZ MASTER (18+): LEARN • PLAY • WIN! Use my referral code $refCode or visit $inviteLink"
                                                        )
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "Share Quiz Master Referral"))
                                                },
                                                enabled = refCode.isNotEmpty()
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Share")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val pendingCount = referrals.count { it.status == "pending" }
                        val qualifiedCount = referrals.count { it.status == "qualified" }
                        val rejectedCount = referrals.count { it.status == "rejected" }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricPillCard("Pending", "$pendingCount", Icons.Outlined.GroupAdd, ChampionshipGold500, Modifier.weight(1f))
                            MetricPillCard("Qualified", "$qualifiedCount", Icons.Outlined.GroupAdd, EmeraldWin500, Modifier.weight(1f))
                            MetricPillCard("Rejected", "$rejectedCount", Icons.Outlined.GroupAdd, MaterialTheme.colorScheme.error, Modifier.weight(1f))
                        }
                    }

                    item { Text("Referral Validation Status", style = MaterialTheme.typography.titleMedium) }
                    if (referrals.isEmpty()) {
                        item { EmptySectionCard("No referred friends yet. Share your code above to start earning ৳5 commissions.") }
                    } else {
                        items(referrals, key = { it.id }) { ref ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("User ${ref.referredUserId.take(8)}…", style = MaterialTheme.typography.titleSmall)
                                        Text(ref.status.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "Mobile Verified: ${if (ref.referredMobileVerified) "Yes" else "No"} • Valid Quizzes: ${ref.validQuizzesCompleted}/5 • ${ref.validationDaysRequired}-day rule",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (!ref.rejectionReason.isNullOrBlank()) {
                                        Text("Reason: ${ref.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    if (referralCommissions.isNotEmpty()) {
                        item { Text("Commission History (৳5)", style = MaterialTheme.typography.titleMedium) }
                        items(referralCommissions, key = { it.id }) { comm ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Referral ${comm.referralId.take(10)} (${comm.status})", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = AppConstants.formatBdt(comm.amountPaisa),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = EmeraldWin500,
                                        fontWeight = FontWeight.Bold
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
private fun LeaderboardRowCard(entry: LeaderboardEntry) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    fontWeight = FontWeight.Bold,
                    color = if (entry.rank <= 3) ChampionshipGold500 else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(38.dp)
                )
                Column {
                    Text(entry.displayName, style = MaterialTheme.typography.titleSmall)
                    Text("${entry.winsCount} quiz wins", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                text = "${entry.competitionXp} XP",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = EmeraldWin500,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptySectionCard(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        )
    }
}
