package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.demo.CompetitionDemoData
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.InterviewSessionRecord
import com.example.data.model.LearningActivityItem
import com.example.data.model.OpportunityApplication
import com.example.data.model.ResumeProfile
import com.example.data.model.RoadmapStage
import com.example.data.model.StudentProject
import com.example.data.model.UserProfile
import com.example.data.model.UserSkill
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CareerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.GET, path, userId) }
        )
    }

    fun observeRoadmapStages(userId: String): Flow<List<RoadmapStage>> = flow {
        val path = "users/$userId/roadmapStages"
        emitAll(
            userDoc(userId).collection("roadmapStages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoadmapStage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeSkills(userId: String): Flow<List<UserSkill>> = flow {
        val path = "users/$userId/skills"
        emitAll(
            userDoc(userId).collection("skills")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserSkill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.proficiency }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeProjects(userId: String): Flow<List<StudentProject>> = flow {
        val path = "users/$userId/projects"
        emitAll(
            userDoc(userId).collection("projects")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeApplications(userId: String): Flow<List<OpportunityApplication>> = flow {
        val path = "users/$userId/applications"
        emitAll(
            userDoc(userId).collection("applications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(OpportunityApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeResumes(userId: String): Flow<List<ResumeProfile>> = flow {
        val path = "users/$userId/resumes"
        emitAll(
            userDoc(userId).collection("resumes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ResumeProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeInterviews(userId: String): Flow<List<InterviewSessionRecord>> = flow {
        val path = "users/$userId/interviews"
        emitAll(
            userDoc(userId).collection("interviews")
                .snapshots()
                .map { snap ->
                    snap.toObjects(InterviewSessionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeLearningItems(userId: String): Flow<List<LearningActivityItem>> = flow {
        val path = "users/$userId/learningItems"
        emitAll(
            userDoc(userId).collection("learningItems")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LearningActivityItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }

    private fun handleStreamError(
        error: Throwable,
        op: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val ref = userDoc(activeUid)
            val snap = ref.get().await()
            val safeName = profile.fullName.trim().ifBlank { "CareerOS Student" }.take(120)
            val safeRole = if (profile.profileRole == "MENTOR") "MENTOR" else "STUDENT"
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to activeUid,
                    "fullName" to safeName,
                    "email" to profile.email.take(160),
                    "profileRole" to safeRole,
                    "collegeName" to profile.collegeName.take(160),
                    "degree" to profile.degree.take(120),
                    "branch" to profile.branch.take(120),
                    "academicYear" to profile.academicYear.take(40),
                    "graduationYear" to profile.graduationYear.take(20),
                    "location" to profile.location.take(120),
                    "interests" to profile.interests.take(20),
                    "desiredRole" to profile.desiredRole.take(120),
                    "dreamCompanies" to profile.dreamCompanies.take(300),
                    "preferredIndustries" to profile.preferredIndustries.take(240),
                    "postGradGoal" to profile.postGradGoal.take(80),
                    "targetSalary" to profile.targetSalary.take(80),
                    "dailyLearningMinutes" to profile.dailyLearningMinutes.coerceIn(5, 720),
                    "learningStyle" to profile.learningStyle.take(80),
                    "experienceLevel" to profile.experienceLevel.take(60),
                    "learningGoals" to profile.learningGoals.take(500),
                    "selectedCareer" to profile.selectedCareer.take(120),
                    "onboardingDone" to profile.onboardingDone,
                    "streakDays" to profile.streakDays.coerceIn(0, 3650),
                    "learningHours" to profile.learningHours.coerceIn(0, 50000),
                    "publicPortfolioSlug" to profile.publicPortfolioSlug.take(80),
                    "portfolioBio" to profile.portfolioBio.take(600),
                    "githubUrl" to profile.githubUrl.take(240),
                    "linkedinUrl" to profile.linkedinUrl.take(240),
                    "showEmailPublic" to profile.showEmailPublic,
                    "dailyChallengeTitle" to profile.dailyChallengeTitle.take(240),
                    "dailyChallengeCompleted" to profile.dailyChallengeCompleted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val updates = mapOf(
                    "fullName" to safeName,
                    "email" to profile.email.take(160),
                    "profileRole" to safeRole,
                    "collegeName" to profile.collegeName.take(160),
                    "degree" to profile.degree.take(120),
                    "branch" to profile.branch.take(120),
                    "academicYear" to profile.academicYear.take(40),
                    "graduationYear" to profile.graduationYear.take(20),
                    "location" to profile.location.take(120),
                    "interests" to profile.interests.take(20),
                    "desiredRole" to profile.desiredRole.take(120),
                    "dreamCompanies" to profile.dreamCompanies.take(300),
                    "preferredIndustries" to profile.preferredIndustries.take(240),
                    "postGradGoal" to profile.postGradGoal.take(80),
                    "targetSalary" to profile.targetSalary.take(80),
                    "dailyLearningMinutes" to profile.dailyLearningMinutes.coerceIn(5, 720),
                    "learningStyle" to profile.learningStyle.take(80),
                    "experienceLevel" to profile.experienceLevel.take(60),
                    "learningGoals" to profile.learningGoals.take(500),
                    "selectedCareer" to profile.selectedCareer.take(120),
                    "onboardingDone" to profile.onboardingDone,
                    "streakDays" to profile.streakDays.coerceIn(0, 3650),
                    "learningHours" to profile.learningHours.coerceIn(0, 50000),
                    "publicPortfolioSlug" to profile.publicPortfolioSlug.take(80),
                    "portfolioBio" to profile.portfolioBio.take(600),
                    "githubUrl" to profile.githubUrl.take(240),
                    "linkedinUrl" to profile.linkedinUrl.take(240),
                    "showEmailPublic" to profile.showEmailPublic,
                    "dailyChallengeTitle" to profile.dailyChallengeTitle.take(240),
                    "dailyChallengeCompleted" to profile.dailyChallengeCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun replaceRoadmapStages(stages: List<RoadmapStage>): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/roadmapStages"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("roadmapStages")
            val existing = col.get().await()
            val batch = db.batch()
            existing.documents.forEach { batch.delete(it.reference) }
            stages.take(50).forEachIndexed { idx, stage ->
                val docId = stage.id.takeIf { it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) } ?: "stage_${idx + 1}"
                val docRef = col.document(docId)
                val taskMaps = stage.tasks.take(40).map { t ->
                    mapOf("id" to t.id, "title" to t.title, "completed" to t.completed)
                }
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to activeUid,
                        "orderIndex" to stage.orderIndex.coerceIn(0, 50),
                        "title" to stage.title.ifBlank { "Stage ${idx + 1}" }.take(160),
                        "description" to stage.description.take(1500),
                        "durationLabel" to stage.durationLabel.take(60),
                        "status" to stage.status,
                        "objectives" to stage.objectives.take(20),
                        "requiredSkills" to stage.requiredSkills.take(30),
                        "topics" to stage.topics.take(30),
                        "resources" to stage.resources.take(20),
                        "projectSuggestion" to stage.projectSuggestion.take(500),
                        "deadlineLabel" to stage.deadlineLabel.take(60),
                        "tasks" to taskMaps,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoadmapStage(stage: RoadmapStage): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/roadmapStages/${stage.id}"
        return try {
            val activeUid = requireUserId()
            require(stage.id.isNotBlank()) { "Stage ID required" }
            val ref = userDoc(activeUid).collection("roadmapStages").document(stage.id)
            val taskMaps = stage.tasks.take(40).map { t ->
                mapOf("id" to t.id, "title" to t.title, "completed" to t.completed)
            }
            ref.update(
                mapOf(
                    "title" to stage.title.ifBlank { "Stage" }.take(160),
                    "status" to stage.status,
                    "deadlineLabel" to stage.deadlineLabel.take(60),
                    "tasks" to taskMaps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertSkill(skill: UserSkill): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/skills"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("skills")
            if (skill.id.isBlank()) {
                val docRef = col.document()
                docRef.set(
                    mapOf(
                        "userId" to activeUid,
                        "name" to skill.name.trim().ifBlank { "Skill" }.take(80),
                        "category" to skill.category.ifBlank { "General" }.take(60),
                        "proficiency" to skill.proficiency.coerceIn(0, 100),
                        "targetLevel" to skill.targetLevel.coerceIn(0, 100),
                        "priority" to skill.priority,
                        "selfReported" to skill.selfReported,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = col.document(skill.id)
                val exists = docRef.get().await().exists()
                if (exists) {
                    docRef.update(
                        mapOf(
                            "name" to skill.name.trim().ifBlank { "Skill" }.take(80),
                            "category" to skill.category.ifBlank { "General" }.take(60),
                            "proficiency" to skill.proficiency.coerceIn(0, 100),
                            "targetLevel" to skill.targetLevel.coerceIn(0, 100),
                            "priority" to skill.priority,
                            "selfReported" to skill.selfReported,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to activeUid,
                            "name" to skill.name.trim().ifBlank { "Skill" }.take(80),
                            "category" to skill.category.ifBlank { "General" }.take(60),
                            "proficiency" to skill.proficiency.coerceIn(0, 100),
                            "targetLevel" to skill.targetLevel.coerceIn(0, 100),
                            "priority" to skill.priority,
                            "selfReported" to skill.selfReported,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSkill(skillId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/skills/$skillId"
        return try {
            val activeUid = requireUserId()
            require(skillId.isNotBlank())
            userDoc(activeUid).collection("skills").document(skillId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProject(project: StudentProject): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/projects"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("projects")
            val docRef = if (project.id.isBlank()) col.document() else col.document(project.id)
            val exists = if (project.id.isBlank()) false else docRef.get().await().exists()
            val fields = mapOf(
                "title" to project.title.trim().ifBlank { "Untitled Project" }.take(140),
                "category" to project.category.ifBlank { "Other" }.take(60),
                "description" to project.description.take(3000),
                "problemStatement" to project.problemStatement.take(2000),
                "techStack" to project.techStack.take(25),
                "githubUrl" to project.githubUrl.take(300),
                "liveUrl" to project.liveUrl.take(300),
                "status" to project.status,
                "completionDate" to project.completionDate.take(40),
                "aiDocumentation" to project.aiDocumentation.take(15000),
                "aiReviewFeedback" to project.aiReviewFeedback.take(10000),
                "imageUri" to project.imageUri.take(500),
                "publicVisible" to project.publicVisible,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(fields).await()
            } else {
                docRef.set(
                    fields + mapOf(
                        "userId" to activeUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val activeUid = requireUserId()
            require(projectId.isNotBlank())
            userDoc(activeUid).collection("projects").document(projectId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertApplication(app: OpportunityApplication): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/applications"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("applications")
            val docId = app.id.ifBlank { app.opportunityId.ifBlank { col.document().id } }
            val docRef = col.document(docId)
            val exists = docRef.get().await().exists()
            val fields = mapOf(
                "opportunityId" to app.opportunityId.ifBlank { docId }.take(120),
                "title" to app.title.ifBlank { "Opportunity" }.take(160),
                "organization" to app.organization.ifBlank { "Organization" }.take(120),
                "category" to app.category.ifBlank { "Internships" }.take(60),
                "location" to app.location.take(120),
                "remote" to app.remote,
                "paid" to app.paid,
                "deadline" to app.deadline.take(60),
                "sourceLabel" to app.sourceLabel.take(120),
                "demoSample" to app.demoSample,
                "status" to app.status,
                "skillsRequired" to app.skillsRequired.take(25),
                "eligibility" to app.eligibility.take(240),
                "notes" to app.notes.take(2000),
                "coverLetterDraft" to app.coverLetterDraft.take(10000),
                "matchScore" to app.matchScore.coerceIn(0, 100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(fields).await()
            } else {
                docRef.set(
                    fields + mapOf(
                        "userId" to activeUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(appId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/applications/$appId"
        return try {
            val activeUid = requireUserId()
            require(appId.isNotBlank())
            userDoc(activeUid).collection("applications").document(appId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertResume(resume: ResumeProfile): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/resumes"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("resumes")
            val docRef = if (resume.id.isBlank()) col.document() else col.document(resume.id)
            val exists = if (resume.id.isBlank()) false else docRef.get().await().exists()
            val fields = mapOf(
                "versionName" to resume.versionName.trim().ifBlank { "Resume v1" }.take(100),
                "templateStyle" to resume.templateStyle,
                "fullName" to resume.fullName.trim().ifBlank { "Student" }.take(120),
                "headline" to resume.headline.take(160),
                "email" to resume.email.take(160),
                "phone" to resume.phone.take(40),
                "location" to resume.location.take(120),
                "careerObjective" to resume.careerObjective.take(2000),
                "educationSummary" to resume.educationSummary.take(3000),
                "technicalSkills" to resume.technicalSkills.take(40),
                "projectsSummary" to resume.projectsSummary.take(5000),
                "experienceSummary" to resume.experienceSummary.take(5000),
                "certificationsSummary" to resume.certificationsSummary.take(3000),
                "achievementsSummary" to resume.achievementsSummary.take(3000),
                "positionsSummary" to resume.positionsSummary.take(3000),
                "lastAiScore" to resume.lastAiScore.coerceIn(0, 100),
                "lastAiFeedback" to resume.lastAiFeedback.take(12000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(fields).await()
            } else {
                docRef.set(
                    fields + mapOf(
                        "userId" to activeUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteResume(resumeId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/resumes/$resumeId"
        return try {
            val activeUid = requireUserId()
            require(resumeId.isNotBlank())
            userDoc(activeUid).collection("resumes").document(resumeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveInterviewRecord(record: InterviewSessionRecord): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/interviews"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("interviews")
            val docRef = if (record.id.isBlank()) col.document() else col.document(record.id)
            docRef.set(
                mapOf(
                    "userId" to activeUid,
                    "targetRole" to record.targetRole.ifBlank { "Software Engineer" }.take(120),
                    "category" to record.category.ifBlank { "Technical" }.take(60),
                    "difficulty" to record.difficulty,
                    "experienceLevel" to record.experienceLevel.take(60),
                    "questionsCount" to record.questionsCount.coerceIn(1, 30),
                    "communicationScore" to record.communicationScore.coerceIn(0, 100),
                    "technicalScore" to record.technicalScore.coerceIn(0, 100),
                    "relevanceScore" to record.relevanceScore.coerceIn(0, 100),
                    "structureScore" to record.structureScore.coerceIn(0, 100),
                    "overallFeedback" to record.overallFeedback.take(8000),
                    "practiceTopics" to record.practiceTopics.take(20),
                    "transcriptSummary" to record.transcriptSummary.take(15000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLearningItem(item: LearningActivityItem): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/learningItems"
        return try {
            val activeUid = requireUserId()
            val col = userDoc(activeUid).collection("learningItems")
            val docRef = if (item.id.isBlank()) col.document() else col.document(item.id)
            docRef.set(
                mapOf(
                    "userId" to activeUid,
                    "title" to item.title.ifBlank { "Learning Note" }.take(160),
                    "category" to item.category.ifBlank { "Programming" }.take(60),
                    "itemType" to item.itemType,
                    "content" to item.content.take(15000),
                    "scorePercent" to item.scorePercent.coerceIn(0, 100),
                    "completed" to item.completed,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedCompetitionDemoData(): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val authUser = auth.currentUser
            val demoProfile = CompetitionDemoData.demoProfile(activeUid).copy(
                fullName = authUser?.displayName?.takeIf { it.isNotBlank() } ?: "Aarav Sharma (Demo)",
                email = authUser?.email ?: "demo@careeros.edu"
            )
            saveUserProfile(demoProfile).getOrThrow()
            replaceRoadmapStages(CompetitionDemoData.demoRoadmapStages(activeUid)).getOrThrow()
            CompetitionDemoData.demoSkills(activeUid).forEach { upsertSkill(it).getOrThrow() }
            CompetitionDemoData.demoProjects(activeUid).forEach { upsertProject(it).getOrThrow() }
            CompetitionDemoData.demoApplications(activeUid).forEach { upsertApplication(it).getOrThrow() }
            CompetitionDemoData.demoResumes(activeUid).forEach { upsertResume(it).getOrThrow() }
            CompetitionDemoData.demoInterviews(activeUid).forEach { saveInterviewRecord(it).getOrThrow() }
            CompetitionDemoData.demoLearningItems(activeUid).forEach { saveLearningItem(it).getOrThrow() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
