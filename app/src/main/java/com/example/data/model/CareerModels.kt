package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ProfileRole(val label: String) {
    STUDENT("Student"),
    MENTOR("Mentor")
}

enum class DemoViewRole(val label: String) {
    STUDENT("Student View"),
    MENTOR("Mentor View"),
    ADMIN("Admin Analytics")
}

enum class RoadmapStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    PAUSED("Paused");

    companion object {
        fun fromRaw(raw: String): RoadmapStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_STARTED
    }
}

enum class SkillPriority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromRaw(raw: String): SkillPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ProjectStatus(val label: String) {
    PLANNING("Planning"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String): ProjectStatus =
            entries.firstOrNull { it.name == raw } ?: PLANNING
    }
}

enum class ApplicationStatus(val label: String) {
    SAVED("Saved"),
    PLANNING("Planning to Apply"),
    APPLIED("Applied"),
    ASSESSMENT("Assessment"),
    INTERVIEW("Interview"),
    SELECTED("Selected"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String): ApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: SAVED
    }
}

enum class ResumeTemplateStyle(val label: String) {
    MODERN("Modern Gradient"),
    MINIMAL("Linear Minimal"),
    TECH("Tech Grid");

    companion object {
        fun fromRaw(raw: String): ResumeTemplateStyle =
            entries.firstOrNull { it.name == raw } ?: MODERN
    }
}

enum class DifficultyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromRaw(raw: String): DifficultyLevel =
            entries.firstOrNull { it.name == raw } ?: INTERMEDIATE
    }
}

enum class LearningItemType(val label: String) {
    BOOKMARK("Bookmark"),
    STUDY_PLAN("Study Plan"),
    QUIZ_RESULT("Quiz Result"),
    FLASHCARD_SET("Flashcard Set"),
    SUMMARY("Summary");

    companion object {
        fun fromRaw(raw: String): LearningItemType =
            entries.firstOrNull { it.name == raw } ?: BOOKMARK
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val profileRole: String = ProfileRole.STUDENT.name,
    val collegeName: String = "",
    val degree: String = "",
    val branch: String = "",
    val academicYear: String = "",
    val graduationYear: String = "",
    val location: String = "",
    val interests: List<String> = emptyList(),
    val desiredRole: String = "",
    val dreamCompanies: String = "",
    val preferredIndustries: String = "",
    val postGradGoal: String = "Employment",
    val targetSalary: String = "",
    val dailyLearningMinutes: Int = 60,
    val learningStyle: String = "Hands-on Projects",
    val experienceLevel: String = "Beginner",
    val learningGoals: String = "",
    val selectedCareer: String = "",
    val onboardingDone: Boolean = false,
    val streakDays: Int = 1,
    val learningHours: Int = 0,
    val publicPortfolioSlug: String = "",
    val portfolioBio: String = "",
    val githubUrl: String = "",
    val linkedinUrl: String = "",
    val showEmailPublic: Boolean = false,
    val dailyChallengeTitle: String = "Complete 1 technical practice task today",
    val dailyChallengeCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoadmapTask(
    val id: String = "",
    val title: String = "",
    val completed: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class RoadmapStage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderIndex: Int = 0,
    val title: String = "",
    val description: String = "",
    val durationLabel: String = "",
    val status: String = RoadmapStatus.NOT_STARTED.name,
    val objectives: List<String> = emptyList(),
    val requiredSkills: List<String> = emptyList(),
    val topics: List<String> = emptyList(),
    val resources: List<String> = emptyList(),
    val projectSuggestion: String = "",
    val deadlineLabel: String = "",
    val tasks: List<RoadmapTask> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserSkill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Programming",
    val proficiency: Int = 50,
    val targetLevel: Int = 85,
    val priority: String = SkillPriority.MEDIUM.name,
    val selfReported: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Web Development",
    val description: String = "",
    val problemStatement: String = "",
    val techStack: List<String> = emptyList(),
    val githubUrl: String = "",
    val liveUrl: String = "",
    val status: String = ProjectStatus.IN_PROGRESS.name,
    val completionDate: String = "",
    val aiDocumentation: String = "",
    val aiReviewFeedback: String = "",
    val imageUri: String = "",
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OpportunityApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val opportunityId: String = "",
    val title: String = "",
    val organization: String = "",
    val category: String = "Internships",
    val location: String = "Remote",
    val remote: Boolean = true,
    val paid: Boolean = true,
    val deadline: String = "",
    val sourceLabel: String = "Sample Opportunity Catalog (Demo Data)",
    val demoSample: Boolean = true,
    val status: String = ApplicationStatus.SAVED.name,
    val skillsRequired: List<String> = emptyList(),
    val eligibility: String = "",
    val notes: String = "",
    val coverLetterDraft: String = "",
    val matchScore: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResumeProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val versionName: String = "Primary Resume v1",
    val templateStyle: String = ResumeTemplateStyle.MODERN.name,
    val fullName: String = "",
    val headline: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val careerObjective: String = "",
    val educationSummary: String = "",
    val technicalSkills: List<String> = emptyList(),
    val projectsSummary: String = "",
    val experienceSummary: String = "",
    val certificationsSummary: String = "",
    val achievementsSummary: String = "",
    val positionsSummary: String = "",
    val lastAiScore: Int = 0,
    val lastAiFeedback: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InterviewSessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetRole: String = "",
    val category: String = "Technical",
    val difficulty: String = DifficultyLevel.INTERMEDIATE.name,
    val experienceLevel: String = "Entry Level",
    val questionsCount: Int = 5,
    val communicationScore: Int = 0,
    val technicalScore: Int = 0,
    val relevanceScore: Int = 0,
    val structureScore: Int = 0,
    val overallFeedback: String = "",
    val practiceTopics: List<String> = emptyList(),
    val transcriptSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningActivityItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Programming",
    val itemType: String = LearningItemType.BOOKMARK.name,
    val content: String = "",
    val scorePercent: Int = 0,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Domain / AI Output Models (Non-Firestore)

data class CareerRecommendation(
    val title: String,
    val matchScore: Int,
    val description: String,
    val whyItMatches: String,
    val technicalSkills: List<String>,
    val softSkills: List<String>,
    val beginnerPath: String,
    val intermediatePath: String,
    val advancedPath: String,
    val exampleRoles: List<String>,
    val relevantProjects: List<String>,
    val certifications: List<String>,
    val prepTime: String,
    val difficulty: String,
    val responsibilities: String,
    val trendNote: String
)

data class SkillGapAnalysisResult(
    val targetRole: String,
    val readinessPercent: Int,
    val strongSkills: List<String>,
    val developingSkills: List<String>,
    val missingSkills: List<MissingSkillDetail>,
    val actionPlan: List<String>,
    val suggestedProjects: List<String>,
    val estimatedWeeks: Int
)

data class MissingSkillDetail(
    val name: String,
    val priority: String,
    val resourceTip: String,
    val practiceTask: String,
    val estimatedHours: Int
)

data class ProjectIdeaResult(
    val title: String,
    val problemStatement: String,
    val proposedSolution: String,
    val features: List<String>,
    val techStack: List<String>,
    val phases: List<String>,
    val databaseSuggestion: String,
    val expectedOutcome: String
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class FlashcardItem(
    val front: String,
    val back: String,
    val topicTag: String
)

data class ResumeAnalysisResult(
    val overallScore: Int,
    val formattingScore: Int,
    val clarityScore: Int,
    val keywordMatchScore: Int,
    val projectImpactScore: Int,
    val missingKeywords: List<String>,
    val missingSections: List<String>,
    val suggestedSkills: List<String>,
    val bulletUpgrades: List<String>,
    val atsFormattingTips: List<String>,
    val summaryFeedback: String
)

data class InterviewTurnEvaluation(
    val strengths: String,
    val weaknesses: String,
    val improvedAnswer: String,
    val nextQuestion: String?,
    val communicationScore: Int,
    val technicalScore: Int,
    val relevanceScore: Int,
    val structureScore: Int,
    val observableNotes: String,
    val practiceTopics: List<String>
)

data class CatalogOpportunity(
    val id: String,
    val title: String,
    val organization: String,
    val category: String,
    val description: String,
    val skillsRequired: List<String>,
    val eligibility: String,
    val location: String,
    val remote: Boolean,
    val paid: Boolean,
    val experienceLevel: String,
    val deadline: String,
    val sourceLabel: String,
    val verifiedDate: String,
    val demoSample: Boolean = true
)

data class CareerReadinessBreakdown(
    val totalScore: Int,
    val skillsScore: Int,
    val projectsScore: Int,
    val learningScore: Int,
    val resumeScore: Int,
    val interviewScore: Int
)

data class AgentChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)
