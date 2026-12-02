package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.error.UiState
import com.example.domain.model.HistoricalPersonality
import com.example.domain.model.NotificationBroadcast
import com.example.domain.model.Question
import com.example.domain.model.QuizCategory
import com.example.domain.model.QuizModeConfig
import com.example.domain.model.QuizSubcategory
import com.example.domain.model.UserProfile
import com.example.ui.components.BrandHeroHeader
import com.example.ui.components.MetricPillCard
import com.example.ui.components.StatusFeedbackBanner
import com.example.ui.theme.ChampionshipGold500
import com.example.ui.theme.EmeraldWin500
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NotoSansBengaliFontFamily

@Composable
fun QuizHomeScreen(
    profile: UserProfile?,
    modesState: UiState<List<QuizModeConfig>>,
    categoriesState: UiState<List<QuizCategory>>,
    subcategories: List<QuizSubcategory>,
    personalities: List<HistoricalPersonality>,
    publishedQuestionsState: UiState<List<Question>>,
    notifications: List<NotificationBroadcast>,
    isAdmin: Boolean,
    errorBanner: String?,
    onDismissError: () -> Unit,
    onStartQuiz: (QuizModeConfig, QuizCategory, String?, List<Question>) -> Unit,
    onOpenAdminCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = (modesState as? UiState.Success)?.data.orEmpty()
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val publishedPool = (publishedQuestionsState as? UiState.Success)?.data.orEmpty()

    var selectedModeKey by remember(modes) { mutableStateOf(modes.firstOrNull()?.modeKey ?: "quick") }
    val activeMode = modes.firstOrNull { it.modeKey == selectedModeKey } ?: modes.firstOrNull()

    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedSubcategoryId by remember { mutableStateOf<String?>(null) }
    var expandedPersonalityId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BrandHeroHeader(
                subtitle = "Welcome, ${profile?.displayName ?: "Challenger"} • Level ${profile?.currentLevel ?: 1}",
                badgeText = "${publishedPool.size} Qs LIVE"
            )
        }

        if (errorBanner != null) {
            item {
                StatusFeedbackBanner(message = errorBanner, isError = true, onDismiss = onDismissError)
            }
        }

        if (publishedPool.isEmpty() && publishedQuestionsState is UiState.Success) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Question Bank Not Published Yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = if (isAdmin) {
                                "Open Super Admin -> Quiz & Questions to publish all 5 modes, 20 Bangla categories, 21 personalities, and 49 sourced questions into Firestore."
                            } else {
                                "Your Super Admin has not published the initial Bangla question bank into Firestore yet."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (isAdmin) {
                            Button(onClick = onOpenAdminCatalog, modifier = Modifier.testTag("admin_quick_seed_cta")) {
                                Text("Open Super Admin Publisher")
                            }
                        }
                    }
                }
            }
        }

        // Notifications Banner
        if (notifications.isNotEmpty()) {
            item {
                val latest = notifications.first()
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(latest.title, style = MaterialTheme.typography.labelLarge)
                            Text(latest.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // KPI XP Summary Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPillCard(
                    label = "Daily XP",
                    value = "${profile?.dailyXp ?: 0}",
                    icon = Icons.Filled.Bolt,
                    accentColor = ChampionshipGold500,
                    modifier = Modifier.weight(1f)
                )
                MetricPillCard(
                    label = "Weekly XP",
                    value = "${profile?.weeklyXp ?: 0}",
                    icon = Icons.Filled.EmojiEvents,
                    accentColor = EmeraldWin500,
                    modifier = Modifier.weight(1f)
                )
                MetricPillCard(
                    label = "Total XP",
                    value = "${profile?.totalXp ?: 0}",
                    icon = Icons.Filled.Star,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quiz Modes Carousel (5 Configurable Modes)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Quiz Mode", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(modes, key = { it.modeKey }) { mode ->
                        val isSelected = activeMode?.modeKey == mode.modeKey
                        Card(
                            modifier = Modifier
                                .width(196.dp)
                                .clickable { selectedModeKey = mode.modeKey }
                                .testTag("mode_card_${mode.modeKey}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mode.titleBn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${mode.questionCount} Qs • ${mode.timePerQuestionSeconds}s/Q",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                    )
                                }
                                Text(
                                    text = "+${mode.xpPerCorrect} XP / correct",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldWin500
                                )
                            }
                        }
                    }
                }
            }
        }

        // 20 Educational Categories in Bangla
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Educational Categories (২০টি বিষয়ভিত্তিক ক্যাটাগরি)",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                )
                Text(
                    text = "Tap a category to filter subcategories or start immediately with ${activeMode?.title ?: "Quick Quiz"}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(categories.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { cat ->
                    val countInCat = publishedPool.count { it.categoryId == cat.id }
                    val isSelected = selectedCategoryId == cat.id
                    val accent = runCatching { Color(android.graphics.Color.parseColor(cat.accentHex)) }
                        .getOrDefault(MaterialTheme.colorScheme.primary)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedCategoryId = if (isSelected) null else cat.id
                                selectedSubcategoryId = null
                            }
                            .testTag("category_card_${cat.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(accent, shape = RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$countInCat Qs",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = cat.titleBn,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Button(
                                onClick = {
                                    if (activeMode != null) {
                                        onStartQuiz(activeMode, cat, if (isSelected) selectedSubcategoryId else null, publishedPool)
                                    }
                                },
                                enabled = activeMode != null && publishedPool.isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("start_quiz_${cat.id}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Optional Subcategory Chips for Selected Category
        val matchingSubs = subcategories.filter { it.categoryId == selectedCategoryId }
        if (matchingSubs.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Subcategories",
                        style = MaterialTheme.typography.titleSmall
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchingSubs, key = { it.id }) { sub ->
                            FilterChip(
                                selected = selectedSubcategoryId == sub.id,
                                onClick = {
                                    selectedSubcategoryId = if (selectedSubcategoryId == sub.id) null else sub.id
                                },
                                label = {
                                    Text(
                                        text = sub.titleBn,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Historical & Contemporary Personalities Knowledge Explorer (All 21 Figures)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Historical & Contemporary Profiles (২১ জন ব্যক্তিত্ব)",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                    )
                }
                Text(
                    text = "Balanced educational study notes distinguishing verified historical records from disputed commentary.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(personalities, key = { it.id }) { person ->
            val expanded = expandedPersonalityId == person.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedPersonalityId = if (expanded) null else person.id },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = person.nameBn,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${person.nameEn} • ${person.periodLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = person.roleSummary,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily)
                    )
                    if (expanded) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmeraldWin500)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Verified Historical Context", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = person.verifiedContext,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily)
                                )
                                if (!person.disputedNotes.isNullOrBlank()) {
                                    Text(
                                        text = "বিতর্ক ও ভিন্নমত: ${person.disputedNotes}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = "Source: ${person.sourceReference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
