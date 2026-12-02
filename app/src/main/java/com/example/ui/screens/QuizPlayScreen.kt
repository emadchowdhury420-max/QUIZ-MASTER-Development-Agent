package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ads.StartIoAdsManager
import com.example.domain.model.AdvertisementSettings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.QuizSessionState

@Composable
fun QuizPlayScreen(
    state: QuizSessionState.Playing,
    onSelectOption: (Int, Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onAbandon: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmExitDialog by remember { mutableStateOf(false) }

    BackHandler { confirmExitDialog = true }

    if (confirmExitDialog) {
        AlertDialog(
            onDismissRequest = { confirmExitDialog = false },
            title = { Text("Leave Active Quiz?") },
            text = { Text("Your countdown continues server-side once started. Submit your answers before leaving or exit now.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmExitDialog = false
                    onAbandon()
                }) {
                    Text("Exit Quiz")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExitDialog = false }) {
                    Text("Resume")
                }
            }
        )
    }

    val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
    val selectedOption = state.selectedOptions.getOrNull(state.currentIndex) ?: -1
    val progress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1).toFloat()
    val minutes = state.remainingSeconds / 60
    val seconds = state.remainingSeconds % 60
    val formattedTime = "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Quiz Header & Timer (ZERO ads rendered here!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${state.mode.titleBn} • ${state.category.titleBn}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "প্রশ্ন ${state.currentIndex + 1} / ${state.questions.size} • ${currentQuestion.difficulty.uppercase()}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (state.remainingSeconds <= 15) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )

            // Question Card (1 question at a time)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!currentQuestion.historicalPeriod.isNullOrBlank()) {
                        Text(
                            text = "সময়কাল: ${currentQuestion.historicalPeriod}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = currentQuestion.promptBn,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 4 Selectable Options
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(currentQuestion.optionsBn.indices.toList()) { idx ->
                    val optionText = currentQuestion.optionsBn[idx]
                    val isSelected = selectedOption == idx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectOption(state.currentIndex, idx) }
                            .testTag("quiz_option_$idx"),
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectOption(state.currentIndex, idx) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                            )
                        }
                    }
                }
            }

            // Navigation Controls (Previous / Next / Submit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.height(48.dp).testTag("quiz_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Previous")
                }

                if (state.currentIndex < state.questions.lastIndex) {
                    Button(
                        onClick = onNext,
                        modifier = Modifier.height(48.dp).testTag("quiz_next_button")
                    ) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = onSubmit,
                        modifier = Modifier.height(48.dp).testTag("quiz_submit_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Submit Quiz")
                    }
                }
            }
        }
    }
}

@Composable
fun QuizSubmittingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text("Submitting answers securely...", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun QuizResultScreen(
    state: QuizSessionState.Completed,
    adSettings: AdvertisementSettings,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = LocalContext.current as? Activity

    BackHandler { onDone() }

    // Optional frequency-capped Start.io interstitial strictly AFTER quiz completion
    LaunchedEffect(state.attemptId) {
        StartIoAdsManager.maybeShowPostResultInterstitial(
            activity = activity,
            settings = adSettings,
            isQuizActive = false
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (state.timedOut) "Time Expired — Quiz Submitted" else "Quiz Submitted Successfully",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.modeTitleBn} • ${state.categoryTitleBn}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily)
                    )
                    Text(
                        text = "Attempt ID: ${state.attemptId} • Answered ${state.answeredCount}/${state.totalQuestions}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    if (state.xpAwarded != null) {
                        Text(
                            text = "Verified XP Earned: +${state.xpAwarded} XP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(text = state.statusMessage, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Text(
                text = "Your Recorded Responses & References",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(state.reviewPrompts) { summary ->
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }
        }

        item {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_result_done_button")
            ) {
                Text("Back to Quizzes")
            }
        }
    }
}
