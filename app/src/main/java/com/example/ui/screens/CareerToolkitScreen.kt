package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CareerReadinessBreakdown
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ReadinessCircularGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState
import kotlinx.coroutines.delay

private enum class ToolkitSubPage(val title: String, val subtitle: String, val icon: ImageVector) {
    FOCUS("Deep Focus Study Timer", "Track study sprints & log workspace hours", Icons.Rounded.Timer),
    OUTREACH("AI Outreach Composer", "Recruiter emails, LinkedIn referrals & coffee chats", Icons.Rounded.MailOutline),
    OFFERS("Offer & Path Decision Studio", "Compare offers & get negotiation tips", Icons.Rounded.Balance),
    SIMULATOR("Readiness What-If Simulator", "Preview how pillar gains lift your score", Icons.Rounded.Speed)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareerToolkitScreen(
    selectedCareer: String,
    readiness: CareerReadinessBreakdown,
    readinessTarget: Int,
    outreachAiState: AiTaskState<String>,
    offerDecisionAiState: AiTaskState<String>,
    onLogFocusSession: (minutes: Int, topic: String) -> Unit,
    onGenerateOutreach: (type: String, role: String, company: String, tone: String, notes: String) -> Unit,
    onAnalyzeOfferDecision: (optA: String, detA: String, optB: String, detB: String, priorities: String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeSubPage by remember { mutableStateOf<ToolkitSubPage?>(null) }

    BackHandler(enabled = activeSubPage != null) {
        activeSubPage = null
    }

    if (activeSubPage == null) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SectionHeader(
                    title = "Career Toolkit",
                    subtitle = "Choose an option below to open its dedicated tool page"
                )
            }
            ToolkitSubPage.entries.forEach { page ->
                item {
                    val accent = when (page) {
                        ToolkitSubPage.FOCUS -> CareerTheme.colors.cyan
                        ToolkitSubPage.OUTREACH -> CareerTheme.colors.violet
                        ToolkitSubPage.OFFERS -> CareerTheme.colors.success
                        ToolkitSubPage.SIMULATOR -> CareerTheme.colors.warning
                    }
                    GlassCard(
                        onClick = { activeSubPage = page },
                        borderColor = accent.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth().testTag("toolkit_option_${page.name.lowercase()}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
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

    val currentSubPage = activeSubPage ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { activeSubPage = null }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Career Toolkit")
            }
            Column {
                Text(currentSubPage.title, style = MaterialTheme.typography.titleMedium)
                Text(currentSubPage.subtitle, style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
            }
        }

        when (currentSubPage) {
            ToolkitSubPage.FOCUS -> {
                var presetMinutes by remember { mutableIntStateOf(25) }
                var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
                var running by remember { mutableStateOf(false) }
                var studyTopic by remember(selectedCareer) {
                    mutableStateOf("${selectedCareer.ifBlank { "DSA & System Design" }} Practice")
                }

                LaunchedEffect(running) {
                    while (running && remainingSeconds > 0) {
                        delay(1000L)
                        remainingSeconds -= 1
                    }
                    if (running && remainingSeconds == 0) {
                        running = false
                        onLogFocusSession(presetMinutes, studyTopic)
                        onNotify("Focus sprint complete! Logged ${presetMinutes}m.")
                    }
                }

                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                val timeLabel = "%02d:%02d".format(mins, secs)
                val progress = 1f - (remainingSeconds.toFloat() / (presetMinutes * 60).coerceAtLeast(1))

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard(borderColor = CareerTheme.colors.cyan.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(if (running) "IN FOCUS SPRINT" else "READY", if (running) CareerTheme.colors.success else CareerTheme.colors.cyan)
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = CareerTheme.colors.cyan)
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = CareerTheme.colors.textPrimary,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = CareerTheme.colors.violet,
                                trackColor = CareerTheme.colors.cardBorder
                            )
                            Spacer(Modifier.height(12.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15, 25, 45, 60).forEach { m ->
                                    FilterChip(
                                        selected = presetMinutes == m,
                                        onClick = {
                                            running = false
                                            presetMinutes = m
                                            remainingSeconds = m * 60
                                        },
                                        label = { Text("${m}m") }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = studyTopic,
                                onValueChange = { studyTopic = it },
                                label = { Text("Focus Topic or Roadmap Task") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { running = !running },
                                    colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                                    modifier = Modifier.weight(1.3f).testTag("focus_timer_toggle")
                                ) {
                                    Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (running) "Pause" else "Start Sprint")
                                }
                                OutlinedButton(
                                    onClick = {
                                        running = false
                                        remainingSeconds = presetMinutes * 60
                                    },
                                    modifier = Modifier.weight(0.9f)
                                ) {
                                    Icon(Icons.Rounded.Refresh, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    onLogFocusSession(presetMinutes, studyTopic)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = CareerTheme.colors.success)
                                Spacer(Modifier.width(6.dp))
                                Text("Log ${presetMinutes}m Completed Now")
                            }
                        }
                    }
                }
            }

            ToolkitSubPage.OUTREACH -> {
                var outreachType by remember { mutableStateOf("LinkedIn Referral Request") }
                var recipientRole by remember { mutableStateOf("Senior Software Engineer / Recruiter") }
                var company by remember { mutableStateOf("Atlassian") }
                var tone by remember { mutableStateOf("Warm & Concise") }
                var notes by remember { mutableStateOf("") }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard {
                            Text("Outreach Format", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "LinkedIn Referral Request",
                                    "Cold Recruiter Email",
                                    "Alumni Coffee Chat",
                                    "Hackathon Teammate Pitch"
                                ).forEach { t ->
                                    FilterChip(selected = outreachType == t, onClick = { outreachType = t }, label = { Text(t) })
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(recipientRole, { recipientRole = it }, label = { Text("Recipient Role") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(company, { company = it }, label = { Text("Target Company / Team") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Text("Message Tone", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Warm & Concise", "Technical & Direct", "Follow-Up").forEach { tn ->
                                    FilterChip(selected = tone == tn, onClick = { tone = tn }, label = { Text(tn) })
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Specific Job ID, Mutual Interest, or Context (Optional)") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onGenerateOutreach(outreachType, recipientRole, company, tone, notes) },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Generate Tailored Message")
                            }
                        }
                    }

                    when (outreachAiState) {
                        is AiTaskState.Loading -> item { AiLoadingCard("Drafting high-signal outreach message...") }
                        is AiTaskState.Error -> item { AiErrorBanner(outreachAiState.message) }
                        is AiTaskState.Success -> item {
                            GlassCard(borderColor = CareerTheme.colors.cyan) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge("READY TO SEND", CareerTheme.colors.cyan)
                                    Row {
                                        IconButton(onClick = {
                                            clipboard.setText(AnnotatedString(outreachAiState.data))
                                            onNotify("Copied outreach draft!")
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy outreach")
                                        }
                                        IconButton(onClick = {
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, outreachAiState.data)
                                            }
                                            try {
                                                context.startActivity(Intent.createChooser(intent, "Share Outreach Message"))
                                            } catch (_: Exception) {
                                                onNotify("No share app available on this device")
                                            }
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = "Share outreach")
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(outreachAiState.data, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        else -> {}
                    }
                }
            }

            ToolkitSubPage.OFFERS -> {
                var optionA by remember { mutableStateOf("High-Growth AI Startup Intern") }
                var detailsA by remember { mutableStateOf("Stipend: ₹45k/mo, Remote, Full-stack + LLM ownership, PPO opportunity, small 12-person team.") }
                var optionB by remember { mutableStateOf("Enterprise Cloud Software Intern") }
                var detailsB by remember { mutableStateOf("Stipend: ₹65k/mo, Bengaluru Hybrid, Structured mentorship, strong brand name, backend Java/Go team.") }
                var priorities by remember { mutableStateOf("Long-term engineering growth, resume signal, and conversion to full-time") }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard {
                            OutlinedTextField(optionA, { optionA = it }, label = { Text("Option A Title") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(detailsA, { detailsA = it }, label = { Text("Option A Stipend, Role, Learning & Location") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(optionB, { optionB = it }, label = { Text("Option B Title") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(detailsB, { detailsB = it }, label = { Text("Option B Stipend, Role, Learning & Location") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(priorities, { priorities = it }, label = { Text("Your Top Priorities") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onAnalyzeOfferDecision(optionA, detailsA, optionB, detailsB, priorities) },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Compare & Get Negotiation Tips")
                            }
                        }
                    }

                    when (offerDecisionAiState) {
                        is AiTaskState.Loading -> item { AiLoadingCard("Weighing trade-offs & career ROI...") }
                        is AiTaskState.Error -> item { AiErrorBanner(offerDecisionAiState.message) }
                        is AiTaskState.Success -> item {
                            GlassCard(borderColor = CareerTheme.colors.success) {
                                StatusBadge("AI DECISION BRIEFING", CareerTheme.colors.success)
                                Spacer(Modifier.height(8.dp))
                                Text(offerDecisionAiState.data, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        else -> {}
                    }
                }
            }

            ToolkitSubPage.SIMULATOR -> {
                var simSkills by remember(readiness.skillsScore) { mutableFloatStateOf(readiness.skillsScore.toFloat()) }
                var simProjects by remember(readiness.projectsScore) { mutableFloatStateOf(readiness.projectsScore.toFloat()) }
                var simLearning by remember(readiness.learningScore) { mutableFloatStateOf(readiness.learningScore.toFloat()) }
                var simResume by remember(readiness.resumeScore) { mutableFloatStateOf(readiness.resumeScore.toFloat()) }
                var simInterview by remember(readiness.interviewScore) { mutableFloatStateOf(readiness.interviewScore.toFloat()) }

                val simulatedTotal = (
                    simSkills * 0.25 +
                        simProjects * 0.20 +
                        simLearning * 0.20 +
                        simResume * 0.15 +
                        simInterview * 0.20
                    ).toInt().coerceIn(0, 100)
                val delta = simulatedTotal - readiness.totalScore

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard(borderColor = CareerTheme.colors.violet.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusBadge(
                                        text = if (delta >= 0) "+$delta pts vs. Current (${readiness.totalScore})" else "$delta pts vs. Current",
                                        color = if (simulatedTotal >= readinessTarget) CareerTheme.colors.success else CareerTheme.colors.cyan
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (simulatedTotal >= readinessTarget) "Target Reached! (${readinessTarget}%)"
                                        else "${readinessTarget - simulatedTotal} pts away from ${readinessTarget}% goal",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                ReadinessCircularGauge(score = simulatedTotal, size = 112.dp)
                            }
                        }
                    }
                    item {
                        GlassCard {
                            SimulatorSlider("Skills Average (25% weight)", simSkills) { simSkills = it }
                            SimulatorSlider("Portfolio Projects (20% weight)", simProjects) { simProjects = it }
                            SimulatorSlider("Roadmap & Learning (20% weight)", simLearning) { simLearning = it }
                            SimulatorSlider("Resume Score (15% weight)", simResume) { simResume = it }
                            SimulatorSlider("Mock Interview Avg (20% weight)", simInterview) { simInterview = it }
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    simSkills = readiness.skillsScore.toFloat()
                                    simProjects = readiness.projectsScore.toFloat()
                                    simLearning = readiness.learningScore.toFloat()
                                    simResume = readiness.resumeScore.toFloat()
                                    simInterview = readiness.interviewScore.toFloat()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reset to Current Workspace Scores")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimulatorSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${value.toInt()}%", style = MaterialTheme.typography.labelMedium, color = CareerTheme.colors.cyan)
        }
        Slider(value = value, onValueChange = onChange, valueRange = 0f..100f)
    }
}
