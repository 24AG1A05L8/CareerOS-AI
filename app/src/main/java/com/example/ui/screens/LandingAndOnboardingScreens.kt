package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.GoogleSignInButton
import com.example.data.model.ProfileRole
import com.example.data.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.ReadinessCircularGauge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingAndAuthScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAuthSuccess: () -> Unit,
    onEnterDemoMode: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val features = remember {
        listOf(
            Triple("AI Career Discovery", "Assessments, compatibility scoring & 3-way career comparison.", Icons.Rounded.Explore),
            Triple("Adaptive Roadmaps", "8–10 milestone stages with tasks, deadlines & AI regeneration.", Icons.Rounded.Timeline),
            Triple("AI Learning Hub", "Tutor, ELI5, Code Explainer, MCQ Quizzes, Flashcards & Summarizer.", Icons.Rounded.Psychology),
            Triple("Skill Gap Analyzer", "Transparent proficiency breakdown vs. industry & target job descriptions.", Icons.Rounded.Bolt),
            Triple("Project & Portfolio", "Idea generator, AI README docs, project reviews & shareable portfolio.", Icons.Rounded.Code),
            Triple("Opportunities & Resume", "Smart matching, application tracker, PDF resume analyzer & mock interviews.", Icons.Rounded.WorkOutline)
        )
    }

    val faqs = remember {
        listOf(
            "How does CareerOS calculate my Career Readiness Score?" to
                "It uses a transparent weighted formula across your tracked skills (25%), built projects (20%), roadmap & learning completion (20%), resume completeness/AI review (15%), and mock interview scores (20%).",
            "Is my career data private and persisted?" to
                "Yes. When signed in with Google, your profile, roadmap, skills, projects, resumes, and interview reports are stored strictly under your private Cloud Firestore user space.",
            "Can judges test every feature immediately?" to
                "Yes! Tap 'Launch Competition Demo Mode' below to explore a fully populated student profile, Mentor & Admin views, interactive charts, and live Gemini AI tools in under five minutes."
        )
    }

    Scaffold(
        containerColor = CareerTheme.colors.bgPrimary,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 36.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(CareerTheme.colors.violet, CareerTheme.colors.cyan)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.RocketLaunch,
                                contentDescription = "CareerOS Logo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "CareerOS",
                                style = MaterialTheme.typography.titleLarge,
                                color = CareerTheme.colors.textPrimary
                            )
                            Text(
                                "From Confusion to Clarity",
                                style = MaterialTheme.typography.labelSmall,
                                color = CareerTheme.colors.cyan
                            )
                        }
                    }

                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = CareerTheme.colors.textPrimary
                        )
                    }
                }
            }

            // 1. Hero Section
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, CareerTheme.colors.cardBorder, RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_hero_cosmos),
                        contentDescription = "CareerOS Hero Cosmos",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        CareerTheme.colors.bgPrimary.copy(alpha = 0.72f),
                                        CareerTheme.colors.bgPrimary.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        StatusBadge(
                            text = "AI-POWERED STUDENT CAREER ECOSYSTEM",
                            color = CareerTheme.colors.cyan
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Your Future Doesn't Have to Be Uncertain.",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Meet CareerOS — Your AI-powered career companion that transforms confusion into clarity, skills into opportunities, and ambition into achievement.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(Modifier.height(20.dp))

                        GoogleSignInButton(
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            label = "Start Your Career Journey (Google)",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))

                        Button(
                            onClick = onEnterDemoMode,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CareerTheme.colors.cyan,
                                contentColor = Color(0xFF042630)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("launch_demo_mode_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Launch Competition Demo Mode (5-Min Tour)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { scope.launch { listState.animateScrollToItem(3) } },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("Explore Features", color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            // 2. Dashboard Preview & Ecosystem Strip
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    GlassCard(
                        borderColor = CareerTheme.colors.violet.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusBadge("LIVE PREVIEW • SAMPLE DATA", CareerTheme.colors.warning)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Explainable Career Readiness",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CareerTheme.colors.textPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Tracks Skills, Projects, Learning Hours, Resume Quality & Mock Interviews in one unified OS.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CareerTheme.colors.textSecondary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            ReadinessCircularGauge(score = 78, size = 104.dp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Students", "Fresh Graduates", "Mentors", "Placement Cells", "Administrators").forEach { tag ->
                            StatusBadge(tag, CareerTheme.colors.violet)
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                }
            }

            // 3. Features Grid
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        "One Connected Platform. Eight AI Modules.",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CareerTheme.colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Every tool shares your profile, roadmap, and skill progress.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CareerTheme.colors.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    features.forEach { (title, desc, icon) ->
                        FeatureRowCard(title = title, description = desc, icon = icon)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            // 4. How CareerOS Works & Journey
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "How CareerOS Works",
                            style = MaterialTheme.typography.titleLarge,
                            color = CareerTheme.colors.textPrimary
                        )
                        Spacer(Modifier.height(12.dp))
                        listOf(
                            "1. Discover" to "Take the interactive assessment to match your interests & strengths with top tech roles.",
                            "2. Plan & Upskill" to "Generate an 8–10 stage AI roadmap, analyze skill gaps, and practice with AI quizzes & flashcards.",
                            "3. Build & Prove" to "Turn AI project ideas into documented portfolio case studies and ATS-checked resumes.",
                            "4. Interview & Land" to "Practice voice/text mock interviews and track internship applications in one place."
                        ).forEach { (step, detail) ->
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = CareerTheme.colors.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(step, style = MaterialTheme.typography.titleSmall, color = CareerTheme.colors.textPrimary)
                                    Text(detail, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            // 5. Demo Testimonials (Explicitly labeled Sample/Demo)
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Student & Mentor Stories",
                            style = MaterialTheme.typography.titleLarge,
                            color = CareerTheme.colors.textPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusBadge("DEMO SAMPLE", CareerTheme.colors.warning)
                    }
                    Spacer(Modifier.height(10.dp))
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "\"CareerOS helped me see exact gaps between my coursework and ML intern roles—and turned my class project into a documented portfolio.\" — Aarav S., 3rd Year CSE (Sample Demo Persona)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CareerTheme.colors.textPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "\"Having transparent skill-gap breakdowns and mock interview reports lets placement mentors coach 3x faster.\" — Dr. Meera N., Faculty Mentor (Sample Demo Persona)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CareerTheme.colors.textSecondary
                        )
                    }
                }
            }

            // 6. FAQ Accordion
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text(
                        "Frequently Asked Questions",
                        style = MaterialTheme.typography.titleLarge,
                        color = CareerTheme.colors.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    faqs.forEach { (q, a) ->
                        var expanded by remember { mutableStateOf(false) }
                        GlassCard(
                            onClick = { expanded = !expanded },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    q,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CareerTheme.colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Toggle answer",
                                    tint = CareerTheme.colors.cyan
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = a,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CareerTheme.colors.textSecondary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 7. Final CTA & Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlassCard(
                        borderColor = CareerTheme.colors.cyan.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Ready to build with clarity?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CareerTheme.colors.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Sign in with Google for cloud persistence or launch the 5-minute interactive Competition Demo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CareerTheme.colors.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onEnterDemoMode,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Try Interactive Demo Workspace")
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "CareerOS • AI-Powered Student Career Operating System",
                        style = MaterialTheme.typography.labelSmall,
                        color = CareerTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureRowCard(title: String, description: String, icon: ImageVector) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CareerTheme.colors.violet.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = CareerTheme.colors.cyan)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = CareerTheme.colors.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: UserProfile,
    onCompleteOnboarding: (UserProfile, Boolean) -> Unit,
    onLoadDemoData: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var fullName by remember { mutableStateOf(initialProfile.fullName) }
    var email by remember { mutableStateOf(initialProfile.email) }
    var collegeName by remember { mutableStateOf(initialProfile.collegeName) }
    var degree by remember { mutableStateOf(initialProfile.degree.ifBlank { "B.Tech" }) }
    var branch by remember { mutableStateOf(initialProfile.branch.ifBlank { "Computer Science" }) }
    var academicYear by remember { mutableStateOf(initialProfile.academicYear.ifBlank { "3rd Year" }) }
    var gradYear by remember { mutableStateOf(initialProfile.graduationYear.ifBlank { "2027" }) }
    var location by remember { mutableStateOf(initialProfile.location) }
    var role by remember { mutableStateOf(initialProfile.profileRole) }

    val selectedInterests = remember { mutableStateListOf<String>().apply { addAll(initialProfile.interests) } }
    var customSkillInput by remember { mutableStateOf("Python, Git, SQL") }
    var desiredRole by remember { mutableStateOf(initialProfile.desiredRole.ifBlank { "AI Engineer" }) }
    var dreamCompanies by remember { mutableStateOf(initialProfile.dreamCompanies) }
    var preferredIndustries by remember { mutableStateOf(initialProfile.preferredIndustries.ifBlank { "Software & AI" }) }
    var postGradGoal by remember { mutableStateOf(initialProfile.postGradGoal.ifBlank { "Employment" }) }
    var targetSalary by remember { mutableStateOf(initialProfile.targetSalary) }

    var dailyMinutes by remember { mutableIntStateOf(initialProfile.dailyLearningMinutes) }
    var learningStyle by remember { mutableStateOf(initialProfile.learningStyle.ifBlank { "Hands-on Projects" }) }
    var experienceLevel by remember { mutableStateOf(initialProfile.experienceLevel.ifBlank { "Intermediate" }) }
    var learningGoals by remember { mutableStateOf(initialProfile.learningGoals) }

    val allInterests = listOf(
        "Software Development", "Artificial Intelligence", "Data Science",
        "Cybersecurity", "Web Development", "Cloud Computing",
        "UI/UX Design", "Business & Management", "Core Engineering", "Mobile Apps"
    )

    Scaffold(containerColor = CareerTheme.colors.bgPrimary) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "CareerOS Setup • Step $step of 5",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CareerTheme.colors.textPrimary
                        )
                        Text(
                            "Personalize your AI career agent & roadmap",
                            style = MaterialTheme.typography.bodySmall,
                            color = CareerTheme.colors.textSecondary
                        )
                    }
                    OutlinedButton(onClick = onLoadDemoData) {
                        Text("Load Demo")
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { step / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = CareerTheme.colors.cyan,
                    trackColor = CareerTheme.colors.cardBorder
                )
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (step) {
                        1 -> {
                            Text("Personal & Academic Info", style = MaterialTheme.typography.titleLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ProfileRole.entries.forEach { r ->
                                    FilterChip(
                                        selected = role == r.name,
                                        onClick = { role = r.name },
                                        label = { Text(r.label) },
                                        leadingIcon = { Icon(Icons.Rounded.Badge, null, Modifier.size(16.dp)) }
                                    )
                                }
                            }
                            OutlinedTextField(fullName, { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(collegeName, { collegeName = it }, label = { Text("College / University") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(degree, { degree = it }, label = { Text("Degree") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(branch, { branch = it }, label = { Text("Branch / Major") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(academicYear, { academicYear = it }, label = { Text("Academic Year") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(gradYear, { gradYear = it }, label = { Text("Grad Year") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(location, { location = it }, label = { Text("City / Location") }, modifier = Modifier.fillMaxWidth())
                        }
                        2 -> {
                            Text("Career Interests", style = MaterialTheme.typography.titleLarge)
                            Text("Select areas that excite you most.", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                allInterests.forEach { item ->
                                    val chosen = item in selectedInterests
                                    FilterChip(
                                        selected = chosen,
                                        onClick = {
                                            if (chosen) selectedInterests.remove(item) else selectedInterests.add(item)
                                        },
                                        label = { Text(item) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CareerTheme.colors.violet,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                        3 -> {
                            Text("Current Skills & Experience", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(
                                value = customSkillInput,
                                onValueChange = { customSkillInput = it },
                                label = { Text("Languages, Tools & Technologies (comma-separated)") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Experience Level", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Beginner", "Intermediate", "Advanced").forEach { lvl ->
                                    FilterChip(
                                        selected = experienceLevel == lvl,
                                        onClick = { experienceLevel = lvl },
                                        label = { Text(lvl) }
                                    )
                                }
                            }
                        }
                        4 -> {
                            Text("Career Goals", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(desiredRole, { desiredRole = it }, label = { Text("Desired Job Role") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(dreamCompanies, { dreamCompanies = it }, label = { Text("Dream Companies (Optional)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(preferredIndustries, { preferredIndustries = it }, label = { Text("Preferred Industries") }, modifier = Modifier.fillMaxWidth())
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Employment", "Higher Studies", "Startup / Research").forEach { g ->
                                    FilterChip(
                                        selected = postGradGoal == g,
                                        onClick = { postGradGoal = g },
                                        label = { Text(g) }
                                    )
                                }
                            }
                            OutlinedTextField(targetSalary, { targetSalary = it }, label = { Text("Target Compensation (Optional)") }, modifier = Modifier.fillMaxWidth())
                        }
                        5 -> {
                            Text("Learning Preferences", style = MaterialTheme.typography.titleLarge)
                            Text("Daily Available Study Time", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(30, 60, 90, 120, 180).forEach { mins ->
                                    FilterChip(
                                        selected = dailyMinutes == mins,
                                        onClick = { dailyMinutes = mins },
                                        label = { Text("${mins}m / day") }
                                    )
                                }
                            }
                            Text("Preferred Learning Style", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Hands-on Projects", "Video + Quizzes", "Reading Docs", "Mentor-Guided").forEach { st ->
                                    FilterChip(
                                        selected = learningStyle == st,
                                        onClick = { learningStyle = st },
                                        label = { Text(st) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = learningGoals,
                                onValueChange = { learningGoals = it },
                                label = { Text("90-Day Learning Goal") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (step > 1) {
                        OutlinedButton(onClick = { step-- }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Back")
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    if (step < 5) {
                        Button(
                            onClick = { step++ },
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet)
                        ) {
                            Text("Next Step")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    } else {
                        Button(
                            onClick = {
                                val updated = initialProfile.copy(
                                    fullName = fullName.ifBlank { "CareerOS Student" },
                                    email = email,
                                    profileRole = role,
                                    collegeName = collegeName,
                                    degree = degree,
                                    branch = branch,
                                    academicYear = academicYear,
                                    graduationYear = gradYear,
                                    location = location,
                                    interests = selectedInterests.toList(),
                                    desiredRole = desiredRole,
                                    dreamCompanies = dreamCompanies,
                                    preferredIndustries = preferredIndustries,
                                    postGradGoal = postGradGoal,
                                    targetSalary = targetSalary,
                                    dailyLearningMinutes = dailyMinutes,
                                    learningStyle = learningStyle,
                                    experienceLevel = experienceLevel,
                                    learningGoals = learningGoals.ifBlank { "Skills: $customSkillInput" },
                                    selectedCareer = desiredRole.ifBlank { "AI Engineer" },
                                    onboardingDone = true
                                )
                                onCompleteOnboarding(updated, true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.cyan),
                            modifier = Modifier.testTag("finish_onboarding_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF042630))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate AI Roadmap & Launch", color = Color(0xFF042630))
                        }
                    }
                }
            }
        }
    }
}
