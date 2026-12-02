package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.demo.CompetitionDemoData
import com.example.data.model.DemoViewRole
import com.example.data.model.ProjectStatus
import com.example.data.model.RoadmapStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.ReadinessCircularGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.WeeklyLearningBarChart
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.CareerWorkspaceState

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

private data class HomeModuleTile(
    val route: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color
)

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
    var showAnalyticsPage by remember { mutableStateOf(false) }

    BackHandler(enabled = showAnalyticsPage) {
        showAnalyticsPage = false
    }

    val profile = state.profile
    val totalTasks = state.roadmapStages.sumOf { it.tasks.size }.coerceAtLeast(1)
    val completedTasks = state.roadmapStages.sumOf { s -> s.tasks.count { it.completed } }
    val roadmapPct = ((completedTasks.toFloat() / totalTasks) * 100).toInt().coerceIn(0, 100)
    val completedSkills = state.skills.count { it.proficiency >= 70 }
    val builtProjects = state.projects.count { it.status == ProjectStatus.COMPLETED.name }
    val firstName = profile.fullName.substringBefore(" ").ifBlank { "Student" }
    val cardSpacing = if (compactCards) 10.dp else 14.dp

    if (showAnalyticsPage) {
        DashboardAnalyticsSubPage(
            state = state,
            readinessTarget = readinessTarget,
            coachTone = coachTone,
            completedSkills = completedSkills,
            builtProjects = builtProjects,
            roadmapPct = roadmapPct,
            onBack = { showAnalyticsPage = false },
            onNavigate = onNavigate
        )
        return
    }

    val moduleTiles = listOf(
        HomeModuleTile(
            route = AppRoute.DISCOVERY,
            title = "Career Discovery",
            subtitle = "Assessments & 3-way compare",
            badge = "AI Match",
            icon = Icons.Rounded.Explore,
            accent = CareerTheme.colors.cyan
        ),
        HomeModuleTile(
            route = AppRoute.ROADMAP,
            title = "Career Roadmap",
            subtitle = "Milestones, tasks & deadlines",
            badge = "$roadmapPct% Done",
            icon = Icons.Rounded.Timeline,
            accent = CareerTheme.colors.violet
        ),
        HomeModuleTile(
            route = AppRoute.LEARNING,
            title = "Learning Hub",
            subtitle = "Tutor, quizzes & flashcards",
            badge = "${state.learningItems.size} Saved",
            icon = Icons.Rounded.Psychology,
            accent = CareerTheme.colors.success
        ),
        HomeModuleTile(
            route = AppRoute.SKILL_GAP,
            title = "Skill Gap Analyzer",
            subtitle = "Self-reported vs. role targets",
            badge = "${state.skills.size} Skills",
            icon = Icons.Rounded.Bolt,
            accent = CareerTheme.colors.warning
        ),
        HomeModuleTile(
            route = AppRoute.PROJECTS,
            title = "Projects & Portfolio",
            subtitle = "Idea lab, README & showcase",
            badge = "${state.projects.size} Built",
            icon = Icons.Rounded.Code,
            accent = CareerTheme.colors.cyan
        ),
        HomeModuleTile(
            route = AppRoute.OPPORTUNITIES,
            title = "Opportunities",
            subtitle = "Catalog & application tracker",
            badge = "${state.applications.size} Tracked",
            icon = Icons.Rounded.WorkOutline,
            accent = CareerTheme.colors.violet
        ),
        HomeModuleTile(
            route = AppRoute.RESUME,
            title = "Resume & PDF",
            subtitle = "Builder, export & ATS check",
            badge = "${state.resumes.size} Drafts",
            icon = Icons.Rounded.Description,
            accent = CareerTheme.colors.success
        ),
        HomeModuleTile(
            route = AppRoute.INTERVIEW,
            title = "Mock Interview",
            subtitle = "Voice/text Q&A & rubrics",
            badge = "${state.interviews.size} Reports",
            icon = Icons.Rounded.Mic,
            accent = Color(0xFFEC4899)
        ),
        HomeModuleTile(
            route = AppRoute.TOOLKIT,
            title = "Career Toolkit",
            subtitle = "Focus timer, outreach & offers",
            badge = "4 Tools",
            icon = Icons.Rounded.Timer,
            accent = CareerTheme.colors.cyan
        ),
        HomeModuleTile(
            route = AppRoute.PROFILE,
            title = "Options & Settings",
            subtitle = "Coach tone, goals & theme",
            badge = "Customize",
            icon = Icons.Rounded.Settings,
            accent = CareerTheme.colors.warning
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(cardSpacing),
        modifier = Modifier.fillMaxSize()
    ) {
        if (state.isDemoMode) {
            item {
                GlassCard(borderColor = CareerTheme.colors.cyan.copy(alpha = 0.45f)) {
                    StatusBadge("COMPETITION DEMO TOUR • SAMPLE DATA", CareerTheme.colors.cyan)
                    Spacer(Modifier.height(6.dp))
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

        if (state.isDemoMode && state.demoViewRole == DemoViewRole.MENTOR) {
            item { MentorDemoDashboard(onNavigate = onNavigate) }
            return@LazyColumn
        }
        if (state.isDemoMode && state.demoViewRole == DemoViewRole.ADMIN) {
            item { AdminDemoDashboard() }
            return@LazyColumn
        }

        // Compact Welcome + Readiness Summary Card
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
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(
                                    text = profile.selectedCareer.ifBlank { "Career Path" },
                                    color = CareerTheme.colors.cyan
                                )
                                StatusBadge(
                                    text = "${profile.streakDays}d Streak",
                                    color = CareerTheme.colors.warning
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Hi, $firstName!",
                                style = MaterialTheme.typography.headlineLarge,
                                color = CareerTheme.colors.textPrimary
                            )
                            Text(
                                text = "Goal: $readinessTarget% • ${profile.learningHours}h logged",
                                style = MaterialTheme.typography.bodySmall,
                                color = CareerTheme.colors.textSecondary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        ReadinessCircularGauge(score = state.readiness.totalScore, size = 94.dp)
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenAiAgent,
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask AI", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAnalyticsPage = true },
                            modifier = Modifier.weight(1f).testTag("open_analytics_page_button")
                        ) {
                            Icon(Icons.Rounded.BarChart, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Analytics", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Daily Challenge Pill
        item {
            GlassCard(
                borderColor = if (profile.dailyChallengeCompleted) CareerTheme.colors.success else CareerTheme.colors.warning.copy(alpha = 0.6f),
                onClick = onToggleDailyChallenge,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (profile.dailyChallengeCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Toggle Daily Challenge",
                        tint = if (profile.dailyChallengeCompleted) CareerTheme.colors.success else CareerTheme.colors.warning,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (profile.dailyChallengeCompleted) "Daily Challenge Done (+1h)" else "Today's Challenge",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (profile.dailyChallengeCompleted) CareerTheme.colors.success else CareerTheme.colors.warning
                        )
                        Text(
                            profile.dailyChallengeTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CareerTheme.colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Clean Home Directory Grid -> Tap any option name to go directly to that dedicated page
        item {
            SectionHeader(
                title = "CareerOS Workspace",
                subtitle = "Tap any option below to open its dedicated page"
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                moduleTiles.chunked(2).forEach { rowTiles ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            GlassCard(
                                onClick = { onNavigate(tile.route) },
                                borderColor = tile.accent.copy(alpha = 0.35f),
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("home_tile_${tile.route}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(tile.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.title,
                                            tint = tile.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    StatusBadge(tile.badge, tile.accent)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CareerTheme.colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tile.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CareerTheme.colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "Open",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tile.accent
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = tile.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        if (rowTiles.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardAnalyticsSubPage(
    state: CareerWorkspaceState,
    readinessTarget: Int,
    coachTone: String,
    completedSkills: Int,
    builtProjects: Int,
    roadmapPct: Int,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val profile = state.profile

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Home")
                    }
                    Column {
                        Text("Readiness & Progress Analytics", style = MaterialTheme.typography.titleLarge)
                        Text("Target: $readinessTarget% • Coach: $coachTone", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.cyan)
                    }
                }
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
                    try {
                        context.startActivity(Intent.createChooser(intent, "Share Progress Snapshot"))
                    } catch (_: Exception) {}
                }) {
                    Icon(Icons.Rounded.Share, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share")
                }
            }
        }

        item {
            GlassCard(borderColor = CareerTheme.colors.violet.copy(alpha = 0.4f)) {
                Text("Weighted Readiness Breakdown", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadinessFactorRow("Skills (25%)", state.readiness.skillsScore, CareerTheme.colors.cyan)
                    ReadinessFactorRow("Projects (20%)", state.readiness.projectsScore, CareerTheme.colors.violet)
                    ReadinessFactorRow("Learning (20%)", state.readiness.learningScore, CareerTheme.colors.success)
                    ReadinessFactorRow("Resume (15%)", state.readiness.resumeScore, CareerTheme.colors.warning)
                    ReadinessFactorRow("Interview (20%)", state.readiness.interviewScore, Color(0xFFEC4899))
                }
            }
        }

        item {
            GlassCard {
                SectionHeader(
                    title = "Weekly Learning Activity",
                    subtitle = if (state.isDemoMode) "Sample daily study hours (Demo Data)" else "Daily tracked learning cadence"
                )
                Spacer(Modifier.height(12.dp))
                WeeklyLearningBarChart(
                    hours = CompetitionDemoData.demoWeeklyHours,
                    labels = CompetitionDemoData.demoWeekLabels
                )
            }
        }

        item {
            GlassCard {
                SectionHeader(
                    title = "Top Tracked Skills",
                    subtitle = "$completedSkills mastered out of ${state.skills.size}",
                    action = {
                        OutlinedButton(onClick = { onNavigate(AppRoute.SKILL_GAP) }) {
                            Text("Open Skills")
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                state.skills.take(5).forEach { sk ->
                    SkillProgressBar(sk.name, sk.proficiency, sk.targetLevel)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        item {
            GlassCard {
                SectionHeader(
                    title = "Roadmap Snapshot",
                    subtitle = "${state.roadmapStages.count { it.status == RoadmapStatus.COMPLETED.name }} of ${state.roadmapStages.size} stages completed",
                    action = {
                        OutlinedButton(onClick = { onNavigate(AppRoute.ROADMAP) }) {
                            Text("Open Roadmap")
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                state.roadmapStages.take(4).forEach { st ->
                    val statusColor = when (RoadmapStatus.fromRaw(st.status)) {
                        RoadmapStatus.COMPLETED -> CareerTheme.colors.success
                        RoadmapStatus.IN_PROGRESS -> CareerTheme.colors.cyan
                        RoadmapStatus.PAUSED -> CareerTheme.colors.warning
                        RoadmapStatus.NOT_STARTED -> CareerTheme.colors.textSecondary
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(st.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        StatusBadge(RoadmapStatus.fromRaw(st.status).label, statusColor)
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
