package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.demo.CompetitionDemoData
import com.example.data.model.DemoViewRole
import com.example.data.model.ProjectStatus
import com.example.data.model.RoadmapStatus
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.GlassCard
import com.example.ui.components.ReadinessCircularGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.WeeklyLearningBarChart
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.CareerWorkspaceState

import android.content.Intent
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.platform.LocalContext

object AppRoute {
    const val DASHBOARD = "dashboard"
    const val DISCOVERY = "discovery"
    const val ROADMAP = "roadmap"
    const val LEARNING = "learning"
    const val SKILL_GAP = "skill_gap"
    const val PROJECTS = "projects"
    const val OPPORTUNITIES = "opportunities"
    const val RESUME = "resume"
    const val INTERVIEW = "interview"
    const val TOOLKIT = "toolkit"
    const val PROFILE = "profile"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: CareerWorkspaceState,
    readinessTarget: Int = 85,
    coachTone: String = "Encouraging Mentor",
    compactCards: Boolean = false,
    onNavigate: (String) -> Unit,
    onToggleDailyChallenge: () -> Unit,
    onSelectDemoRole: (DemoViewRole) -> Unit,
    onOpenAiAgent: () -> Unit
) {
    val context = LocalContext.current
    val profile = state.profile
    val totalTasks = state.roadmapStages.sumOf { it.tasks.size }.coerceAtLeast(1)
    val completedTasks = state.roadmapStages.sumOf { s -> s.tasks.count { it.completed } }
    val roadmapPct = ((completedTasks.toFloat() / totalTasks) * 100).toInt().coerceIn(0, 100)
    val completedSkills = state.skills.count { it.proficiency >= 70 }
    val builtProjects = state.projects.count { it.status == ProjectStatus.COMPLETED.name }
    val firstName = profile.fullName.substringBefore(" ").ifBlank { "Student" }
    val cardSpacing = if (compactCards) 10.dp else 14.dp

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(cardSpacing),
        modifier = Modifier.fillMaxSize()
    ) {
        // Role Switcher in Demo Mode (Student / Mentor / Admin Analytics)
        if (state.isDemoMode) {
            item {
                GlassCard(borderColor = CareerTheme.colors.cyan.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge("COMPETITION DEMO TOUR • SAMPLE DATA", CareerTheme.colors.cyan)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Switch Persona View or Jump Directly to Any Module",
                                style = MaterialTheme.typography.titleSmall,
                                color = CareerTheme.colors.textPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoViewRole.entries.forEach { role ->
                            FilterChip(
                                selected = state.demoViewRole == role,
                                onClick = { onSelectDemoRole(role) },
                                label = { Text(role.label) }
                            )
                        }
                    }
                }
            }
        }

        // Mentor or Admin Views in Demo Mode
        if (state.isDemoMode && state.demoViewRole == DemoViewRole.MENTOR) {
            item { MentorDemoDashboard(onNavigate = onNavigate) }
            return@LazyColumn
        }
        if (state.isDemoMode && state.demoViewRole == DemoViewRole.ADMIN) {
            item { AdminDemoDashboard() }
            return@LazyColumn
        }

        // Welcome Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                CareerTheme.colors.violet.copy(alpha = 0.28f),
                                CareerTheme.colors.cyan.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = profile.selectedCareer.ifBlank { "Career Path Pending" },
                            color = CareerTheme.colors.cyan
                        )
                        StatusBadge(
                            text = "${profile.streakDays}d Streak",
                            color = CareerTheme.colors.warning
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Welcome back, $firstName!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CareerTheme.colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your career journey is progressing. Let's build your future.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CareerTheme.colors.textSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenAiAgent,
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask CareerOS AI")
                        }
                        OutlinedButton(onClick = { onNavigate(AppRoute.ROADMAP) }) {
                            Text("View Roadmap")
                        }
                    }
                }
            }
        }

        // A. Explainable Career Readiness Card
        item {
            GlassCard(
                borderColor = CareerTheme.colors.violet.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                SectionHeader(
                    title = "Career Readiness Score",
                    subtitle = "Target Goal: $readinessTarget% • Coach Mode: $coachTone",
                    action = {
                        OutlinedButton(onClick = {
                            val summary = buildString {
                                appendLine("CareerOS Progress Snapshot — ${profile.fullName}")
                                appendLine("Target Career: ${profile.selectedCareer.ifBlank { profile.desiredRole }}")
                                appendLine("Readiness Score: ${state.readiness.totalScore}/100 (Goal: $readinessTarget%)")
                                appendLine("Skills Mastered: $completedSkills/${state.skills.size} • Projects Built: $builtProjects/${state.projects.size}")
                                appendLine("Roadmap: $roadmapPct% • Streak: ${profile.streakDays} days • Study Hours: ${profile.learningHours}h")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Progress Snapshot"))
                        }) {
                            Icon(Icons.Rounded.Share, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share")
                        }
                    }
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReadinessCircularGauge(score = state.readiness.totalScore, size = 122.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReadinessFactorRow("Skills (25%)", state.readiness.skillsScore, CareerTheme.colors.cyan)
                        ReadinessFactorRow("Projects (20%)", state.readiness.projectsScore, CareerTheme.colors.violet)
                        ReadinessFactorRow("Learning (20%)", state.readiness.learningScore, CareerTheme.colors.success)
                        ReadinessFactorRow("Resume (15%)", state.readiness.resumeScore, CareerTheme.colors.warning)
                        ReadinessFactorRow("Interview (20%)", state.readiness.interviewScore, Color(0xFFEC4899))
                    }
                }
            }
        }

        // Quick Toolkit Shortcuts
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { onNavigate(AppRoute.TOOLKIT) }) {
                    Icon(Icons.Rounded.Timer, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Focus Timer & Simulator")
                }
                OutlinedButton(onClick = { onNavigate(AppRoute.DISCOVERY) }) {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Discover Careers")
                }
                OutlinedButton(onClick = { onNavigate(AppRoute.INTERVIEW) }) {
                    Icon(Icons.Rounded.Psychology, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mock Interview")
                }
                OutlinedButton(onClick = { onNavigate(AppRoute.RESUME) }) {
                    Icon(Icons.Rounded.Description, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Resume & PDF")
                }
            }
        }

        // 8 KPI Cards (2-column adaptive FlowRow)
        item {
            val kpis = listOf(
                Triple("Skills Mastered", "$completedSkills / ${state.skills.size}", Icons.Rounded.Bolt),
                Triple("Projects Built", "$builtProjects / ${state.projects.size}", Icons.Rounded.Code),
                Triple("Learning Hours", "${profile.learningHours}h", Icons.Rounded.Schedule),
                Triple("Applications", "${state.applications.size}", Icons.Rounded.WorkOutline),
                Triple("Roadmap Done", "$roadmapPct%", Icons.Rounded.Timeline),
                Triple("Deadlines", "${state.applications.count { it.deadline.isNotBlank() }}", Icons.Rounded.Event),
                Triple("Weekly Streak", "${profile.streakDays} Days", Icons.Rounded.LocalFireDepartment),
                Triple("Interviews", "${state.interviews.size}", Icons.Rounded.Psychology)
            )
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                kpis.forEach { (label, value, icon) ->
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null, tint = CareerTheme.colors.cyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(label, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        }
                        Spacer(Modifier.height(6.dp))
                        val numeric = value.takeWhile { it.isDigit() }.toIntOrNull()
                        if (numeric != null && value.all { it.isDigit() || it == '%' || it == 'h' }) {
                            AnimatedCounterText(
                                targetValue = numeric,
                                suffix = value.dropWhile { it.isDigit() },
                                style = MaterialTheme.typography.headlineMedium
                            )
                        } else {
                            Text(
                                value,
                                style = MaterialTheme.typography.headlineMedium,
                                color = CareerTheme.colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // I. Personalized Daily Challenge
        item {
            GlassCard(
                borderColor = if (profile.dailyChallengeCompleted) CareerTheme.colors.success else CareerTheme.colors.warning.copy(alpha = 0.6f),
                onClick = onToggleDailyChallenge
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (profile.dailyChallengeCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Toggle Daily Challenge",
                        tint = if (profile.dailyChallengeCompleted) CareerTheme.colors.success else CareerTheme.colors.warning,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (profile.dailyChallengeCompleted) "Daily Challenge Completed (+1h logged!)" else "Today's Personalized Challenge",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (profile.dailyChallengeCompleted) CareerTheme.colors.success else CareerTheme.colors.warning
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            profile.dailyChallengeTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CareerTheme.colors.textPrimary
                        )
                    }
                }
            }
        }

        // B. Weekly Progress Chart
        item {
            GlassCard {
                SectionHeader(
                    title = "Weekly Learning Activity",
                    subtitle = if (state.isDemoMode) "Sample daily study hours (Demo Data)" else "Daily tracked learning cadence"
                )
                Spacer(Modifier.height(14.dp))
                WeeklyLearningBarChart(
                    hours = CompetitionDemoData.demoWeeklyHours,
                    labels = CompetitionDemoData.demoWeekLabels
                )
            }
        }

        // C. Skill Growth Chart
        item {
            GlassCard {
                SectionHeader(
                    title = "Skill Growth & Targets",
                    subtitle = "Self-reported proficiency vs. role benchmarks",
                    action = {
                        OutlinedButton(onClick = { onNavigate(AppRoute.SKILL_GAP) }) {
                            Text("Analyze Gaps")
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                if (state.skills.isEmpty()) {
                    Text(
                        "Add skills in the Skill Gap Analyzer to track progress.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CareerTheme.colors.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.skills.take(5).forEach { sk ->
                            SkillProgressBar(sk.name, sk.proficiency, sk.targetLevel)
                        }
                    }
                }
            }
        }

        // D. Career Roadmap Timeline Snapshot
        item {
            GlassCard {
                SectionHeader(
                    title = "Roadmap Timeline",
                    subtitle = "${state.roadmapStages.count { it.status == RoadmapStatus.COMPLETED.name }} of ${state.roadmapStages.size} stages completed",
                    action = {
                        OutlinedButton(onClick = { onNavigate(AppRoute.ROADMAP) }) {
                            Text("Open")
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                state.roadmapStages.take(4).forEach { st ->
                    val statusColor = when (RoadmapStatus.fromRaw(st.status)) {
                        RoadmapStatus.COMPLETED -> CareerTheme.colors.success
                        RoadmapStatus.IN_PROGRESS -> CareerTheme.colors.cyan
                        RoadmapStatus.PAUSED -> CareerTheme.colors.warning
                        RoadmapStatus.NOT_STARTED -> CareerTheme.colors.textSecondary
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (st.status == RoadmapStatus.COMPLETED.name) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            st.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CareerTheme.colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(RoadmapStatus.fromRaw(st.status).label, statusColor)
                    }
                }
            }
        }

        // E. Recommended Actions
        item {
            GlassCard {
                SectionHeader("Recommended Next Actions", "Jump directly into high-impact tasks")
                Spacer(Modifier.height(10.dp))
                val actions = listOf(
                    Triple("Run AI Skill Gap Analysis", "Identify missing skills for ${profile.selectedCareer.ifBlank { "your target role" }}", AppRoute.SKILL_GAP),
                    Triple("Optimize Resume & Export PDF", "Check keyword alignment against target JDs", AppRoute.RESUME),
                    Triple("Take a 4-Question Mock Interview", "Practice voice or text Q&A with instant feedback", AppRoute.INTERVIEW),
                    Triple("Explore Matching Opportunities", "Track internships & hackathons (Demo Catalog)", AppRoute.OPPORTUNITIES)
                )
                actions.forEach { (title, sub, route) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CareerTheme.colors.cardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onNavigate(route) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = CareerTheme.colors.cyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, color = CareerTheme.colors.textPrimary)
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // F & H. Recommended Opportunities & Recent Activity
        item {
            GlassCard {
                SectionHeader(
                    title = "Recommended Opportunities",
                    subtitle = "Sample Demo Catalog • Match scored by your skills",
                    action = {
                        OutlinedButton(onClick = { onNavigate(AppRoute.OPPORTUNITIES) }) {
                            Text("Explore All")
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                CompetitionDemoData.demoCatalogOpportunities.take(3).forEach { opp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(opp.title, style = MaterialTheme.typography.titleSmall, color = CareerTheme.colors.textPrimary)
                            Text("${opp.organization} • ${opp.deadline}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        }
                        StatusBadge(opp.category, CareerTheme.colors.violet)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadinessFactorRow(label: String, score: Int, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
            Text("$score%", style = MaterialTheme.typography.labelSmall, color = color)
        }
        Spacer(Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = CareerTheme.colors.cardBorder
        )
    }
}

@Composable
private fun MentorDemoDashboard(onNavigate: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = CareerTheme.colors.violet) {
            StatusBadge("MENTOR WORKSPACE (DEMO PREVIEW)", CareerTheme.colors.violet)
            Spacer(Modifier.height(8.dp))
            Text("Dr. Meera Nair — Mentee Cohort Overview", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text("Monitor student readiness, review project portfolios, and flag mock interview gaps.", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
        }
        listOf(
            Triple("Aarav Sharma (B.Tech CSE)", "Readiness: 78/100 • Target: AI Engineer • Gap: PyTorch, System Design", AppRoute.SKILL_GAP),
            Triple("Diya Kulkarni (B.Tech IT)", "Readiness: 84/100 • Target: Full Stack • 4 Projects Verified", AppRoute.PROJECTS),
            Triple("Rohan Verma (MCA)", "Readiness: 63/100 • Needs Mock Interview & Resume Review", AppRoute.INTERVIEW)
        ).forEach { (student, summary, route) ->
            GlassCard(onClick = { onNavigate(route) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.School, null, tint = CareerTheme.colors.cyan)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(student, style = MaterialTheme.typography.titleMedium)
                        Text(summary, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                    }
                    StatusBadge("Review", CareerTheme.colors.cyan)
                }
            }
        }
    }
}

@Composable
private fun AdminDemoDashboard() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = CareerTheme.colors.warning) {
            StatusBadge("PLACEMENT ADMIN ANALYTICS (DEMO PREVIEW)", CareerTheme.colors.warning)
            Spacer(Modifier.height(8.dp))
            Text("Campus Career Readiness & Placement Pipeline", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            SkillProgressBar("2027 Batch Average Readiness", 72, 85)
            Spacer(Modifier.height(8.dp))
            SkillProgressBar("Resume ATS Review Completion", 81, 100)
            Spacer(Modifier.height(8.dp))
            SkillProgressBar("Mock Interview Participation", 64, 90)
            Spacer(Modifier.height(12.dp))
            Text(
                "Top Cohort Skill Gaps (Sample Data): ML System Design (48%), Cloud/Docker CI (52%), Behavioral STAR Quantification (59%).",
                style = MaterialTheme.typography.bodySmall,
                color = CareerTheme.colors.textSecondary
            )
        }
    }
}
