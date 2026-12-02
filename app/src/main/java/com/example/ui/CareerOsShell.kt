package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.preferences.WorkspacePreferences
import com.example.ui.components.CareerOsAiAgentSheet
import com.example.ui.components.StatusBadge
import com.example.ui.screens.AppRoute
import com.example.ui.screens.CareerDiscoveryScreen
import com.example.ui.screens.CareerToolkitScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InterviewScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.OpportunitiesScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProjectsPortfolioScreen
import com.example.ui.screens.ResumeScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.SkillGapScreen
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.CareerOsViewModel
import kotlinx.coroutines.launch

private data class NavItem(
    val route: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector
)

private val careerOsNavItems = listOf(
    NavItem(AppRoute.DASHBOARD, "Dashboard", "Home", Icons.Rounded.Dashboard),
    NavItem(AppRoute.DISCOVERY, "Career Discovery", "Discover", Icons.Rounded.Explore),
    NavItem(AppRoute.ROADMAP, "Career Roadmap", "Roadmap", Icons.Rounded.Timeline),
    NavItem(AppRoute.LEARNING, "Learning Hub", "Learn", Icons.Rounded.Psychology),
    NavItem(AppRoute.SKILL_GAP, "Skill Gap Analyzer", "Skills", Icons.Rounded.Bolt),
    NavItem(AppRoute.PROJECTS, "Projects & Portfolio", "Projects", Icons.Rounded.Code),
    NavItem(AppRoute.OPPORTUNITIES, "Opportunities", "Jobs", Icons.Rounded.WorkOutline),
    NavItem(AppRoute.RESUME, "Resume Builder", "Resume", Icons.Rounded.Description),
    NavItem(AppRoute.INTERVIEW, "Mock Interview", "Interview", Icons.Rounded.Mic),
    NavItem(AppRoute.TOOLKIT, "Career Toolkit", "Toolkit", Icons.Rounded.Timer),
    NavItem(AppRoute.PROFILE, "Profile & Settings", "Profile", Icons.Rounded.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerOsShell(
    viewModel: CareerOsViewModel,
    prefs: WorkspacePreferences,
    onToggleTheme: () -> Unit,
    onSelectCoachTone: (String) -> Unit,
    onSelectReadinessTarget: (Int) -> Unit,
    onSelectDailyGoal: (Int) -> Unit,
    onToggleCompactCards: () -> Unit,
    onSignOutOrExitDemo: () -> Unit
) {
    val isDarkTheme = prefs.isDarkTheme
    val workspace by viewModel.workspace.collectAsStateWithLifecycle()
    val discoveryState by viewModel.discoveryState.collectAsStateWithLifecycle()
    val roadmapGenLoading by viewModel.roadmapGenLoading.collectAsStateWithLifecycle()
    val learningAiState by viewModel.learningAiState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val skillGapState by viewModel.skillGapState.collectAsStateWithLifecycle()
    val projectIdeaState by viewModel.projectIdeaState.collectAsStateWithLifecycle()
    val projectAiTextState by viewModel.projectAiTextState.collectAsStateWithLifecycle()
    val opportunityAiState by viewModel.opportunityAiState.collectAsStateWithLifecycle()
    val resumeAnalysisState by viewModel.resumeAnalysisState.collectAsStateWithLifecycle()
    val coverLetterState by viewModel.coverLetterState.collectAsStateWithLifecycle()
    val outreachAiState by viewModel.outreachAiState.collectAsStateWithLifecycle()
    val offerDecisionAiState by viewModel.offerDecisionAiState.collectAsStateWithLifecycle()
    val coachTone by viewModel.coachTone.collectAsStateWithLifecycle()
    val mockInterview by viewModel.mockInterview.collectAsStateWithLifecycle()
    val agentMessages by viewModel.agentMessages.collectAsStateWithLifecycle()
    val agentStreaming by viewModel.agentStreaming.collectAsStateWithLifecycle()

    LaunchedEffect(prefs.aiCoachTone) {
        viewModel.setCoachTone(prefs.aiCoachTone)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showAiAgentSheet by remember { mutableStateOf(false) }
    var editingOnboarding by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (workspace.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CareerTheme.colors.bgPrimary),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = CareerTheme.colors.cyan)
                Spacer(Modifier.height(14.dp))
                Text(
                    "Loading your CareerOS workspace...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CareerTheme.colors.textSecondary
                )
            }
        }
        return
    }

    if (!workspace.profile.onboardingDone || editingOnboarding) {
        BackHandler(enabled = editingOnboarding) {
            editingOnboarding = false
        }
        OnboardingWizardScreen(
            initialProfile = workspace.profile,
            onCompleteOnboarding = { updated, generateRoadmap ->
                viewModel.saveProfile(updated, generateInitialRoadmap = generateRoadmap) {
                    editingOnboarding = false
                }
            },
            onLoadDemoData = {
                viewModel.seedDemoIntoCloud()
                editingOnboarding = false
            }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoute.DASHBOARD
    val currentNavItem = careerOsNavItems.firstOrNull { it.route == currentRoute } ?: careerOsNavItems.first()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var sidebarExpanded by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        scope.launch {
            if (drawerState.isOpen) drawerState.close()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CareerTheme.colors.bgPrimary)
    ) {
        val isWideScreen = maxWidth >= 840.dp

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                containerColor = CareerTheme.colors.bgPrimary,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column(modifier = Modifier.background(CareerTheme.colors.bgSecondary)) {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = CareerTheme.colors.bgSecondary,
                                titleContentColor = CareerTheme.colors.textPrimary
                            ),
                            navigationIcon = {
                                IconButton(
                                    onClick = {
                                        if (isWideScreen) {
                                            sidebarExpanded = !sidebarExpanded
                                        } else {
                                            scope.launch {
                                                if (drawerState.isOpen) drawerState.close() else drawerState.open()
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("sidebar_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isWideScreen && sidebarExpanded) Icons.Rounded.MenuOpen else Icons.Rounded.Menu,
                                        contentDescription = "Toggle navigation menu",
                                        tint = CareerTheme.colors.textPrimary
                                    )
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = currentNavItem.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (workspace.isDemoMode) {
                                        StatusBadge("DEMO", CareerTheme.colors.warning)
                                    }
                                }
                            },
                            actions = {
                                if (workspace.isDemoMode) {
                                    TextButton(onClick = onSignOutOrExitDemo) {
                                        Text("Sign In", color = CareerTheme.colors.cyan)
                                    }
                                }
                                IconButton(onClick = onToggleTheme) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = "Toggle light or dark theme",
                                        tint = CareerTheme.colors.textPrimary
                                    )
                                }
                                IconButton(onClick = { navigateTo(AppRoute.PROFILE) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "Open profile & settings",
                                        tint = CareerTheme.colors.cyan
                                    )
                                }
                            }
                        )
                        if (workspace.isDemoMode) {
                            Surface(
                                color = CareerTheme.colors.warning.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Competition Demo Mode • Sample Data Active (${workspace.demoViewRole.label})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CareerTheme.colors.warning,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = CareerTheme.colors.cardBorder)
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { showAiAgentSheet = true },
                        containerColor = CareerTheme.colors.violet,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("floating_ai_agent_fab")
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_ai_orb),
                            contentDescription = "CareerOS AI Agent",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .border(1.dp, CareerTheme.colors.cyan, CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("CareerOS AI", style = MaterialTheme.typography.labelLarge)
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoute.DASHBOARD
                    ) {
                        composable(AppRoute.DASHBOARD) {
                            DashboardScreen(
                                state = workspace,
                                readinessTarget = prefs.readinessTarget,
                                coachTone = prefs.aiCoachTone,
                                compactCards = prefs.compactCards,
                                onNavigate = { navigateTo(it) },
                                onToggleDailyChallenge = { viewModel.toggleDailyChallenge() },
                                onSelectDemoRole = { viewModel.setDemoViewRole(it) },
                                onOpenAiAgent = { showAiAgentSheet = true }
                            )
                        }
                        composable(AppRoute.DISCOVERY) {
                            CareerDiscoveryScreen(
                                discoveryState = discoveryState,
                                onRunDiscovery = { viewModel.runCareerDiscovery(it) },
                                onGenerateRoadmapForCareer = { career ->
                                    viewModel.generatePersonalizedRoadmap(career)
                                    navigateTo(AppRoute.ROADMAP)
                                }
                            )
                        }
                        composable(AppRoute.ROADMAP) {
                            RoadmapScreen(
                                selectedCareer = workspace.profile.selectedCareer,
                                stages = workspace.roadmapStages,
                                isGenerating = roadmapGenLoading,
                                onToggleTask = { stage, taskId -> viewModel.toggleRoadmapTask(stage, taskId) },
                                onAddCustomTask = { stage, title -> viewModel.addCustomRoadmapTask(stage, title) },
                                onUpdateStage = { stage, status, deadline ->
                                    viewModel.updateStageStatusOrDeadline(stage, status, deadline)
                                },
                                onRegenerateRoadmap = { viewModel.generatePersonalizedRoadmap(it) }
                            )
                        }
                        composable(AppRoute.LEARNING) {
                            LearningHubScreen(
                                learningItems = workspace.learningItems,
                                learningAiState = learningAiState,
                                quizState = quizState,
                                flashcardsState = flashcardsState,
                                onRunTool = { mode, input, diff, cat ->
                                    viewModel.runLearningTool(mode, input, diff, cat)
                                },
                                onGenerateQuiz = { topic, diff -> viewModel.generateQuiz(topic, diff) },
                                onGenerateFlashcards = { topic, diff -> viewModel.generateFlashcards(topic, diff) },
                                onSaveActivity = { title, cat, type, content, score ->
                                    viewModel.saveLearningActivity(title, cat, type, content, score)
                                }
                            )
                        }
                        composable(AppRoute.SKILL_GAP) {
                            SkillGapScreen(
                                selectedCareer = workspace.profile.selectedCareer,
                                skills = workspace.skills,
                                skillGapState = skillGapState,
                                onUpsertSkill = { viewModel.upsertSkill(it) },
                                onDeleteSkill = { viewModel.deleteSkill(it) },
                                onRunAnalysis = { role, jd -> viewModel.runSkillGapAnalysis(role, jd) },
                                onAddSkillFromGap = { name, priority -> viewModel.addSkillFromGap(name, priority) }
                            )
                        }
                        composable(AppRoute.PROJECTS) {
                            ProjectsPortfolioScreen(
                                profile = workspace.profile,
                                skills = workspace.skills,
                                projects = workspace.projects,
                                ideaState = projectIdeaState,
                                aiTextState = projectAiTextState,
                                onUpsertProject = { viewModel.upsertProject(it) },
                                onDeleteProject = { viewModel.deleteProject(it) },
                                onGenerateIdea = { goal, lvl, stack -> viewModel.generateProjectIdea(goal, lvl, stack) },
                                onRunProjectAi = { mode, proj, q -> viewModel.runProjectAiTool(mode, proj, q) },
                                onSaveProfile = { viewModel.saveProfile(it) }
                            )
                        }
                        composable(AppRoute.OPPORTUNITIES) {
                            OpportunitiesScreen(
                                applications = workspace.applications,
                                opportunityAiState = opportunityAiState,
                                computeMatchScore = { viewModel.computeMatchScore(it) },
                                onSaveOrUpdate = { opp, status -> viewModel.saveOrUpdateOpportunity(opp, status) },
                                onUpdateApplication = { viewModel.upsertApplication(it) },
                                onRunAssistant = { opp, mode -> viewModel.runOpportunityAssistant(opp, mode) }
                            )
                        }
                        composable(AppRoute.RESUME) {
                            ResumeScreen(
                                userProfile = workspace.profile,
                                resumes = workspace.resumes,
                                analysisState = resumeAnalysisState,
                                coverLetterState = coverLetterState,
                                onUpsertResume = { viewModel.upsertResume(it) },
                                onAnalyzeResume = { resume, jd, pdf -> viewModel.analyzeResume(resume, jd, pdf) },
                                onGenerateCoverLetter = { resume, role -> viewModel.generateCoverLetter(resume, role) },
                                onNotify = { viewModel.notify(it) }
                            )
                        }
                        composable(AppRoute.INTERVIEW) {
                            InterviewScreen(
                                selectedCareer = workspace.profile.selectedCareer,
                                mockState = mockInterview,
                                pastReports = workspace.interviews,
                                onStartInterview = { role, cat, diff, lvl, count ->
                                    viewModel.startMockInterview(role, cat, diff, lvl, count)
                                },
                                onSubmitAnswer = { viewModel.submitInterviewAnswer(it) },
                                onResetInterview = { viewModel.resetMockInterview() },
                                onNotify = { viewModel.notify(it) }
                            )
                        }
                        composable(AppRoute.TOOLKIT) {
                            CareerToolkitScreen(
                                selectedCareer = workspace.profile.selectedCareer,
                                readiness = workspace.readiness,
                                readinessTarget = prefs.readinessTarget,
                                outreachAiState = outreachAiState,
                                offerDecisionAiState = offerDecisionAiState,
                                onLogFocusSession = { mins, topic -> viewModel.logFocusSession(mins, topic) },
                                onGenerateOutreach = { type, role, company, tone, notes ->
                                    viewModel.generateOutreachMessage(type, role, company, tone, notes)
                                },
                                onAnalyzeOfferDecision = { a, detA, b, detB, prio ->
                                    viewModel.analyzeOfferDecision(a, detA, b, detB, prio)
                                },
                                onNotify = { viewModel.notify(it) }
                            )
                        }
                        composable(AppRoute.PROFILE) {
                            ProfileSettingsScreen(
                                profile = workspace.profile,
                                isDemoMode = workspace.isDemoMode,
                                prefs = prefs,
                                onToggleTheme = onToggleTheme,
                                onSelectCoachTone = onSelectCoachTone,
                                onSelectReadinessTarget = onSelectReadinessTarget,
                                onSelectDailyGoal = onSelectDailyGoal,
                                onToggleCompactCards = onToggleCompactCards,
                                onEditOnboarding = { editingOnboarding = true },
                                onSeedDemoData = { viewModel.seedDemoIntoCloud() },
                                onSignOutOrExitDemo = onSignOutOrExitDemo
                            )
                        }
                    }
                }
            }
        }

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = sidebarExpanded) {
                    Surface(
                        color = CareerTheme.colors.bgSecondary,
                        border = BorderStroke(1.dp, CareerTheme.colors.cardBorder),
                        modifier = Modifier
                            .width(264.dp)
                            .fillMaxHeight()
                    ) {
                        SidebarContent(
                            currentRoute = currentRoute,
                            readinessScore = workspace.readiness.totalScore,
                            userName = workspace.profile.fullName,
                            isDemoMode = workspace.isDemoMode,
                            onSelectRoute = { navigateTo(it) },
                            onSignOutOrExitDemo = onSignOutOrExitDemo
                        )
                    }
                }
                AnimatedVisibility(visible = !sidebarExpanded) {
                    NavigationRail(
                        containerColor = CareerTheme.colors.bgSecondary,
                        contentColor = CareerTheme.colors.textPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        careerOsNavItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTo(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.shortLabel, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CareerTheme.colors.cyan,
                                    selectedTextColor = CareerTheme.colors.cyan,
                                    indicatorColor = CareerTheme.colors.violet.copy(alpha = 0.22f),
                                    unselectedIconColor = CareerTheme.colors.textSecondary,
                                    unselectedTextColor = CareerTheme.colors.textSecondary
                                )
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    mainScaffold()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = CareerTheme.colors.bgSecondary,
                        drawerContentColor = CareerTheme.colors.textPrimary,
                        modifier = Modifier.width(292.dp)
                    ) {
                        SidebarContent(
                            currentRoute = currentRoute,
                            readinessScore = workspace.readiness.totalScore,
                            userName = workspace.profile.fullName,
                            isDemoMode = workspace.isDemoMode,
                            onSelectRoute = { navigateTo(it) },
                            onSignOutOrExitDemo = onSignOutOrExitDemo
                        )
                    }
                },
                content = mainScaffold
            )
        }
    }

    if (showAiAgentSheet) {
        CareerOsAiAgentSheet(
            messages = agentMessages,
            isStreaming = agentStreaming,
            coachTone = coachTone,
            onSelectTone = { tone ->
                viewModel.setCoachTone(tone)
                onSelectCoachTone(tone)
            },
            onClearChat = { viewModel.clearAgentChat() },
            onCopyMessage = { viewModel.notify(it) },
            onSendPrompt = { viewModel.sendAgentPrompt(it) },
            onDismiss = { showAiAgentSheet = false }
        )
    }
}

@Composable
private fun SidebarContent(
    currentRoute: String,
    readinessScore: Int,
    userName: String,
    isDemoMode: Boolean,
    onSelectRoute: (String) -> Unit,
    onSignOutOrExitDemo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(CareerTheme.colors.violet, CareerTheme.colors.cyan)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.RocketLaunch,
                    contentDescription = "CareerOS",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CareerOS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CareerTheme.colors.textPrimary
                )
                Text(
                    text = userName.ifBlank { "Student" },
                    style = MaterialTheme.typography.labelSmall,
                    color = CareerTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusBadge("$readinessScore%", CareerTheme.colors.cyan)
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = CareerTheme.colors.cardBorder)
        Spacer(Modifier.height(10.dp))

        careerOsNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationDrawerItem(
                selected = selected,
                onClick = { onSelectRoute(item.route) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label, style = MaterialTheme.typography.bodyMedium) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = CareerTheme.colors.violet.copy(alpha = 0.2f),
                    selectedIconColor = CareerTheme.colors.cyan,
                    selectedTextColor = CareerTheme.colors.textPrimary,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = CareerTheme.colors.textSecondary,
                    unselectedTextColor = CareerTheme.colors.textSecondary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("nav_${item.route}")
            )
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = CareerTheme.colors.cardBorder)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onSignOutOrExitDemo)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                tint = CareerTheme.colors.error
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (isDemoMode) "Exit Demo Mode" else "Sign Out",
                style = MaterialTheme.typography.bodyMedium,
                color = CareerTheme.colors.error
            )
        }
    }
}
