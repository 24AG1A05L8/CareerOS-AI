package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.CareerAiService
import com.example.data.demo.CompetitionDemoData
import com.example.data.model.AgentChatMessage
import com.example.data.model.ApplicationStatus
import com.example.data.model.CareerReadinessBreakdown
import com.example.data.model.CareerRecommendation
import com.example.data.model.CatalogOpportunity
import com.example.data.model.DemoViewRole
import com.example.data.model.FlashcardItem
import com.example.data.model.InterviewSessionRecord
import com.example.data.model.InterviewTurnEvaluation
import com.example.data.model.LearningActivityItem
import com.example.data.model.LearningItemType
import com.example.data.model.OpportunityApplication
import com.example.data.model.ProjectIdeaResult
import com.example.data.model.ProjectStatus
import com.example.data.model.QuizQuestion
import com.example.data.model.ResumeAnalysisResult
import com.example.data.model.ResumeProfile
import com.example.data.model.RoadmapStage
import com.example.data.model.RoadmapStatus
import com.example.data.model.RoadmapTask
import com.example.data.model.SkillGapAnalysisResult
import com.example.data.model.SkillPriority
import com.example.data.model.StudentProject
import com.example.data.model.UserProfile
import com.example.data.model.UserSkill
import com.example.data.repository.CareerRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class MockInterviewUiState(
    val active: Boolean = false,
    val targetRole: String = "AI Engineer Intern",
    val category: String = "Technical",
    val difficulty: String = "INTERMEDIATE",
    val experienceLevel: String = "Student / Intern",
    val totalQuestions: Int = 4,
    val currentQuestionIndex: Int = 1,
    val currentQuestion: String = "",
    val evaluations: List<Pair<String, InterviewTurnEvaluation>> = emptyList(),
    val transcriptEntries: List<String> = emptyList(),
    val isEvaluating: Boolean = false,
    val errorMessage: String? = null,
    val completedReport: InterviewSessionRecord? = null
)

data class CareerWorkspaceState(
    val isLoading: Boolean = true,
    val isDemoMode: Boolean = false,
    val demoViewRole: DemoViewRole = DemoViewRole.STUDENT,
    val profile: UserProfile = UserProfile(),
    val roadmapStages: List<RoadmapStage> = emptyList(),
    val skills: List<UserSkill> = emptyList(),
    val projects: List<StudentProject> = emptyList(),
    val applications: List<OpportunityApplication> = emptyList(),
    val resumes: List<ResumeProfile> = emptyList(),
    val interviews: List<InterviewSessionRecord> = emptyList(),
    val learningItems: List<LearningActivityItem> = emptyList(),
    val readiness: CareerReadinessBreakdown = CareerReadinessBreakdown(0, 0, 0, 0, 0, 0),
    val errorMessage: String? = null
)

class CareerOsViewModel(
    private val repository: CareerRepository?,
    private val aiService: CareerAiService,
    private val currentUserId: String,
    private val isDemoMode: Boolean,
    private val authDisplayName: String,
    private val authEmail: String
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _demoViewRole = MutableStateFlow(DemoViewRole.STUDENT)

    // In-memory state used strictly when running in Competition Demo Mode (no Firestore access)
    private val _demoProfile = MutableStateFlow(CompetitionDemoData.demoProfile(currentUserId))
    private val _demoStages = MutableStateFlow(CompetitionDemoData.demoRoadmapStages(currentUserId))
    private val _demoSkills = MutableStateFlow(CompetitionDemoData.demoSkills(currentUserId))
    private val _demoProjects = MutableStateFlow(CompetitionDemoData.demoProjects(currentUserId))
    private val _demoApplications = MutableStateFlow(CompetitionDemoData.demoApplications(currentUserId))
    private val _demoResumes = MutableStateFlow(CompetitionDemoData.demoResumes(currentUserId))
    private val _demoInterviews = MutableStateFlow(CompetitionDemoData.demoInterviews(currentUserId))
    private val _demoLearningItems = MutableStateFlow(CompetitionDemoData.demoLearningItems(currentUserId))

    private val _isSeedingCloud = MutableStateFlow(false)

    private val profileFlow = if (isDemoMode || repository == null) {
        _demoProfile
    } else {
        repository.observeProfile(currentUserId)
            .catch { err -> emitCloudStreamError(err, "profile") }
    }

    private val stagesFlow = if (isDemoMode || repository == null) {
        _demoStages
    } else {
        repository.observeRoadmapStages(currentUserId)
            .catch { err -> emitCloudStreamError(err, "roadmap") }
    }

    private val skillsFlow = if (isDemoMode || repository == null) {
        _demoSkills
    } else {
        repository.observeSkills(currentUserId)
            .catch { err -> emitCloudStreamError(err, "skills") }
    }

    private val projectsFlow = if (isDemoMode || repository == null) {
        _demoProjects
    } else {
        repository.observeProjects(currentUserId)
            .catch { err -> emitCloudStreamError(err, "projects") }
    }

    private val appsFlow = if (isDemoMode || repository == null) {
        _demoApplications
    } else {
        repository.observeApplications(currentUserId)
            .catch { err -> emitCloudStreamError(err, "applications") }
    }

    private val resumesFlow = if (isDemoMode || repository == null) {
        _demoResumes
    } else {
        repository.observeResumes(currentUserId)
            .catch { err -> emitCloudStreamError(err, "resumes") }
    }

    private val interviewsFlow = if (isDemoMode || repository == null) {
        _demoInterviews
    } else {
        repository.observeInterviews(currentUserId)
            .catch { err -> emitCloudStreamError(err, "interviews") }
    }

    private val learningFlow = if (isDemoMode || repository == null) {
        _demoLearningItems
    } else {
        repository.observeLearningItems(currentUserId)
            .catch { err -> emitCloudStreamError(err, "learning items") }
    }

    private val _streamError = MutableStateFlow<String?>(null)

    val workspace: StateFlow<CareerWorkspaceState> = combine(
        profileFlow,
        stagesFlow,
        skillsFlow,
        projectsFlow,
        appsFlow,
        resumesFlow,
        interviewsFlow,
        learningFlow,
        _demoViewRole,
        _streamError
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val rawProfile = values[0] as UserProfile?
        @Suppress("UNCHECKED_CAST")
        val stages = values[1] as List<RoadmapStage>
        @Suppress("UNCHECKED_CAST")
        val skills = values[2] as List<UserSkill>
        @Suppress("UNCHECKED_CAST")
        val projects = values[3] as List<StudentProject>
        @Suppress("UNCHECKED_CAST")
        val apps = values[4] as List<OpportunityApplication>
        @Suppress("UNCHECKED_CAST")
        val resumes = values[5] as List<ResumeProfile>
        @Suppress("UNCHECKED_CAST")
        val interviews = values[6] as List<InterviewSessionRecord>
        @Suppress("UNCHECKED_CAST")
        val learning = values[7] as List<LearningActivityItem>
        val viewRole = values[8] as DemoViewRole
        val err = values[9] as String?

        val resolvedProfile = rawProfile ?: UserProfile(
            userId = currentUserId,
            fullName = authDisplayName.ifBlank { "CareerOS Student" },
            email = authEmail,
            onboardingDone = false
        )

        val readiness = CompetitionDemoData.computeReadiness(
            skills = skills,
            projects = projects,
            stages = stages,
            resumes = resumes,
            interviews = interviews
        )

        CareerWorkspaceState(
            isLoading = false,
            isDemoMode = isDemoMode,
            demoViewRole = viewRole,
            profile = resolvedProfile,
            roadmapStages = stages,
            skills = skills,
            projects = projects,
            applications = apps,
            resumes = resumes,
            interviews = interviews,
            learningItems = learning,
            readiness = readiness,
            errorMessage = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CareerWorkspaceState(isLoading = !isDemoMode, isDemoMode = isDemoMode)
    )

    // AI feature states
    private val _discoveryState = MutableStateFlow<AiTaskState<List<CareerRecommendation>>>(
        if (isDemoMode) AiTaskState.Success(CompetitionDemoData.presetCareers.take(3)) else AiTaskState.Idle
    )
    val discoveryState: StateFlow<AiTaskState<List<CareerRecommendation>>> = _discoveryState.asStateFlow()

    private val _roadmapGenLoading = MutableStateFlow(false)
    val roadmapGenLoading: StateFlow<Boolean> = _roadmapGenLoading.asStateFlow()

    private val _learningAiState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val learningAiState: StateFlow<AiTaskState<String>> = _learningAiState.asStateFlow()

    private val _quizState = MutableStateFlow<AiTaskState<List<QuizQuestion>>>(AiTaskState.Idle)
    val quizState: StateFlow<AiTaskState<List<QuizQuestion>>> = _quizState.asStateFlow()

    private val _flashcardsState = MutableStateFlow<AiTaskState<List<FlashcardItem>>>(AiTaskState.Idle)
    val flashcardsState: StateFlow<AiTaskState<List<FlashcardItem>>> = _flashcardsState.asStateFlow()

    private val _skillGapState = MutableStateFlow<AiTaskState<SkillGapAnalysisResult>>(AiTaskState.Idle)
    val skillGapState: StateFlow<AiTaskState<SkillGapAnalysisResult>> = _skillGapState.asStateFlow()

    private val _projectIdeaState = MutableStateFlow<AiTaskState<ProjectIdeaResult>>(AiTaskState.Idle)
    val projectIdeaState: StateFlow<AiTaskState<ProjectIdeaResult>> = _projectIdeaState.asStateFlow()

    private val _projectAiTextState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val projectAiTextState: StateFlow<AiTaskState<String>> = _projectAiTextState.asStateFlow()

    private val _opportunityAiState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val opportunityAiState: StateFlow<AiTaskState<String>> = _opportunityAiState.asStateFlow()

    private val _resumeAnalysisState = MutableStateFlow<AiTaskState<ResumeAnalysisResult>>(AiTaskState.Idle)
    val resumeAnalysisState: StateFlow<AiTaskState<ResumeAnalysisResult>> = _resumeAnalysisState.asStateFlow()

    private val _coverLetterState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val coverLetterState: StateFlow<AiTaskState<String>> = _coverLetterState.asStateFlow()

    private val _outreachAiState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val outreachAiState: StateFlow<AiTaskState<String>> = _outreachAiState.asStateFlow()

    private val _offerDecisionAiState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val offerDecisionAiState: StateFlow<AiTaskState<String>> = _offerDecisionAiState.asStateFlow()

    private val _coachTone = MutableStateFlow("Encouraging Mentor")
    val coachTone: StateFlow<String> = _coachTone.asStateFlow()

    private val _mockInterview = MutableStateFlow(MockInterviewUiState())
    val mockInterview: StateFlow<MockInterviewUiState> = _mockInterview.asStateFlow()

    private val welcomeAgentMessage = AgentChatMessage(
        id = "welcome_ai",
        isUser = false,
        text = "Hi! I'm **CareerOS AI**, your personal career agent. Ask me anything about your career path, skill gaps, 90-day roadmap, projects, resume, or interview prep!"
    )

    private val _agentMessages = MutableStateFlow(listOf(welcomeAgentMessage))
    val agentMessages: StateFlow<List<AgentChatMessage>> = _agentMessages.asStateFlow()

    private val _agentStreaming = MutableStateFlow(false)
    val agentStreaming: StateFlow<Boolean> = _agentStreaming.asStateFlow()

    private fun emitCloudStreamError(error: Throwable, label: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Error observing $label", root)
        _streamError.value = root.localizedMessage ?: "Failed to sync $label"
    }

    fun setDemoViewRole(role: DemoViewRole) {
        _demoViewRole.value = role
    }

    fun notify(message: String) {
        _toastEvents.tryEmit(message)
    }

    // --- Profile & Onboarding ---
    fun saveProfile(profile: UserProfile, generateInitialRoadmap: Boolean = false, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val clean = profile.copy(userId = currentUserId, onboardingDone = true)
            if (isDemoMode || repository == null) {
                _demoProfile.value = clean
                notify("Profile updated in Demo Mode")
                if (generateInitialRoadmap) {
                    generatePersonalizedRoadmap(
                        targetCareer = clean.selectedCareer.ifBlank { clean.desiredRole.ifBlank { "AI Engineer" } },
                        overrideProfile = clean
                    )
                }
                onDone()
            } else {
                repository.saveUserProfile(clean)
                    .onSuccess {
                        notify("Profile saved to cloud")
                        if (generateInitialRoadmap) {
                            generatePersonalizedRoadmap(
                                targetCareer = clean.selectedCareer.ifBlank { clean.desiredRole.ifBlank { "AI Engineer" } },
                                overrideProfile = clean
                            )
                        }
                        onDone()
                    }
                    .onFailure { err ->
                        notify("Save failed: ${err.localizedMessage}")
                    }
            }
        }
    }

    fun toggleDailyChallenge() {
        val current = workspace.value.profile
        val updated = current.copy(
            dailyChallengeCompleted = !current.dailyChallengeCompleted,
            streakDays = if (!current.dailyChallengeCompleted) current.streakDays + 1 else (current.streakDays - 1).coerceAtLeast(0),
            learningHours = if (!current.dailyChallengeCompleted) current.learningHours + 1 else current.learningHours
        )
        saveProfile(updated)
    }

    fun seedDemoIntoCloud() {
        if (isDemoMode || repository == null) {
            _demoProfile.value = CompetitionDemoData.demoProfile(currentUserId)
            _demoStages.value = CompetitionDemoData.demoRoadmapStages(currentUserId)
            _demoSkills.value = CompetitionDemoData.demoSkills(currentUserId)
            _demoProjects.value = CompetitionDemoData.demoProjects(currentUserId)
            _demoApplications.value = CompetitionDemoData.demoApplications(currentUserId)
            _demoResumes.value = CompetitionDemoData.demoResumes(currentUserId)
            _demoInterviews.value = CompetitionDemoData.demoInterviews(currentUserId)
            _demoLearningItems.value = CompetitionDemoData.demoLearningItems(currentUserId)
            notify("Demo workspace reset to full competition data")
            return
        }
        viewModelScope.launch {
            if (_isSeedingCloud.value) return@launch
            _isSeedingCloud.value = true
            try {
                repository.seedCompetitionDemoData()
                    .onSuccess { notify("Competition Demo Data loaded into your Firestore workspace!") }
                    .onFailure { notify("Could not load demo data: ${it.localizedMessage}") }
            } finally {
                _isSeedingCloud.value = false
            }
        }
    }

    // --- Module 1: AI Career Discovery ---
    fun runCareerDiscovery(assessmentText: String) {
        viewModelScope.launch {
            _discoveryState.value = AiTaskState.Loading
            aiService.discoverCareers(assessmentText)
                .onSuccess { _discoveryState.value = AiTaskState.Success(it) }
                .onFailure { err ->
                    _discoveryState.value = AiTaskState.Error(err.localizedMessage ?: "Career discovery failed")
                }
        }
    }

    // --- Module 2: AI Career Roadmap ---
    fun generatePersonalizedRoadmap(targetCareer: String, overrideProfile: UserProfile? = null) {
        viewModelScope.launch {
            _roadmapGenLoading.value = true
            val p = overrideProfile ?: workspace.value.profile
            val skillsStr = workspace.value.skills.joinToString { "${it.name} (${it.proficiency}%)" }
            val ctx = "Name: ${p.fullName}, Degree: ${p.degree} ${p.branch}, Experience: ${p.experienceLevel}, Interests: ${p.interests.joinToString()}, Skills: $skillsStr"
            aiService.generateRoadmap(currentUserId, targetCareer, ctx)
                .onSuccess { generated ->
                    val updatedProfile = p.copy(selectedCareer = targetCareer, onboardingDone = true)
                    if (isDemoMode || repository == null) {
                        _demoProfile.value = updatedProfile
                        _demoStages.value = generated
                        notify("Generated personalized $targetCareer roadmap!")
                    } else {
                        repository.saveUserProfile(updatedProfile)
                        repository.replaceRoadmapStages(generated)
                            .onSuccess { notify("Saved personalized $targetCareer roadmap!") }
                            .onFailure { notify("Roadmap save failed: ${it.localizedMessage}") }
                    }
                }
                .onFailure { err ->
                    notify("AI Roadmap error: ${err.localizedMessage}")
                }
            _roadmapGenLoading.value = false
        }
    }

    fun toggleRoadmapTask(stage: RoadmapStage, taskId: String) {
        val newTasks = stage.tasks.map { if (it.id == taskId) it.copy(completed = !it.completed) else it }
        val allDone = newTasks.isNotEmpty() && newTasks.all { it.completed }
        val anyDone = newTasks.any { it.completed }
        val newStatus = when {
            stage.status == RoadmapStatus.PAUSED.name -> RoadmapStatus.PAUSED.name
            allDone -> RoadmapStatus.COMPLETED.name
            anyDone -> RoadmapStatus.IN_PROGRESS.name
            else -> RoadmapStatus.NOT_STARTED.name
        }
        updateStage(stage.copy(tasks = newTasks, status = newStatus))
    }

    fun addCustomRoadmapTask(stage: RoadmapStage, taskTitle: String) {
        if (taskTitle.isBlank()) return
        val newTask = RoadmapTask(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = taskTitle.trim(),
            completed = false
        )
        updateStage(stage.copy(tasks = stage.tasks + newTask))
    }

    fun updateStageStatusOrDeadline(stage: RoadmapStage, status: String, deadline: String) {
        updateStage(stage.copy(status = status, deadlineLabel = deadline))
    }

    private fun updateStage(updated: RoadmapStage) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                _demoStages.update { list -> list.map { if (it.id == updated.id) updated else it } }
            } else {
                repository.updateRoadmapStage(updated)
                    .onFailure { notify("Update failed: ${it.localizedMessage}") }
            }
        }
    }

    // --- Module 3: AI Learning Hub ---
    fun runLearningTool(mode: String, input: String, difficulty: String, category: String) {
        if (input.isBlank()) return
        viewModelScope.launch {
            _learningAiState.value = AiTaskState.Loading
            val prompt = when (mode) {
                "ELI5" -> "Explain '$input' like I'm a complete beginner ($difficulty context, category: $category). Use simple analogies and a quick concrete example."
                "CODE" -> "Explain this code line-by-line clearly for a $difficulty student, highlighting time complexity and potential pitfalls:\n\n$input"
                "STUDY_PLAN" -> "Create a practical 7-day daily & weekly study plan for '$input' ($difficulty level, category: $category) with 60–90 min/day actionable goals."
                "SUMMARIZER" -> "Summarize these learning notes into crisp key takeaways, core definitions, and 3 revision checkpoints:\n\n$input"
                else -> "As an expert AI Tutor for $category ($difficulty level), answer this student question clearly with structured steps and examples:\n\n$input"
            }
            aiService.generateText(prompt)
                .onSuccess { _learningAiState.value = AiTaskState.Success(it) }
                .onFailure { _learningAiState.value = AiTaskState.Error(it.localizedMessage ?: "AI Tutor failed") }
        }
    }

    fun generateQuiz(topic: String, difficulty: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _quizState.value = AiTaskState.Loading
            aiService.generateQuiz(topic, difficulty)
                .onSuccess { _quizState.value = AiTaskState.Success(it) }
                .onFailure { _quizState.value = AiTaskState.Error(it.localizedMessage ?: "Quiz failed") }
        }
    }

    fun generateFlashcards(topic: String, difficulty: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _flashcardsState.value = AiTaskState.Loading
            aiService.generateFlashcards(topic, difficulty)
                .onSuccess { _flashcardsState.value = AiTaskState.Success(it) }
                .onFailure { _flashcardsState.value = AiTaskState.Error(it.localizedMessage ?: "Flashcards failed") }
        }
    }

    fun saveLearningActivity(title: String, category: String, type: LearningItemType, content: String, scorePercent: Int = 100) {
        viewModelScope.launch {
            val item = LearningActivityItem(
                id = if (isDemoMode) "learn_${UUID.randomUUID().toString().take(6)}" else "",
                userId = currentUserId,
                title = title,
                category = category,
                itemType = type.name,
                content = content,
                scorePercent = scorePercent,
                completed = true
            )
            if (isDemoMode || repository == null) {
                _demoLearningItems.update { listOf(item) + it }
                notify("Saved to Learning History")
            } else {
                repository.saveLearningItem(item)
                    .onSuccess { notify("Saved to Learning History") }
                    .onFailure { notify("Save failed: ${it.localizedMessage}") }
            }
        }
    }

    // --- Module 4: Skill Gap Analyzer ---
    fun upsertSkill(skill: UserSkill) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                val item = if (skill.id.isBlank()) {
                    skill.copy(id = "sk_${UUID.randomUUID().toString().take(6)}", userId = currentUserId)
                } else skill
                _demoSkills.update { list ->
                    if (list.any { it.id == item.id }) list.map { if (it.id == item.id) item else it }
                    else list + item
                }
                notify("Skill updated (self-reported)")
            } else {
                repository.upsertSkill(skill)
                    .onSuccess { notify("Skill saved") }
                    .onFailure { notify("Skill save failed: ${it.localizedMessage}") }
            }
        }
    }

    fun deleteSkill(skillId: String) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                _demoSkills.update { it.filterNot { sk -> sk.id == skillId } }
            } else {
                repository.deleteSkill(skillId)
            }
        }
    }

    fun runSkillGapAnalysis(targetRole: String, jobDescription: String) {
        viewModelScope.launch {
            _skillGapState.value = AiTaskState.Loading
            val skillsSummary = workspace.value.skills.joinToString("\n") {
                "- ${it.name} (${it.category}): self-reported ${it.proficiency}% / target ${it.targetLevel}%"
            }.ifBlank { "No skills added yet." }
            aiService.analyzeSkillGap(targetRole, skillsSummary, jobDescription)
                .onSuccess { _skillGapState.value = AiTaskState.Success(it) }
                .onFailure { _skillGapState.value = AiTaskState.Error(it.localizedMessage ?: "Skill gap analysis failed") }
        }
    }

    fun addSkillFromGap(name: String, priority: String) {
        upsertSkill(
            UserSkill(
                userId = currentUserId,
                name = name,
                category = "Target Gap",
                proficiency = 15,
                targetLevel = 85,
                priority = SkillPriority.fromRaw(priority.uppercase()).name,
                selfReported = true
            )
        )
    }

    // --- Module 5: AI Project Builder & Portfolio ---
    fun upsertProject(project: StudentProject) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                val item = if (project.id.isBlank()) {
                    project.copy(id = "proj_${UUID.randomUUID().toString().take(6)}", userId = currentUserId)
                } else project
                _demoProjects.update { list ->
                    if (list.any { it.id == item.id }) list.map { if (it.id == item.id) item else it }
                    else listOf(item) + list
                }
                notify("Project saved")
            } else {
                repository.upsertProject(project)
                    .onSuccess { notify("Project saved to cloud") }
                    .onFailure { notify("Project save failed: ${it.localizedMessage}") }
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                _demoProjects.update { it.filterNot { p -> p.id == projectId } }
                notify("Project deleted")
            } else {
                repository.deleteProject(projectId)
                    .onSuccess { notify("Project deleted") }
            }
        }
    }

    fun generateProjectIdea(goal: String, level: String, techPrefs: String) {
        viewModelScope.launch {
            _projectIdeaState.value = AiTaskState.Loading
            aiService.generateProjectIdea(goal, level, techPrefs)
                .onSuccess { _projectIdeaState.value = AiTaskState.Success(it) }
                .onFailure { _projectIdeaState.value = AiTaskState.Error(it.localizedMessage ?: "Idea generation failed") }
        }
    }

    fun runProjectAiTool(mode: String, project: StudentProject, question: String = "") {
        viewModelScope.launch {
            _projectAiTextState.value = AiTaskState.Loading
            val prompt = when (mode) {
                "DOCS" -> """
                    Generate a clean, professional README.md and technical documentation for this project:
                    Title: ${project.title}
                    Category: ${project.category}
                    Problem: ${project.problemStatement}
                    Description: ${project.description}
                    Stack: ${project.techStack.joinToString()}
                    Include: Overview, Architecture, Feature List, Installation Steps, and Next Milestones.
                """.trimIndent()
                "REVIEW" -> """
                    Review this student project submission (note: do not claim to have inspected private repository source code; review only the submitted metadata below):
                    Title: ${project.title}
                    Stack: ${project.techStack.joinToString()}
                    Description: ${project.description}
                    Provide: 1) Architecture strengths, 2) Missing production engineering signals, 3) Resume impact bullets, 4) Next 3 upgrades.
                """.trimIndent()
                else -> """
                    As an AI Project Mentor, answer the student's question about their project "${project.title}" (${project.techStack.joinToString()}):
                    $question
                """.trimIndent()
            }
            aiService.generateText(prompt)
                .onSuccess { text ->
                    _projectAiTextState.value = AiTaskState.Success(text)
                    if (mode == "DOCS") {
                        upsertProject(project.copy(aiDocumentation = text))
                    } else if (mode == "REVIEW") {
                        upsertProject(project.copy(aiReviewFeedback = text))
                    }
                }
                .onFailure { _projectAiTextState.value = AiTaskState.Error(it.localizedMessage ?: "Project AI failed") }
        }
    }

    // --- Module 6: Opportunity Discovery & Tracker ---
    fun computeMatchScore(opp: CatalogOpportunity): Int {
        val userSkills = workspace.value.skills.map { it.name.lowercase() }
        if (opp.skillsRequired.isEmpty()) return 75
        val matched = opp.skillsRequired.count { req ->
            userSkills.any { us -> us.contains(req.lowercase()) || req.lowercase().contains(us) }
        }
        val base = 55 + ((matched.toFloat() / opp.skillsRequired.size) * 40).toInt()
        return base.coerceIn(50, 97)
    }

    fun saveOrUpdateOpportunity(opp: CatalogOpportunity, status: ApplicationStatus, notes: String = "", coverLetter: String = "") {
        viewModelScope.launch {
            val existing = workspace.value.applications.firstOrNull { it.opportunityId == opp.id }
            val app = OpportunityApplication(
                id = existing?.id ?: opp.id,
                userId = currentUserId,
                opportunityId = opp.id,
                title = opp.title,
                organization = opp.organization,
                category = opp.category,
                location = opp.location,
                remote = opp.remote,
                paid = opp.paid,
                deadline = opp.deadline,
                sourceLabel = opp.sourceLabel,
                demoSample = opp.demoSample,
                status = status.name,
                skillsRequired = opp.skillsRequired,
                eligibility = opp.eligibility,
                notes = notes.ifBlank { existing?.notes.orEmpty() },
                coverLetterDraft = coverLetter.ifBlank { existing?.coverLetterDraft.orEmpty() },
                matchScore = computeMatchScore(opp)
            )
            upsertApplication(app)
        }
    }

    fun upsertApplication(app: OpportunityApplication) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                _demoApplications.update { list ->
                    if (list.any { it.id == app.id }) list.map { if (it.id == app.id) app else it }
                    else listOf(app) + list
                }
                notify("Tracker updated: ${app.status}")
            } else {
                repository.upsertApplication(app)
                    .onSuccess { notify("Application updated: ${app.status}") }
                    .onFailure { notify("Tracker update failed: ${it.localizedMessage}") }
            }
        }
    }

    fun runOpportunityAssistant(opp: CatalogOpportunity, mode: String) {
        viewModelScope.launch {
            _opportunityAiState.value = AiTaskState.Loading
            val p = workspace.value.profile
            val skills = workspace.value.skills.joinToString { "${it.name} (${it.proficiency}%)" }
            val prompt = when (mode) {
                "COVER_LETTER" -> """
                    Draft a concise, tailored cover letter for this sample opportunity:
                    Role: ${opp.title} at ${opp.organization}
                    Required Skills: ${opp.skillsRequired.joinToString()}
                    Candidate: ${p.fullName}, ${p.degree} ${p.branch} at ${p.collegeName}, Skills: $skills.
                """.trimIndent()
                else -> """
                    Analyze this opportunity for the student and provide:
                    1) Required skills breakdown & match rationale
                    2) 3 tailored short-answer application responses
                    3) 2 resume bullets to highlight before applying
                    Opportunity: ${opp.title} (${opp.organization}) - ${opp.description}
                    Student Skills: $skills
                """.trimIndent()
            }
            aiService.generateText(prompt)
                .onSuccess { _opportunityAiState.value = AiTaskState.Success(it) }
                .onFailure { _opportunityAiState.value = AiTaskState.Error(it.localizedMessage ?: "Assistant failed") }
        }
    }

    // --- Module 7: AI Resume Builder & Analyzer ---
    fun upsertResume(resume: ResumeProfile) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                val item = if (resume.id.isBlank()) {
                    resume.copy(id = "res_${UUID.randomUUID().toString().take(6)}", userId = currentUserId)
                } else resume
                _demoResumes.update { list ->
                    if (list.any { it.id == item.id }) list.map { if (it.id == item.id) item else it }
                    else listOf(item) + list
                }
                notify("Resume version saved")
            } else {
                repository.upsertResume(resume)
                    .onSuccess { notify("Resume saved to cloud") }
                    .onFailure { notify("Resume save failed: ${it.localizedMessage}") }
            }
        }
    }

    fun deleteResume(resumeId: String) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                _demoResumes.update { it.filterNot { r -> r.id == resumeId } }
            } else {
                repository.deleteResume(resumeId)
            }
        }
    }

    fun analyzeResume(resume: ResumeProfile?, jobDescription: String, pdfBytes: ByteArray? = null) {
        viewModelScope.launch {
            _resumeAnalysisState.value = AiTaskState.Loading
            val resumeText = if (resume != null && pdfBytes == null) {
                """
                Name: ${resume.fullName}
                Headline: ${resume.headline}
                Objective: ${resume.careerObjective}
                Education: ${resume.educationSummary}
                Skills: ${resume.technicalSkills.joinToString()}
                Projects: ${resume.projectsSummary}
                Experience: ${resume.experienceSummary}
                Certifications: ${resume.certificationsSummary}
                Achievements: ${resume.achievementsSummary}
                """.trimIndent()
            } else ""

            aiService.analyzeResume(resumeText, jobDescription, pdfBytes)
                .onSuccess { res ->
                    _resumeAnalysisState.value = AiTaskState.Success(res)
                    if (resume != null) {
                        upsertResume(
                            resume.copy(
                                lastAiScore = res.overallScore,
                                lastAiFeedback = res.summaryFeedback
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _resumeAnalysisState.value = AiTaskState.Error(err.localizedMessage ?: "Resume analysis failed")
                }
        }
    }

    fun generateCoverLetter(resume: ResumeProfile, targetCompanyAndRole: String) {
        viewModelScope.launch {
            _coverLetterState.value = AiTaskState.Loading
            val prompt = """
                Write a crisp, persuasive 3-paragraph cover letter for $targetCompanyAndRole based on this resume:
                Name: ${resume.fullName}
                Education: ${resume.educationSummary}
                Skills: ${resume.technicalSkills.joinToString()}
                Projects: ${resume.projectsSummary}
                Experience: ${resume.experienceSummary}
            """.trimIndent()
            aiService.generateText(prompt)
                .onSuccess { _coverLetterState.value = AiTaskState.Success(it) }
                .onFailure { _coverLetterState.value = AiTaskState.Error(it.localizedMessage ?: "Cover letter failed") }
        }
    }

    // --- Module 8: AI Mock Interview Studio ---
    fun startMockInterview(
        targetRole: String,
        category: String,
        difficulty: String,
        experienceLevel: String,
        questionCount: Int
    ) {
        viewModelScope.launch {
            _mockInterview.value = MockInterviewUiState(
                active = true,
                targetRole = targetRole,
                category = category,
                difficulty = difficulty,
                experienceLevel = experienceLevel,
                totalQuestions = questionCount,
                currentQuestionIndex = 1,
                isEvaluating = true
            )
            val prompt = """
                You are starting a $difficulty $category mock interview for a $experienceLevel candidate targeting "$targetRole".
                Return ONLY the very first interview question (1 concise question, no preamble).
            """.trimIndent()
            aiService.generateText(prompt)
                .onSuccess { q ->
                    _mockInterview.update { it.copy(currentQuestion = q, isEvaluating = false) }
                }
                .onFailure { err ->
                    _mockInterview.update {
                        it.copy(isEvaluating = false, errorMessage = err.localizedMessage ?: "Could not start interview")
                    }
                }
        }
    }

    fun submitInterviewAnswer(answer: String) {
        val state = _mockInterview.value
        if (!state.active || answer.isBlank() || state.isEvaluating) return
        viewModelScope.launch {
            _mockInterview.update { it.copy(isEvaluating = true, errorMessage = null) }
            aiService.evaluateInterviewAnswer(
                targetRole = state.targetRole,
                category = state.category,
                difficulty = state.difficulty,
                currentQuestion = state.currentQuestion,
                studentAnswer = answer,
                questionNumber = state.currentQuestionIndex,
                totalQuestions = state.totalQuestions
            ).onSuccess { eval ->
                val updatedEvals = state.evaluations + (state.currentQuestion to eval)
                val updatedTranscript = state.transcriptEntries + "Q${state.currentQuestionIndex}: ${state.currentQuestion}\nA: $answer"
                val nextQ = eval.nextQuestion
                if (nextQ != null && state.currentQuestionIndex < state.totalQuestions) {
                    _mockInterview.update {
                        it.copy(
                            isEvaluating = false,
                            evaluations = updatedEvals,
                            transcriptEntries = updatedTranscript,
                            currentQuestionIndex = state.currentQuestionIndex + 1,
                            currentQuestion = nextQ
                        )
                    }
                } else {
                    val comm = updatedEvals.map { it.second.communicationScore }.average().toInt()
                    val tech = updatedEvals.map { it.second.technicalScore }.average().toInt()
                    val rel = updatedEvals.map { it.second.relevanceScore }.average().toInt()
                    val str = updatedEvals.map { it.second.structureScore }.average().toInt()
                    val topics = updatedEvals.flatMap { it.second.practiceTopics }.distinct().take(10)
                    val feedback = updatedEvals.joinToString("\n\n") { (q, e) ->
                        "• $q\nStrengths: ${e.strengths}\nImprove: ${e.weaknesses}"
                    }
                    val record = InterviewSessionRecord(
                        id = if (isDemoMode) "int_${UUID.randomUUID().toString().take(6)}" else "",
                        userId = currentUserId,
                        targetRole = state.targetRole,
                        category = state.category,
                        difficulty = state.difficulty,
                        experienceLevel = state.experienceLevel,
                        questionsCount = updatedEvals.size,
                        communicationScore = comm,
                        technicalScore = tech,
                        relevanceScore = rel,
                        structureScore = str,
                        overallFeedback = feedback,
                        practiceTopics = topics,
                        transcriptSummary = updatedTranscript.joinToString("\n\n")
                    )
                    saveInterviewRecord(record)
                    _mockInterview.update {
                        it.copy(
                            active = false,
                            isEvaluating = false,
                            evaluations = updatedEvals,
                            transcriptEntries = updatedTranscript,
                            completedReport = record
                        )
                    }
                }
            }.onFailure { err ->
                _mockInterview.update {
                    it.copy(isEvaluating = false, errorMessage = err.localizedMessage ?: "Evaluation failed")
                }
            }
        }
    }

    private fun saveInterviewRecord(record: InterviewSessionRecord) {
        viewModelScope.launch {
            if (isDemoMode || repository == null) {
                _demoInterviews.update { listOf(record) + it }
                notify("Interview report saved")
            } else {
                repository.saveInterviewRecord(record)
                    .onSuccess { notify("Interview report saved to cloud") }
            }
        }
    }

    fun resetMockInterview() {
        _mockInterview.value = MockInterviewUiState()
    }

    // --- Module 9: Career Toolkit (Focus Timer, Outreach AI, Offer Decision AI) ---
    fun setCoachTone(tone: String) {
        _coachTone.value = tone
    }

    fun logFocusSession(minutes: Int, topic: String) {
        viewModelScope.launch {
            val cleanTopic = topic.trim().ifBlank { "Deep Focus Study" }
            val hoursAdded = (minutes / 25).coerceAtLeast(1)
            val current = workspace.value.profile
            val updatedProfile = current.copy(
                userId = currentUserId,
                onboardingDone = true,
                learningHours = current.learningHours + hoursAdded
            )
            val item = LearningActivityItem(
                id = if (isDemoMode) "learn_${UUID.randomUUID().toString().take(6)}" else "",
                userId = currentUserId,
                title = "Focus Session (${minutes}m): ${cleanTopic.take(45)}",
                category = current.selectedCareer.ifBlank { "Career Prep" },
                itemType = LearningItemType.STUDY_PLAN.name,
                content = "Completed $minutes minutes of distraction-free study on $cleanTopic (+${hoursAdded}h logged to workspace).",
                scorePercent = 100,
                completed = true
            )
            if (isDemoMode || repository == null) {
                _demoProfile.value = updatedProfile
                _demoLearningItems.update { listOf(item) + it }
                notify("Logged ${minutes}m focus session (+${hoursAdded}h)")
            } else {
                repository.saveUserProfile(updatedProfile)
                repository.saveLearningItem(item)
                    .onSuccess { notify("Logged ${minutes}m focus session (+${hoursAdded}h)") }
                    .onFailure { notify("Focus log failed: ${it.localizedMessage}") }
            }
        }
    }

    fun generateOutreachMessage(
        outreachType: String,
        recipientRole: String,
        company: String,
        tone: String,
        notes: String
    ) {
        viewModelScope.launch {
            _outreachAiState.value = AiTaskState.Loading
            val p = workspace.value.profile
            val topSkills = workspace.value.skills.take(5).joinToString { it.name }
            val topProjects = workspace.value.projects.take(2).joinToString { it.title }
            val prompt = """
                Write a concise, authentic, high-reply-rate $outreachType message.
                Sender: ${p.fullName}, ${p.degree} ${p.branch} (${p.academicYear}) at ${p.collegeName}.
                Target Career: ${p.selectedCareer.ifBlank { p.desiredRole }}
                Top Skills: $topSkills
                Projects: $topProjects
                Recipient Role: $recipientRole at $company
                Desired Tone: $tone
                Extra Context: ${notes.ifBlank { "Highlight relevant projects and ask for a 10-minute chat or referral guidance." }}
                Include a subject line (if email) and keep it respectful and under 140 words.
            """.trimIndent()
            aiService.generateText(prompt)
                .onSuccess { _outreachAiState.value = AiTaskState.Success(it) }
                .onFailure { _outreachAiState.value = AiTaskState.Error(it.localizedMessage ?: "Outreach generation failed") }
        }
    }

    fun analyzeOfferDecision(
        optionA: String,
        detailsA: String,
        optionB: String,
        detailsB: String,
        priorities: String
    ) {
        viewModelScope.launch {
            _offerDecisionAiState.value = AiTaskState.Loading
            val p = workspace.value.profile
            val prompt = """
                As a pragmatic career advisor for ${p.fullName} (targeting ${p.selectedCareer.ifBlank { p.desiredRole }}), compare these two career/internship offers or paths objectively:
                Option A — $optionA:
                $detailsA

                Option B — $optionB:
                $detailsB

                Student Priorities: $priorities

                Provide:
                1) Side-by-side trade-off summary (Growth, Compensation/ROI, Resume Signal, Lifestyle)
                2) Recommendation based strictly on the stated priorities
                3) 2 polite negotiation or clarifying questions to ask before deciding.
            """.trimIndent()
            aiService.generateText(prompt)
                .onSuccess { _offerDecisionAiState.value = AiTaskState.Success(it) }
                .onFailure { _offerDecisionAiState.value = AiTaskState.Error(it.localizedMessage ?: "Comparison failed") }
        }
    }

    fun clearAgentChat() {
        _agentMessages.value = listOf(welcomeAgentMessage)
    }

    // --- Central AI Career Agent ---
    fun sendAgentPrompt(prompt: String) {
        if (prompt.isBlank() || _agentStreaming.value) return
        val userMsg = AgentChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = prompt)
        val replyId = UUID.randomUUID().toString()
        val placeholderReply = AgentChatMessage(id = replyId, isUser = false, text = "")
        _agentMessages.update { it + userMsg + placeholderReply }
        _agentStreaming.value = true

        viewModelScope.launch {
            val ws = workspace.value
            val p = ws.profile
            val contextStr = """
                Preferred AI Coach Tone: ${_coachTone.value}
                Name: ${p.fullName}
                College: ${p.collegeName}, ${p.degree} ${p.branch} (${p.academicYear})
                Selected Career: ${p.selectedCareer.ifBlank { p.desiredRole }}
                Interests: ${p.interests.joinToString()}
                Career Readiness Score: ${ws.readiness.totalScore}/100 (Skills ${ws.readiness.skillsScore}, Projects ${ws.readiness.projectsScore}, Learning ${ws.readiness.learningScore}, Resume ${ws.readiness.resumeScore}, Interview ${ws.readiness.interviewScore})
                Skills (${ws.skills.size}): ${ws.skills.joinToString { "${it.name}:${it.proficiency}%" }}
                Roadmap Stages (${ws.roadmapStages.size}): ${ws.roadmapStages.joinToString { "${it.title}[${it.status}]" }}
                Projects (${ws.projects.size}): ${ws.projects.joinToString { "${it.title}[${it.status}]" }}
                Tracked Opportunities (${ws.applications.size}): ${ws.applications.joinToString { "${it.title}(${it.status})" }}
                Latest Resume Score: ${ws.resumes.firstOrNull()?.lastAiScore ?: "Not analyzed"}
                Interviews Completed: ${ws.interviews.size}
            """.trimIndent()

            try {
                aiService.streamCareerAgent(contextStr, prompt).collect { partial ->
                    _agentMessages.update { list ->
                        list.map { msg -> if (msg.id == replyId) msg.copy(text = partial) else msg }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Career Agent stream failed", e)
                _agentMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == replyId) {
                            msg.copy(text = "Unable to reach Gemini right now: ${e.localizedMessage ?: "Unknown error"}")
                        } else msg
                    }
                }
            } finally {
                _agentStreaming.value = false
            }
        }
    }

    private companion object {
        const val TAG = "CareerOsViewModel"
    }
}
