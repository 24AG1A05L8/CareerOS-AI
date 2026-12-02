package com.example.data.ai

import android.util.Log
import com.example.data.model.CareerRecommendation
import com.example.data.model.FlashcardItem
import com.example.data.model.InterviewTurnEvaluation
import com.example.data.model.MissingSkillDetail
import com.example.data.model.ProjectIdeaResult
import com.example.data.model.QuizQuestion
import com.example.data.model.ResumeAnalysisResult
import com.example.data.model.RoadmapStage
import com.example.data.model.RoadmapStatus
import com.example.data.model.RoadmapTask
import com.example.data.model.SkillGapAnalysisResult
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "CareerAiService"
private const val DEFAULT_MODEL = "gemini-3.8-flash"
private const val TIMEOUT_MS = 60_000L

class CareerAiService {

    private val textModel by lazy {
        Firebase.ai.generativeModel(modelName = DEFAULT_MODEL)
    }

    private fun structuredModel(schema: Schema) = Firebase.ai.generativeModel(
        modelName = DEFAULT_MODEL,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
        }
    )

    // 1. Streaming Central AI Career Agent & Tutor
    fun streamCareerAgent(
        systemContext: String,
        userPrompt: String
    ): Flow<String> = flow {
        val fullPrompt = """
            You are "CareerOS AI – Your Personal Career Agent", a friendly, realistic, expert career mentor for college students.
            Use the student's live workspace context below to give concrete, personalized, actionable advice.
            Never fabricate live job URLs or claim self-reported skills are verified.

            STUDENT CONTEXT:
            $systemContext

            USER REQUEST:
            $userPrompt
        """.trimIndent()

        val accumulated = StringBuilder()
        withTimeout(TIMEOUT_MS) {
            textModel.generateContentStream(fullPrompt).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI Agent returned an empty response.")
        }
    }

    // 2. Unary text helper for Tutor, ELI5, Code Explainer, Study Plan, Summarizer, Cover Letter, Project Mentor/Docs/Review
    suspend fun generateText(prompt: String): Result<String> {
        return try {
            val response = withTimeout(TIMEOUT_MS) {
                textModel.generateContent(prompt)
            }
            val text = response.text?.trim()
            if (text.isNullOrBlank()) {
                Result.failure(IllegalStateException("Gemini returned an empty response."))
            } else {
                Result.success(text)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini text call timed out", e)
            Result.failure(IllegalStateException("AI request timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini text generation failed", e)
            Result.failure(e)
        }
    }

    // 3. Structured Career Discovery Recommendations
    suspend fun discoverCareers(assessmentSummary: String): Result<List<CareerRecommendation>> {
        val careerObj = Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Career path title"),
                "matchScore" to Schema.integer("Compatibility score 0 to 100"),
                "description" to Schema.string("Concise 2-sentence overview"),
                "whyItMatches" to Schema.string("Why this matches the student's answers"),
                "technicalSkills" to Schema.array(Schema.string()),
                "softSkills" to Schema.array(Schema.string()),
                "beginnerPath" to Schema.string(),
                "intermediatePath" to Schema.string(),
                "advancedPath" to Schema.string(),
                "exampleRoles" to Schema.array(Schema.string()),
                "relevantProjects" to Schema.array(Schema.string()),
                "certifications" to Schema.array(Schema.string()),
                "prepTime" to Schema.string("Estimated preparation time"),
                "difficulty" to Schema.string("Learning difficulty"),
                "responsibilities" to Schema.string("Core day-to-day responsibilities"),
                "trendNote" to Schema.string("Measured career outlook note")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "recommendations" to Schema.array(careerObj)
            )
        )
        return try {
            val model = structuredModel(rootSchema)
            val response = withTimeout(TIMEOUT_MS) {
                model.generateContent(
                    """
                    Analyze this student's career discovery assessment and return 3 highly personalized career recommendations.
                    Keep all guidance grounded, practical, and tailored to college students / fresh graduates.
                    Assessment:
                    $assessmentSummary
                    """.trimIndent()
                )
            }
            val raw = response.text ?: throw IllegalStateException("Empty structured output")
            val arr = JSONObject(raw).getJSONArray("recommendations")
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CareerRecommendation(
                    title = o.optString("title", "Software Engineer"),
                    matchScore = o.optInt("matchScore", 80).coerceIn(0, 100),
                    description = o.optString("description"),
                    whyItMatches = o.optString("whyItMatches"),
                    technicalSkills = o.optJSONArray("technicalSkills").toStringList(),
                    softSkills = o.optJSONArray("softSkills").toStringList(),
                    beginnerPath = o.optString("beginnerPath"),
                    intermediatePath = o.optString("intermediatePath"),
                    advancedPath = o.optString("advancedPath"),
                    exampleRoles = o.optJSONArray("exampleRoles").toStringList(),
                    relevantProjects = o.optJSONArray("relevantProjects").toStringList(),
                    certifications = o.optJSONArray("certifications").toStringList(),
                    prepTime = o.optString("prepTime", "4-6 months"),
                    difficulty = o.optString("difficulty", "Medium-High"),
                    responsibilities = o.optString("responsibilities"),
                    trendNote = o.optString("trendNote")
                )
            }
            Result.success(list)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "discoverCareers timed out", e)
            Result.failure(IllegalStateException("Career discovery timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "discoverCareers failed", e)
            Result.failure(e)
        }
    }

    // 4. Structured Career Roadmap Generator
    suspend fun generateRoadmap(
        userId: String,
        targetCareer: String,
        studentContext: String
    ): Result<List<RoadmapStage>> {
        val stageSchema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Stage title e.g. Stage 1: Programming Fundamentals"),
                "description" to Schema.string(),
                "durationLabel" to Schema.string("e.g. Weeks 1-2"),
                "objectives" to Schema.array(Schema.string()),
                "requiredSkills" to Schema.array(Schema.string()),
                "topics" to Schema.array(Schema.string()),
                "resources" to Schema.array(Schema.string()),
                "projectSuggestion" to Schema.string(),
                "deadlineLabel" to Schema.string(),
                "tasks" to Schema.array(Schema.string())
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "stages" to Schema.array(stageSchema)
            )
        )
        return try {
            val model = structuredModel(rootSchema)
            val response = withTimeout(TIMEOUT_MS) {
                model.generateContent(
                    """
                    Create a comprehensive 8-stage personalized career roadmap for becoming a $targetCareer.
                    Tailor it to this student's current background:
                    $studentContext
                    Include practical tasks, resources, and a concrete project suggestion per stage.
                    """.trimIndent()
                )
            }
            val raw = response.text ?: throw IllegalStateException("Empty roadmap JSON")
            val arr = JSONObject(raw).getJSONArray("stages")
            val stages = (0 until arr.length()).mapIndexed { idx, i ->
                val o = arr.getJSONObject(i)
                val taskTitles = o.optJSONArray("tasks").toStringList()
                RoadmapStage(
                    id = "stage_${idx + 1}",
                    userId = userId,
                    orderIndex = idx + 1,
                    title = o.optString("title", "Stage ${idx + 1}"),
                    description = o.optString("description"),
                    durationLabel = o.optString("durationLabel", "2 Weeks"),
                    status = if (idx == 0) RoadmapStatus.IN_PROGRESS.name else RoadmapStatus.NOT_STARTED.name,
                    objectives = o.optJSONArray("objectives").toStringList(),
                    requiredSkills = o.optJSONArray("requiredSkills").toStringList(),
                    topics = o.optJSONArray("topics").toStringList(),
                    resources = o.optJSONArray("resources").toStringList(),
                    projectSuggestion = o.optString("projectSuggestion"),
                    deadlineLabel = o.optString("deadlineLabel", "Week ${(idx + 1) * 2}"),
                    tasks = taskTitles.mapIndexed { tIdx, tTitle ->
                        RoadmapTask(id = "s${idx + 1}_t${tIdx + 1}", title = tTitle, completed = false)
                    }
                )
            }
            Result.success(stages)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "generateRoadmap timed out", e)
            Result.failure(IllegalStateException("Roadmap generation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateRoadmap failed", e)
            Result.failure(e)
        }
    }

    // 5. Structured AI Quiz Generator
    suspend fun generateQuiz(topic: String, difficulty: String): Result<List<QuizQuestion>> {
        val qSchema = Schema.obj(
            properties = mapOf(
                "question" to Schema.string(),
                "options" to Schema.array(Schema.string()),
                "correctIndex" to Schema.integer("0-based index of correct option"),
                "explanation" to Schema.string()
            )
        )
        val rootSchema = Schema.obj(properties = mapOf("questions" to Schema.array(qSchema)))
        return try {
            val response = withTimeout(TIMEOUT_MS) {
                structuredModel(rootSchema).generateContent(
                    "Generate 5 multiple-choice questions on '$topic' at '$difficulty' level, each with exactly 4 options, correctIndex (0..3), and a clear explanation."
                )
            }
            val arr = JSONObject(response.text ?: "{}").getJSONArray("questions")
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val opts = o.optJSONArray("options").toStringList().take(4)
                QuizQuestion(
                    question = o.optString("question"),
                    options = if (opts.size >= 2) opts else listOf("Option A", "Option B", "Option C", "Option D"),
                    correctIndex = o.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                    explanation = o.optString("explanation")
                )
            }
            Result.success(list)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Quiz generation timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateQuiz failed", e)
            Result.failure(e)
        }
    }

    // 6. Structured AI Flashcards Generator
    suspend fun generateFlashcards(topic: String, difficulty: String): Result<List<FlashcardItem>> {
        val cardSchema = Schema.obj(
            properties = mapOf(
                "front" to Schema.string("Concise concept or question"),
                "back" to Schema.string("Clear explanation or answer"),
                "topicTag" to Schema.string()
            )
        )
        val rootSchema = Schema.obj(properties = mapOf("flashcards" to Schema.array(cardSchema)))
        return try {
            val response = withTimeout(TIMEOUT_MS) {
                structuredModel(rootSchema).generateContent(
                    "Create 6 high-yield study flashcards on '$topic' at '$difficulty' difficulty."
                )
            }
            val arr = JSONObject(response.text ?: "{}").getJSONArray("flashcards")
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                FlashcardItem(
                    front = o.optString("front"),
                    back = o.optString("back"),
                    topicTag = o.optString("topicTag", topic)
                )
            }
            Result.success(list)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Flashcard generation timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateFlashcards failed", e)
            Result.failure(e)
        }
    }

    // 7. Structured Skill Gap Analyzer
    suspend fun analyzeSkillGap(
        targetRole: String,
        currentSkillsSummary: String,
        optionalJobDescription: String
    ): Result<SkillGapAnalysisResult> {
        val missingObj = Schema.obj(
            properties = mapOf(
                "name" to Schema.string(),
                "priority" to Schema.string("HIGH, MEDIUM, or LOW"),
                "resourceTip" to Schema.string(),
                "practiceTask" to Schema.string(),
                "estimatedHours" to Schema.integer()
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "targetRole" to Schema.string(),
                "readinessPercent" to Schema.integer(),
                "strongSkills" to Schema.array(Schema.string()),
                "developingSkills" to Schema.array(Schema.string()),
                "missingSkills" to Schema.array(missingObj),
                "actionPlan" to Schema.array(Schema.string()),
                "suggestedProjects" to Schema.array(Schema.string()),
                "estimatedWeeks" to Schema.integer()
            )
        )
        return try {
            val response = withTimeout(TIMEOUT_MS) {
                structuredModel(rootSchema).generateContent(
                    """
                    Perform a rigorous skill gap analysis for target role: $targetRole.
                    Note: The student's proficiency levels are self-reported — do not claim they are independently verified.
                    Self-reported current skills:
                    $currentSkillsSummary
                    Optional Job Description:
                    ${optionalJobDescription.ifBlank { "None provided — use industry baseline expectations for $targetRole." }}
                    """.trimIndent()
                )
            }
            val o = JSONObject(response.text ?: "{}")
            val missingArr = o.optJSONArray("missingSkills") ?: JSONArray()
            val missing = (0 until missingArr.length()).map { i ->
                val m = missingArr.getJSONObject(i)
                MissingSkillDetail(
                    name = m.optString("name"),
                    priority = m.optString("priority", "HIGH"),
                    resourceTip = m.optString("resourceTip"),
                    practiceTask = m.optString("practiceTask"),
                    estimatedHours = m.optInt("estimatedHours", 12).coerceIn(1, 200)
                )
            }
            Result.success(
                SkillGapAnalysisResult(
                    targetRole = o.optString("targetRole", targetRole),
                    readinessPercent = o.optInt("readinessPercent", 60).coerceIn(0, 100),
                    strongSkills = o.optJSONArray("strongSkills").toStringList(),
                    developingSkills = o.optJSONArray("developingSkills").toStringList(),
                    missingSkills = missing,
                    actionPlan = o.optJSONArray("actionPlan").toStringList(),
                    suggestedProjects = o.optJSONArray("suggestedProjects").toStringList(),
                    estimatedWeeks = o.optInt("estimatedWeeks", 8).coerceIn(1, 52)
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Skill gap analysis timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "analyzeSkillGap failed", e)
            Result.failure(e)
        }
    }

    // 8. Structured AI Project Idea Generator
    suspend fun generateProjectIdea(
        careerGoal: String,
        skillLevel: String,
        techPreferences: String
    ): Result<ProjectIdeaResult> {
        val schema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(),
                "problemStatement" to Schema.string(),
                "proposedSolution" to Schema.string(),
                "features" to Schema.array(Schema.string()),
                "techStack" to Schema.array(Schema.string()),
                "phases" to Schema.array(Schema.string()),
                "databaseSuggestion" to Schema.string(),
                "expectedOutcome" to Schema.string()
            )
        )
        return try {
            val response = withTimeout(TIMEOUT_MS) {
                structuredModel(schema).generateContent(
                    "Generate 1 standout real-world portfolio project idea for career goal '$careerGoal', skill level '$skillLevel', preferred stack '$techPreferences'."
                )
            }
            val o = JSONObject(response.text ?: "{}")
            Result.success(
                ProjectIdeaResult(
                    title = o.optString("title", "Smart Career Project"),
                    problemStatement = o.optString("problemStatement"),
                    proposedSolution = o.optString("proposedSolution"),
                    features = o.optJSONArray("features").toStringList(),
                    techStack = o.optJSONArray("techStack").toStringList(),
                    phases = o.optJSONArray("phases").toStringList(),
                    databaseSuggestion = o.optString("databaseSuggestion"),
                    expectedOutcome = o.optString("expectedOutcome")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Project idea generation timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateProjectIdea failed", e)
            Result.failure(e)
        }
    }

    // 9. Multimodal Resume Analyzer (supports PDF bytes or plain text + optional JD)
    suspend fun analyzeResume(
        resumeText: String,
        jobDescription: String,
        pdfBytes: ByteArray? = null
    ): Result<ResumeAnalysisResult> {
        val schema = Schema.obj(
            properties = mapOf(
                "overallScore" to Schema.integer(),
                "formattingScore" to Schema.integer(),
                "clarityScore" to Schema.integer(),
                "keywordMatchScore" to Schema.integer(),
                "projectImpactScore" to Schema.integer(),
                "missingKeywords" to Schema.array(Schema.string()),
                "missingSections" to Schema.array(Schema.string()),
                "suggestedSkills" to Schema.array(Schema.string()),
                "bulletUpgrades" to Schema.array(Schema.string()),
                "atsFormattingTips" to Schema.array(Schema.string()),
                "summaryFeedback" to Schema.string()
            )
        )
        return try {
            val model = structuredModel(schema)
            val promptText = """
                Analyze this student resume thoroughly.
                ${if (jobDescription.isNotBlank()) "Compare it carefully against this target Job Description:\n$jobDescription" else "Evaluate against general early-career tech ATS best practices."}
                Provide an explainable breakdown score (0-100) across formatting, clarity, keyword match, and project impact, plus concrete stronger bullet point rewrites.
                Do NOT claim to guarantee ATS acceptance or employment.
                ${if (resumeText.isNotBlank()) "\nRESUME TEXT:\n$resumeText" else ""}
            """.trimIndent()

            val response = withTimeout(TIMEOUT_MS) {
                if (pdfBytes != null && pdfBytes.isNotEmpty()) {
                    model.generateContent(
                        content {
                            inlineData(pdfBytes, "application/pdf")
                            text(promptText)
                        }
                    )
                } else {
                    model.generateContent(promptText)
                }
            }
            val o = JSONObject(response.text ?: "{}")
            Result.success(
                ResumeAnalysisResult(
                    overallScore = o.optInt("overallScore", 70).coerceIn(0, 100),
                    formattingScore = o.optInt("formattingScore", 70).coerceIn(0, 100),
                    clarityScore = o.optInt("clarityScore", 70).coerceIn(0, 100),
                    keywordMatchScore = o.optInt("keywordMatchScore", 65).coerceIn(0, 100),
                    projectImpactScore = o.optInt("projectImpactScore", 72).coerceIn(0, 100),
                    missingKeywords = o.optJSONArray("missingKeywords").toStringList(),
                    missingSections = o.optJSONArray("missingSections").toStringList(),
                    suggestedSkills = o.optJSONArray("suggestedSkills").toStringList(),
                    bulletUpgrades = o.optJSONArray("bulletUpgrades").toStringList(),
                    atsFormattingTips = o.optJSONArray("atsFormattingTips").toStringList(),
                    summaryFeedback = o.optString("summaryFeedback")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Resume analysis timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "analyzeResume failed", e)
            Result.failure(e)
        }
    }

    // 10. Interactive AI Mock Interview Evaluator (1 question at a time)
    suspend fun evaluateInterviewAnswer(
        targetRole: String,
        category: String,
        difficulty: String,
        currentQuestion: String,
        studentAnswer: String,
        questionNumber: Int,
        totalQuestions: Int
    ): Result<InterviewTurnEvaluation> {
        val schema = Schema.obj(
            properties = mapOf(
                "strengths" to Schema.string(),
                "weaknesses" to Schema.string(),
                "improvedAnswer" to Schema.string(),
                "nextQuestion" to Schema.string(nullable = true),
                "communicationScore" to Schema.integer(),
                "technicalScore" to Schema.integer(),
                "relevanceScore" to Schema.integer(),
                "structureScore" to Schema.integer(),
                "observableNotes" to Schema.string("Clarity/structure indicators based strictly on observable text features; do NOT claim to measure true confidence or personality."),
                "practiceTopics" to Schema.array(Schema.string())
            ),
            optionalProperties = listOf("nextQuestion")
        )
        return try {
            val needNext = questionNumber < totalQuestions
            val response = withTimeout(TIMEOUT_MS) {
                structuredModel(schema).generateContent(
                    """
                    You are conducting a $difficulty $category mock interview for a $targetRole candidate.
                    Question $questionNumber of $totalQuestions: "$currentQuestion"
                    Candidate Answer: "$studentAnswer"

                    Evaluate the answer transparently on Communication, Technical Accuracy, Relevance, and Answer Structure (0-100).
                    Provide specific strengths, weaknesses, an improved sample answer, and practice topics.
                    In observableNotes, mention only observable response features (e.g. directness, concrete examples, missing metrics) and do NOT claim to measure personality or inner confidence.
                    ${if (needNext) "Generate the next interview question (#${questionNumber + 1}) in nextQuestion." else "This was the final question; set nextQuestion to null."}
                    """.trimIndent()
                )
            }
            val o = JSONObject(response.text ?: "{}")
            val nextQ = if (needNext && !o.isNull("nextQuestion")) {
                o.optString("nextQuestion").takeIf { it.isNotBlank() }
            } else {
                null
            }
            Result.success(
                InterviewTurnEvaluation(
                    strengths = o.optString("strengths"),
                    weaknesses = o.optString("weaknesses"),
                    improvedAnswer = o.optString("improvedAnswer"),
                    nextQuestion = nextQ,
                    communicationScore = o.optInt("communicationScore", 75).coerceIn(0, 100),
                    technicalScore = o.optInt("technicalScore", 75).coerceIn(0, 100),
                    relevanceScore = o.optInt("relevanceScore", 75).coerceIn(0, 100),
                    structureScore = o.optInt("structureScore", 75).coerceIn(0, 100),
                    observableNotes = o.optString("observableNotes"),
                    practiceTopics = o.optJSONArray("practiceTopics").toStringList()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Interview evaluation timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "evaluateInterviewAnswer failed", e)
            Result.failure(e)
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            optString(idx).takeIf { it.isNotBlank() }
        }
    }
}
