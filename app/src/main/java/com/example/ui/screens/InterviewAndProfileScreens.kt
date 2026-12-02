package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.DifficultyLevel
import com.example.data.model.InterviewSessionRecord
import com.example.data.model.UserProfile
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.MockInterviewUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterviewScreen(
    selectedCareer: String,
    mockState: MockInterviewUiState,
    pastReports: List<InterviewSessionRecord>,
    onStartInterview: (role: String, category: String, difficulty: String, level: String, count: Int) -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onResetInterview: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var targetRole by remember(selectedCareer) { mutableStateOf(selectedCareer.ifBlank { "AI Engineer Intern" }) }
    var category by remember { mutableStateOf("Technical") }
    var difficulty by remember { mutableStateOf(DifficultyLevel.INTERMEDIATE.name) }
    var expLevel by remember { mutableStateOf("Student / Intern") }
    var questionCount by remember { mutableIntStateOf(4) }
    var answerInput by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }

    val speechAvailable = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    val speechRecognizer = remember(context) {
        if (speechAvailable) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                onNotify("Voice capture ended; you can type your answer anytime.")
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    answerInput = if (answerInput.isBlank()) spoken else "$answerInput $spoken"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose { speechRecognizer?.destroy() }
    }

    fun startVoiceListening() {
        if (speechRecognizer == null) {
            onNotify("Speech recognition unavailable on this device. Use text mode.")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        }
        isListening = true
        speechRecognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceListening() else onNotify("Microphone denied. Text interview fallback is ready.")
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SectionHeader(
                title = "AI Interview Preparation Studio",
                subtitle = "1-question-at-a-time mock interviews with voice/text support & transparent rubrics"
            )
        }

        if (!mockState.active && mockState.completedReport == null) {
            item {
                GlassCard {
                    OutlinedTextField(targetRole, { targetRole = it }, label = { Text("Target Role / Company Focus") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text("Interview Category", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Technical", "HR", "Behavioral", "Coding", "Aptitude", "Company-Specific").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Difficulty & Questions", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DifficultyLevel.entries.forEach { d ->
                            FilterChip(selected = difficulty == d.name, onClick = { difficulty = d.name }, label = { Text(d.label) })
                        }
                        listOf(3, 4, 5).forEach { count ->
                            FilterChip(selected = questionCount == count, onClick = { questionCount = count }, label = { Text("${count} Qs") })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onStartInterview(targetRole, category, difficulty, expLevel, questionCount) },
                        colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start Live AI Mock Interview")
                    }
                }
            }
        }

        if (mockState.active) {
            item {
                GlassCard(borderColor = CareerTheme.colors.cyan) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge("Question ${mockState.currentQuestionIndex} of ${mockState.totalQuestions}", CareerTheme.colors.cyan)
                        OutlinedButton(onClick = onResetInterview) { Text("End") }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (mockState.currentQuestion.isNotBlank()) {
                        Text(mockState.currentQuestion, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = { answerInput = it },
                        label = { Text("Your Answer (type or tap Mic)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                if (isListening) {
                                    speechRecognizer?.stopListening()
                                    isListening = false
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startVoiceListening() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        ) {
                            Icon(if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic, null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isListening) "Stop Mic" else "Voice")
                        }
                        Button(
                            onClick = {
                                val text = answerInput.trim()
                                if (text.isNotEmpty()) {
                                    answerInput = ""
                                    onSubmitAnswer(text)
                                }
                            },
                            enabled = answerInput.isNotBlank() && !mockState.isEvaluating,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Submit Answer")
                        }
                    }
                }
            }
        }

        if (mockState.isEvaluating) {
            item { AiLoadingCard("Evaluating answer & preparing feedback...") }
        }
        mockState.errorMessage?.let { err ->
            item { AiErrorBanner(err) }
        }

        items(mockState.evaluations) { (q, eval) ->
            GlassCard {
                Text("Feedback for: $q", style = MaterialTheme.typography.titleSmall, color = CareerTheme.colors.cyan)
                Spacer(Modifier.height(6.dp))
                Text("Strengths: ${eval.strengths}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.success)
                Text("Improve: ${eval.weaknesses}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.warning)
                Text("Suggested Better Answer: ${eval.improvedAnswer}", style = MaterialTheme.typography.bodySmall)
                Text("Observable Response Notes: ${eval.observableNotes}", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
            }
        }

        mockState.completedReport?.let { report ->
            item {
                GlassCard(borderColor = CareerTheme.colors.success) {
                    SectionHeader(
                        title = "Completed Interview Report",
                        subtitle = "${report.targetRole} • ${report.category}",
                        action = {
                            OutlinedButton(onClick = onResetInterview) {
                                Icon(Icons.Rounded.Refresh, null)
                                Spacer(Modifier.width(4.dp))
                                Text("New")
                            }
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    SkillProgressBar("Communication Quality", report.communicationScore, 90)
                    Spacer(Modifier.height(6.dp))
                    SkillProgressBar("Technical Accuracy", report.technicalScore, 90)
                    Spacer(Modifier.height(6.dp))
                    SkillProgressBar("Relevance", report.relevanceScore, 90)
                    Spacer(Modifier.height(6.dp))
                    SkillProgressBar("Answer Structure", report.structureScore, 90)
                    Spacer(Modifier.height(8.dp))
                    Text("Practice Topics: ${report.practiceTopics.joinToString()}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                }
            }
        }

        item {
            SectionHeader("Past Interview Reports", "${pastReports.size} sessions")
        }
        itemsIndexed(pastReports, key = { idx, r -> r.id.ifBlank { "int_${idx}_${r.targetRole}" } }) { _, r ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${r.targetRole} (${r.category})", style = MaterialTheme.typography.titleSmall)
                    val avg = (r.communicationScore + r.technicalScore + r.relevanceScore + r.structureScore) / 4
                    StatusBadge("$avg% Avg", CareerTheme.colors.violet)
                }
                Spacer(Modifier.height(4.dp))
                Text(r.overallFeedback, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary, maxLines = 3)
            }
        }
    }
}

private enum class ProfileOptionPage(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    PROFILE_INFO("Profile & Onboarding", "Academic details, career goals & wizard answers", Icons.Rounded.Badge),
    AI_COACH("AI Coach & Goals", "Coach tone, readiness target & daily study goal", Icons.Rounded.Psychology),
    APPEARANCE("Appearance & Layout", "Dark SaaS theme & dashboard density", Icons.Rounded.Palette),
    DATA_ACCOUNT("Demo Data & Account", "Load/reset sample data or sign out", Icons.Rounded.Dataset)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    profile: UserProfile,
    isDemoMode: Boolean,
    prefs: com.example.data.preferences.WorkspacePreferences,
    onToggleTheme: () -> Unit,
    onSelectCoachTone: (String) -> Unit,
    onSelectReadinessTarget: (Int) -> Unit,
    onSelectDailyGoal: (Int) -> Unit,
    onToggleCompactCards: () -> Unit,
    onEditOnboarding: () -> Unit,
    onSeedDemoData: () -> Unit,
    onSignOutOrExitDemo: () -> Unit
) {
    var activePage by remember { mutableStateOf<ProfileOptionPage?>(null) }

    BackHandler(enabled = activePage != null) {
        activePage = null
    }

    if (activePage == null) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SectionHeader("Options & Settings", "Tap a category to open its dedicated options page")
            }
            ProfileOptionPage.entries.forEach { page ->
                item {
                    val accent = when (page) {
                        ProfileOptionPage.PROFILE_INFO -> CareerTheme.colors.violet
                        ProfileOptionPage.AI_COACH -> CareerTheme.colors.cyan
                        ProfileOptionPage.APPEARANCE -> CareerTheme.colors.success
                        ProfileOptionPage.DATA_ACCOUNT -> CareerTheme.colors.warning
                    }
                    GlassCard(
                        onClick = { activePage = page },
                        borderColor = accent.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(page.icon, contentDescription = null, tint = accent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(page.title, style = MaterialTheme.typography.titleMedium)
                                Text(page.subtitle, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open ${page.title}", tint = accent)
                        }
                    }
                }
            }
        }
        return
    }

    val currentPage = activePage ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { activePage = null }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Options")
            }
            Column {
                Text(currentPage.title, style = MaterialTheme.typography.titleMedium)
                Text(currentPage.subtitle, style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (currentPage) {
                ProfileOptionPage.PROFILE_INFO -> item {
                    GlassCard {
                        Text(profile.fullName, style = MaterialTheme.typography.headlineMedium)
                        Text(profile.email, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                        Spacer(Modifier.height(6.dp))
                        Text("${profile.degree} ${profile.branch} • ${profile.collegeName}", style = MaterialTheme.typography.bodySmall)
                        Text("Career Goal: ${profile.selectedCareer.ifBlank { profile.desiredRole }}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onEditOnboarding,
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Edit Onboarding & Career Answers") }
                    }
                }

                ProfileOptionPage.AI_COACH -> item {
                    GlassCard {
                        Text("Preferred AI Coach Tone", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Encouraging Mentor", "Direct & Technical", "Recruiter Lens").forEach { tone ->
                                FilterChip(
                                    selected = prefs.aiCoachTone == tone,
                                    onClick = { onSelectCoachTone(tone) },
                                    label = { Text(tone) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Target Career Readiness Score", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(75, 80, 85, 90, 95).forEach { target ->
                                FilterChip(
                                    selected = prefs.readinessTarget == target,
                                    onClick = { onSelectReadinessTarget(target) },
                                    label = { Text("$target%") }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Daily Study Focus Goal", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(30, 60, 90, 120).forEach { mins ->
                                FilterChip(
                                    selected = prefs.dailyGoalMinutes == mins,
                                    onClick = { onSelectDailyGoal(mins) },
                                    label = { Text("${mins}m / day") }
                                )
                            }
                        }
                    }
                }

                ProfileOptionPage.APPEARANCE -> item {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark SaaS Theme", style = MaterialTheme.typography.titleSmall)
                                Text("Default #0B1020 obsidian or optional light mode", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            }
                            Switch(checked = prefs.isDarkTheme, onCheckedChange = { onToggleTheme() })
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Compact Dashboard Density", style = MaterialTheme.typography.titleSmall)
                                Text("Tighter vertical card spacing for high-density view", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            }
                            Switch(checked = prefs.compactCards, onCheckedChange = { onToggleCompactCards() })
                        }
                    }
                }

                ProfileOptionPage.DATA_ACCOUNT -> {
                    item {
                        GlassCard {
                            Text("Competition Demonstration Data", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (isDemoMode) "Running in Local Competition Demo Mode with sample student, mentor, and admin data."
                                else "Populate your cloud account with sample student roadmap, skills, projects, and reports for quick exploration.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CareerTheme.colors.textSecondary
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(onClick = onSeedDemoData, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (isDemoMode) "Reset Demo Workspace" else "Load Sample Demo Data to Cloud")
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onSignOutOrExitDemo,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = CareerTheme.colors.error)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isDemoMode) "Exit Demo Mode" else "Sign Out", color = CareerTheme.colors.error)
                        }
                    }
                }
            }
        }
    }
}
