package com.example.data.demo

import com.example.data.model.ApplicationStatus
import com.example.data.model.CareerReadinessBreakdown
import com.example.data.model.CareerRecommendation
import com.example.data.model.CatalogOpportunity
import com.example.data.model.DifficultyLevel
import com.example.data.model.InterviewSessionRecord
import com.example.data.model.LearningActivityItem
import com.example.data.model.LearningItemType
import com.example.data.model.OpportunityApplication
import com.example.data.model.ProfileRole
import com.example.data.model.ProjectStatus
import com.example.data.model.ResumeProfile
import com.example.data.model.ResumeTemplateStyle
import com.example.data.model.RoadmapStage
import com.example.data.model.RoadmapStatus
import com.example.data.model.RoadmapTask
import com.example.data.model.SkillPriority
import com.example.data.model.StudentProject
import com.example.data.model.UserProfile
import com.example.data.model.UserSkill

object CompetitionDemoData {

    fun demoProfile(userId: String = "demo_student_01"): UserProfile = UserProfile(
        id = userId,
        userId = userId,
        fullName = "Aarav Sharma (Demo)",
        email = "aarav.sharma.demo@careeros.edu",
        profileRole = ProfileRole.STUDENT.name,
        collegeName = "National Institute of Technology, Bengaluru",
        degree = "B.Tech",
        branch = "Computer Science & Engineering",
        academicYear = "3rd Year",
        graduationYear = "2027",
        location = "Bengaluru, India",
        interests = listOf(
            "Artificial Intelligence",
            "Software Development",
            "Cloud Computing",
            "Data Science"
        ),
        desiredRole = "AI & Full Stack Engineer",
        dreamCompanies = "DeepMind, Stripe, Atlassian, Vercel",
        preferredIndustries = "Developer Tools, Applied AI, FinTech",
        postGradGoal = "Employment",
        targetSalary = "18–26 LPA (Demo Target)",
        dailyLearningMinutes = 90,
        learningStyle = "Hands-on Projects & Interactive Quizzes",
        experienceLevel = "Intermediate",
        learningGoals = "Build 3 production-grade AI + cloud projects and crack Tier-1 summer internships.",
        selectedCareer = "AI Engineer",
        onboardingDone = true,
        streakDays = 14,
        learningHours = 68,
        publicPortfolioSlug = "aarav-sharma-ai",
        portfolioBio = "3rd-year CS undergraduate building multimodal AI workflows, RAG pipelines, and mobile/cloud developer tools. (Sample Demo Portfolio)",
        githubUrl = "https://github.com/demo-aarav-sharma",
        linkedinUrl = "https://linkedin.com/in/demo-aarav-sharma",
        showEmailPublic = true,
        dailyChallengeTitle = "Implement cosine similarity vector search in Python and benchmark latency on 1,000 embeddings",
        dailyChallengeCompleted = false
    )

    fun demoRoadmapStages(userId: String = "demo_student_01"): List<RoadmapStage> = listOf(
        RoadmapStage(
            id = "stage_1",
            userId = userId,
            orderIndex = 1,
            title = "Stage 1: Programming & CS Fundamentals",
            description = "Master clean code, asymptotic complexity, and core data structures.",
            durationLabel = "Weeks 1–2",
            status = RoadmapStatus.COMPLETED.name,
            objectives = listOf("Time & space complexity mastery", "Core recursion, trees, and graphs"),
            requiredSkills = listOf("DSA", "Git", "Clean Code"),
            topics = listOf("Arrays & Hashing", "Trees & Graphs", "Dynamic Programming Basics"),
            resources = listOf("NeetCode Roadmap Guide", "MIT OCW Introduction to Algorithms"),
            projectSuggestion = "Build a CLI Dependency Graph Resolver",
            deadlineLabel = "Completed",
            tasks = listOf(
                RoadmapTask("s1_t1", "Solve 25 core graph & tree problems", true),
                RoadmapTask("s1_t2", "Set up modular Git branching workflow", true)
            )
        ),
        RoadmapStage(
            id = "stage_2",
            userId = userId,
            orderIndex = 2,
            title = "Stage 2: Python & Modern Backend Engineering",
            description = "Write idiomatic Python with async APIs, typing, and testing.",
            durationLabel = "Weeks 3–4",
            status = RoadmapStatus.COMPLETED.name,
            objectives = listOf("Typed Python with Pydantic", "Async REST APIs & unit testing"),
            requiredSkills = listOf("Python", "FastAPI", "Pytest"),
            topics = listOf("Asyncio", "Type Hints", "REST Architecture"),
            resources = listOf("Official Python Docs", "FastAPI Tutorial"),
            projectSuggestion = "Async Rate-Limited API Gateway",
            deadlineLabel = "Completed",
            tasks = listOf(
                RoadmapTask("s2_t1", "Build FastAPI service with Pydantic validation", true),
                RoadmapTask("s2_t2", "Write 90%+ coverage unit test suite", true)
            )
        ),
        RoadmapStage(
            id = "stage_3",
            userId = userId,
            orderIndex = 3,
            title = "Stage 3: Mathematics, Linear Algebra & Statistics",
            description = "Build intuition for vectors, gradients, probability, and evaluation metrics.",
            durationLabel = "Weeks 5–6",
            status = RoadmapStatus.COMPLETED.name,
            objectives = listOf("Matrix ops & eigenvalues", "Probability distributions & Bayes theorem"),
            requiredSkills = listOf("Linear Algebra", "Probability", "Calculus"),
            topics = listOf("Dot Products & Projections", "Gradient Descent", "Precision/Recall/F1"),
            resources = listOf("3Blue1Brown Essence of Linear Algebra", "StatQuest Probability"),
            projectSuggestion = "Implement Linear Regression from Scratch in NumPy",
            deadlineLabel = "Completed",
            tasks = listOf(
                RoadmapTask("s3_t1", "Implement gradient descent without ML frameworks", true),
                RoadmapTask("s3_t2", "Complete probability calibration worksheet", true)
            )
        ),
        RoadmapStage(
            id = "stage_4",
            userId = userId,
            orderIndex = 4,
            title = "Stage 4: Data Analysis & Feature Engineering",
            description = "Clean, transform, and visualize high-dimensional datasets.",
            durationLabel = "Weeks 7–8",
            status = RoadmapStatus.IN_PROGRESS.name,
            objectives = listOf("Vectorized Pandas/Polars pipelines", "Exploratory visualization & leakage prevention"),
            requiredSkills = listOf("Pandas", "SQL", "Data Visualization"),
            topics = listOf("Window Functions", "Feature Scaling", "Missing Data Imputation"),
            resources = listOf("Kaggle Feature Engineering Course", "PostgreSQL Window Docs"),
            projectSuggestion = "Student Placement & Skill Trend Analyzer",
            deadlineLabel = "Due in 5 days",
            tasks = listOf(
                RoadmapTask("s4_t1", "Write 10 SQL analytical window queries", true),
                RoadmapTask("s4_t2", "Build automated data quality validation pipeline", false),
                RoadmapTask("s4_t3", "Publish EDA notebook with insight summary", false)
            )
        ),
        RoadmapStage(
            id = "stage_5",
            userId = userId,
            orderIndex = 5,
            title = "Stage 5: Classical Machine Learning",
            description = "Train, tune, and interpret supervised and unsupervised models.",
            durationLabel = "Weeks 9–11",
            status = RoadmapStatus.IN_PROGRESS.name,
            objectives = listOf("Scikit-Learn pipelines", "Cross-validation & XGBoost tuning"),
            requiredSkills = listOf("Scikit-Learn", "XGBoost", "Model Evaluation"),
            topics = listOf("Tree Ensembles", "Regularization", "SHAP Explainability"),
            resources = listOf("Hands-On ML Book", "Scikit-Learn User Guide"),
            projectSuggestion = "Explainable Internship Match Scoring Engine",
            deadlineLabel = "Due in 2 weeks",
            tasks = listOf(
                RoadmapTask("s5_t1", "Train baseline Logistic Regression + XGBoost", true),
                RoadmapTask("s5_t2", "Run stratified k-fold hyperparameter search", false)
            )
        ),
        RoadmapStage(
            id = "stage_6",
            userId = userId,
            orderIndex = 6,
            title = "Stage 6: Deep Learning & Transformers",
            description = "Understand neural architectures, attention mechanisms, and PyTorch.",
            durationLabel = "Weeks 12–14",
            status = RoadmapStatus.NOT_STARTED.name,
            objectives = listOf("PyTorch training loops", "Self-attention & transformer blocks"),
            requiredSkills = listOf("PyTorch", "Neural Networks", "Transformers"),
            topics = listOf("Backpropagation", "CNNs & Embeddings", "Multi-Head Attention"),
            resources = listOf("Andrej Karpathy Zero to Hero", "PyTorch Official Tutorials"),
            projectSuggestion = "Mini-Transformer Text Classifier",
            deadlineLabel = "Next Month",
            tasks = listOf(
                RoadmapTask("s6_t1", "Build custom PyTorch Dataset & DataLoader", false),
                RoadmapTask("s6_t2", "Implement scaled dot-product attention", false)
            )
        ),
        RoadmapStage(
            id = "stage_7",
            userId = userId,
            orderIndex = 7,
            title = "Stage 7: Generative AI, RAG & Structured Agents",
            description = "Architect reliable LLM workflows with Gemini structured outputs and retrieval.",
            durationLabel = "Weeks 15–16",
            status = RoadmapStatus.NOT_STARTED.name,
            objectives = listOf("Structured JSON schemas", "Vector indexing & prompt evaluation"),
            requiredSkills = listOf("Gemini API", "RAG", "Prompt Engineering"),
            topics = listOf("Embeddings", "Hybrid Search", "Evals & Guardrails"),
            resources = listOf("Google AI Developer Docs", "RAG Evaluation Patterns"),
            projectSuggestion = "Multimodal Technical Study Companion",
            deadlineLabel = "Upcoming",
            tasks = listOf(
                RoadmapTask("s7_t1", "Design JSON schema output pipeline", false),
                RoadmapTask("s7_t2", "Build hybrid vector + keyword retriever", false)
            )
        ),
        RoadmapStage(
            id = "stage_8",
            userId = userId,
            orderIndex = 8,
            title = "Stage 8: Portfolio, Resume & Interview Readiness",
            description = "Package deployed projects, ATS-friendly resume, and mock interview mastery.",
            durationLabel = "Weeks 17–18",
            status = RoadmapStatus.NOT_STARTED.name,
            objectives = listOf("Quantified resume bullets", "System design & behavioral STAR stories"),
            requiredSkills = listOf("System Design", "Technical Communication", "Resume Writing"),
            topics = listOf("ML System Design", "STAR Behavioral Framing", "Live Coding"),
            resources = listOf("Designing ML Systems", "CareerOS Mock Interview Studio"),
            projectSuggestion = "Deploy End-to-End Portfolio Case Study",
            deadlineLabel = "Upcoming",
            tasks = listOf(
                RoadmapTask("s8_t1", "Run AI Resume Analyzer against 2 target JDs", false),
                RoadmapTask("s8_t2", "Complete 3 timed mock interviews", false)
            )
        )
    )

    fun demoSkills(userId: String = "demo_student_01"): List<UserSkill> = listOf(
        UserSkill("sk_python", userId, "Python", "Programming", 86, 95, SkillPriority.HIGH.name, true),
        UserSkill("sk_kotlin", userId, "Kotlin & Jetpack Compose", "Mobile", 78, 85, SkillPriority.MEDIUM.name, true),
        UserSkill("sk_sql", userId, "SQL & Data Modeling", "Database", 72, 90, SkillPriority.HIGH.name, true),
        UserSkill("sk_ml", userId, "Scikit-Learn & ML", "AI / ML", 64, 90, SkillPriority.HIGH.name, true),
        UserSkill("sk_pytorch", userId, "PyTorch & Deep Learning", "AI / ML", 42, 85, SkillPriority.HIGH.name, true),
        UserSkill("sk_rag", userId, "LLM & RAG Pipelines", "Generative AI", 68, 90, SkillPriority.HIGH.name, true),
        UserSkill("sk_docker", userId, "Docker & CI/CD", "Cloud / DevOps", 48, 80, SkillPriority.MEDIUM.name, true),
        UserSkill("sk_sys", userId, "ML System Design", "Architecture", 35, 80, SkillPriority.HIGH.name, true),
        UserSkill("sk_react", userId, "TypeScript & React", "Web Dev", 74, 80, SkillPriority.LOW.name, true),
        UserSkill("sk_comm", userId, "Technical Communication", "Soft Skills", 79, 90, SkillPriority.MEDIUM.name, true)
    )

    fun demoProjects(userId: String = "demo_student_01"): List<StudentProject> = listOf(
        StudentProject(
            id = "proj_1",
            userId = userId,
            title = "PulseRAG — Course Lecture Knowledge Engine (Demo)",
            category = "AI and Machine Learning",
            description = "Semantic Q&A assistant indexing CS lecture PDFs with citation-grounded answers and adaptive quiz generation.",
            problemStatement = "Students lose hours searching scattered lecture slides before exams.",
            techStack = listOf("Python", "FastAPI", "Gemini", "FAISS", "Docker"),
            githubUrl = "https://github.com/demo-aarav-sharma/pulserag-demo",
            liveUrl = "https://demo-pulserag.example.app",
            status = ProjectStatus.COMPLETED.name,
            completionDate = "Oct 2026",
            aiDocumentation = "# PulseRAG\nSample AI-generated architecture README demonstrating hybrid vector retrieval, chunk overlap optimization, and citation scoring.",
            aiReviewFeedback = "Strong problem framing. Next upgrade: add automated retrieval MRR evaluation metrics and latency percentiles to your README.",
            publicVisible = true
        ),
        StudentProject(
            id = "proj_2",
            userId = userId,
            title = "DevTrace — Real-Time API Latency Profiler (Demo)",
            category = "Cloud Computing",
            description = "Lightweight distributed tracing dashboard visualizing p50/p95/p99 endpoint spikes across microservices.",
            problemStatement = "Early-stage teams struggle to spot tail-latency regressions in staging.",
            techStack = listOf("Go", "PostgreSQL", "OpenTelemetry", "Compose"),
            githubUrl = "https://github.com/demo-aarav-sharma/devtrace-demo",
            liveUrl = "https://demo-devtrace.example.app",
            status = ProjectStatus.COMPLETED.name,
            completionDate = "Aug 2026",
            aiDocumentation = "# DevTrace\nOpenTelemetry collector pipeline with windowed SQL percentile aggregation.",
            aiReviewFeedback = "Great telemetry focus. Consider adding anomaly alert webhooks.",
            publicVisible = true
        ),
        StudentProject(
            id = "proj_3",
            userId = userId,
            title = "Kinetix UI — Accessible Campus Navigation App (Demo)",
            category = "Mobile Applications",
            description = "Jetpack Compose Android companion helping freshmen locate labs, accessibility ramps, and seminar halls.",
            problemStatement = "Large engineering campuses lack indoor/accessible route guidance.",
            techStack = listOf("Kotlin", "Jetpack Compose", "Firestore", "Material 3"),
            githubUrl = "https://github.com/demo-aarav-sharma/kinetix-campus-demo",
            liveUrl = "",
            status = ProjectStatus.IN_PROGRESS.name,
            completionDate = "Target: Dec 2026",
            aiDocumentation = "",
            aiReviewFeedback = "",
            publicVisible = true
        )
    )

    val demoCatalogOpportunities: List<CatalogOpportunity> = listOf(
        CatalogOpportunity(
            id = "demo_opp_1",
            title = "Applied AI Engineering Intern (Demo Sample)",
            organization = "NovaLabs Cloud (Sample)",
            category = "Internships",
            description = "Build structured LLM evaluation pipelines, prompt regression suites, and multimodal document extractors with senior ML engineers.",
            skillsRequired = listOf("Python", "Gemini", "FastAPI", "SQL"),
            eligibility = "B.Tech/M.Tech CS/IT • 2027/2028 grads",
            location = "Bengaluru (Hybrid)",
            remote = false,
            paid = true,
            experienceLevel = "Student / Intern",
            deadline = "2026-12-28",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_2",
            title = "Full Stack Kotlin & Cloud Intern (Demo Sample)",
            organization = "FinPulse Systems (Sample)",
            category = "Internships",
            description = "Ship Material 3 mobile workflows and resilient backend APIs serving 100k+ student micro-savings accounts.",
            skillsRequired = listOf("Kotlin", "Jetpack Compose", "TypeScript", "SQL"),
            eligibility = "Pre-final / Final year undergrads",
            location = "Remote",
            remote = true,
            paid = true,
            experienceLevel = "Student / Intern",
            deadline = "2027-01-10",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_3",
            title = "Global Agentic AI Builders Hackathon (Demo Sample)",
            organization = "OpenDev Collective (Sample)",
            category = "Hackathons",
            description = "48-hour build sprint creating context-aware developer & student productivity agents with structured tool use.",
            skillsRequired = listOf("Python", "LLM", "RAG", "React"),
            eligibility = "Open to university students worldwide",
            location = "Online / Remote",
            remote = true,
            paid = true,
            experienceLevel = "All Levels",
            deadline = "2026-12-20",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_4",
            title = "Junior Machine Learning Engineer (Demo Sample)",
            organization = "Aether Analytics (Sample)",
            category = "Full-time jobs",
            description = "Productionize tabular & NLP ranking models, build feature stores, and monitor drift in real time.",
            skillsRequired = listOf("Python", "Scikit-Learn", "PyTorch", "Docker"),
            eligibility = "0–1 years experience / 2026–2027 grads",
            location = "Hyderabad",
            remote = false,
            paid = true,
            experienceLevel = "Entry Level",
            deadline = "2027-01-25",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_5",
            title = "National Algorithmic Coding Cup (Demo Sample)",
            organization = "CodeArena University League (Sample)",
            category = "Coding competitions",
            description = "2-round competitive programming challenge testing graphs, dynamic programming, and greedy optimization.",
            skillsRequired = listOf("DSA", "C++", "Python"),
            eligibility = "Enrolled college students",
            location = "Online",
            remote = true,
            paid = true,
            experienceLevel = "All Levels",
            deadline = "2026-12-18",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_6",
            title = "Hands-On RAG & Evaluation Workshop (Demo Sample)",
            organization = "AI Campus Guild (Sample)",
            category = "Workshops",
            description = "3-hour live engineering workshop covering chunking strategies, vector DB indexing, and hallucination metrics.",
            skillsRequired = listOf("Python", "Embeddings"),
            eligibility = "Open to all students",
            location = "Remote Live",
            remote = true,
            paid = false,
            experienceLevel = "Beginner",
            deadline = "2026-12-14",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_7",
            title = "Future Technologists Merit Scholarship (Demo Sample)",
            organization = "Horizon STEM Foundation (Sample)",
            category = "Scholarships",
            description = "Tuition grant + mentorship stipend for underrepresented CS & AI undergraduates demonstrating open-source impact.",
            skillsRequired = listOf("Open Source", "Academic Excellence"),
            eligibility = "2nd & 3rd year STEM undergrads",
            location = "Global / Remote",
            remote = true,
            paid = true,
            experienceLevel = "Student",
            deadline = "2027-02-05",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_8",
            title = "AI Safety & Interpretability Fellowship (Demo Sample)",
            organization = "Alignment Research Lab (Sample)",
            category = "Fellowships",
            description = "8-week guided research cohort exploring mechanistic interpretability and robust LLM alignment evaluations.",
            skillsRequired = listOf("PyTorch", "Transformers", "Linear Algebra"),
            eligibility = "Senior undergrads & grad students",
            location = "Remote",
            remote = true,
            paid = true,
            experienceLevel = "Intermediate",
            deadline = "2027-01-15",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_9",
            title = "Cloud Native Student Summit (Demo Sample)",
            organization = "CloudBuilders Forum (Sample)",
            category = "Technical events",
            description = "Student track featuring Kubernetes architecture labs, career clinics, and hiring partner booths.",
            skillsRequired = listOf("Docker", "Cloud Computing"),
            eligibility = "Students & recent grads",
            location = "Bengaluru",
            remote = false,
            paid = false,
            experienceLevel = "Beginner",
            deadline = "2026-12-22",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        ),
        CatalogOpportunity(
            id = "demo_opp_10",
            title = "Undergraduate Systems & AI Research Track (Demo Sample)",
            organization = "Institute Innovation Lab (Sample)",
            category = "Research opportunities",
            description = "Co-author applied ML inference optimization papers with faculty mentors.",
            skillsRequired = listOf("Python", "PyTorch", "Technical Writing"),
            eligibility = "3rd/4th year CS students with GPA >= 8.0",
            location = "On-Campus / Hybrid",
            remote = false,
            paid = true,
            experienceLevel = "Intermediate",
            deadline = "2027-01-30",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            verifiedDate = "Sample 2026-12-01"
        )
    )

    fun demoApplications(userId: String = "demo_student_01"): List<OpportunityApplication> = listOf(
        OpportunityApplication(
            id = "app_1",
            userId = userId,
            opportunityId = "demo_opp_1",
            title = "Applied AI Engineering Intern (Demo Sample)",
            organization = "NovaLabs Cloud (Sample)",
            category = "Internships",
            location = "Bengaluru (Hybrid)",
            remote = false,
            paid = true,
            deadline = "2026-12-28",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            demoSample = true,
            status = ApplicationStatus.INTERVIEW.name,
            skillsRequired = listOf("Python", "Gemini", "FastAPI", "SQL"),
            eligibility = "B.Tech/M.Tech CS/IT • 2027/2028 grads",
            notes = "Technical round focused on RAG latency & SQL joins.",
            matchScore = 91
        ),
        OpportunityApplication(
            id = "app_2",
            userId = userId,
            opportunityId = "demo_opp_3",
            title = "Global Agentic AI Builders Hackathon (Demo Sample)",
            organization = "OpenDev Collective (Sample)",
            category = "Hackathons",
            location = "Online / Remote",
            remote = true,
            paid = true,
            deadline = "2026-12-20",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            demoSample = true,
            status = ApplicationStatus.APPLIED.name,
            skillsRequired = listOf("Python", "LLM", "RAG", "React"),
            eligibility = "Open to university students worldwide",
            notes = "Submitted team proposal for CareerOS Mobile Copilot.",
            matchScore = 88
        ),
        OpportunityApplication(
            id = "app_3",
            userId = userId,
            opportunityId = "demo_opp_2",
            title = "Full Stack Kotlin & Cloud Intern (Demo Sample)",
            organization = "FinPulse Systems (Sample)",
            category = "Internships",
            location = "Remote",
            remote = true,
            paid = true,
            deadline = "2027-01-10",
            sourceLabel = "CareerOS Sample Catalog (Demo Data)",
            demoSample = true,
            status = ApplicationStatus.SAVED.name,
            skillsRequired = listOf("Kotlin", "Jetpack Compose", "TypeScript", "SQL"),
            eligibility = "Pre-final / Final year undergrads",
            notes = "Need to polish Kinetix UI README before applying.",
            matchScore = 84
        )
    )

    fun demoResumes(userId: String = "demo_student_01"): List<ResumeProfile> = listOf(
        ResumeProfile(
            id = "res_1",
            userId = userId,
            versionName = "AI Engineer Intern v2 (Demo)",
            templateStyle = ResumeTemplateStyle.MODERN.name,
            fullName = "Aarav Sharma",
            headline = "B.Tech CS Undergrad • Applied AI & Mobile Systems",
            email = "aarav.sharma.demo@careeros.edu",
            phone = "+91 98000 12345",
            location = "Bengaluru, India",
            careerObjective = "Pre-final year Computer Science student building production LLM workflows, vector retrieval engines, and Android/cloud applications.",
            educationSummary = "B.Tech in Computer Science & Engineering, NIT Bengaluru (2023–2027) • CGPA: 8.92/10",
            technicalSkills = listOf("Python", "Kotlin", "Jetpack Compose", "FastAPI", "SQL", "Scikit-Learn", "PyTorch", "Docker", "Firebase"),
            projectsSummary = "• PulseRAG: Built citation-grounded lecture Q&A engine serving 250+ student queries/day with sub-1.2s retrieval.\n• DevTrace: Implemented OpenTelemetry tail-latency profiler with p95/p99 SQL window analytics.",
            experienceSummary = "Open Source Contributor — Campus Tech Guild (May 2026 – Aug 2026): Refactored async API caching, reducing p95 response time by 34%.",
            certificationsSummary = "DeepLearning.AI Machine Learning Specialization • Google Cloud Associate Study Track",
            achievementsSummary = "Top 5% Finalist, Inter-NIT AI Builders Sprint 2026 • 14-day CareerOS Streak",
            positionsSummary = "Technical Lead, AI & Systems Society (NIT Bengaluru)",
            lastAiScore = 84,
            lastAiFeedback = "Strong quantified impact in projects and clear technical stack. Add explicit ML model evaluation metrics (F1/MRR) and Docker deployment details to boost target role alignment."
        )
    )

    fun demoInterviews(userId: String = "demo_student_01"): List<InterviewSessionRecord> = listOf(
        InterviewSessionRecord(
            id = "int_1",
            userId = userId,
            targetRole = "AI Engineer Intern",
            category = "Technical",
            difficulty = DifficultyLevel.INTERMEDIATE.name,
            experienceLevel = "Student / Intern",
            questionsCount = 4,
            communicationScore = 84,
            technicalScore = 80,
            relevanceScore = 86,
            structureScore = 82,
            overallFeedback = "Clear explanations of vector embeddings and retrieval trade-offs. Strengthen depth on PyTorch gradient accumulation and regularization formulas.",
            practiceTopics = listOf("PyTorch Autograd", "Bias-Variance Tradeoff", "RAG Reranking"),
            transcriptSummary = "Q1: Explain cosine similarity vs dot product in embeddings... Q2: How do you prevent data leakage in cross-validation?"
        ),
        InterviewSessionRecord(
            id = "int_2",
            userId = userId,
            targetRole = "Full Stack Software Intern",
            category = "Behavioral",
            difficulty = DifficultyLevel.BEGINNER.name,
            experienceLevel = "Student / Intern",
            questionsCount = 3,
            communicationScore = 88,
            technicalScore = 76,
            relevanceScore = 85,
            structureScore = 84,
            overallFeedback = "Effective STAR framing when describing team debugging under hackathon deadlines. Add clearer quantifiable outcomes in the Result step.",
            practiceTopics = listOf("STAR Quantification", "Conflict Resolution"),
            transcriptSummary = "Q1: Tell me about a time a technical decision failed close to a deadline..."
        )
    )

    fun demoLearningItems(userId: String = "demo_student_01"): List<LearningActivityItem> = listOf(
        LearningActivityItem(
            id = "learn_1",
            userId = userId,
            title = "Transformers & Self-Attention Quiz (Demo)",
            category = "Artificial Intelligence",
            itemType = LearningItemType.QUIZ_RESULT.name,
            content = "Scored 4/5 on scaled dot-product attention, positional encoding, and KV caching.",
            scorePercent = 80,
            completed = true
        ),
        LearningActivityItem(
            id = "learn_2",
            userId = userId,
            title = "7-Day PyTorch & ML System Design Plan (Demo)",
            category = "Machine Learning",
            itemType = LearningItemType.STUDY_PLAN.name,
            content = "Day 1: Tensors & Autograd • Day 2: Custom Datasets • Day 3: Training Loops • Day 4: Regularization • Day 5: Evaluation • Day 6: Model Serving • Day 7: Mini Capstone.",
            scorePercent = 60,
            completed = false
        ),
        LearningActivityItem(
            id = "learn_3",
            userId = userId,
            title = "FastAPI Async Dependency Injection Guide",
            category = "Web Development",
            itemType = LearningItemType.BOOKMARK.name,
            content = "Bookmarked reference on async DB pools, lifespan context managers, and Pydantic v2 validation.",
            scorePercent = 100,
            completed = true
        )
    )

    val demoWeeklyHours = listOf(1.5f, 2.0f, 1.2f, 2.4f, 1.8f, 2.8f, 2.1f)
    val demoWeekLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun computeReadiness(
        skills: List<UserSkill>,
        projects: List<StudentProject>,
        stages: List<RoadmapStage>,
        resumes: List<ResumeProfile>,
        interviews: List<InterviewSessionRecord>
    ): CareerReadinessBreakdown {
        val skillsAvg = if (skills.isEmpty()) 25 else skills.map { it.proficiency }.average().toInt().coerceIn(0, 100)
        val completedProjects = projects.count { it.status == ProjectStatus.COMPLETED.name }
        val inProgressProjects = projects.count { it.status == ProjectStatus.IN_PROGRESS.name }
        val projectsScore = ((completedProjects * 30) + (inProgressProjects * 15)).coerceIn(0, 100)

        val allTasks = stages.flatMap { it.tasks }
        val learningScore = if (allTasks.isNotEmpty()) {
            ((allTasks.count { it.completed }.toFloat() / allTasks.size) * 100).toInt().coerceIn(0, 100)
        } else if (stages.isNotEmpty()) {
            ((stages.count { it.status == RoadmapStatus.COMPLETED.name }.toFloat() / stages.size) * 100).toInt()
        } else {
            20
        }

        val bestResume = resumes.firstOrNull()
        val resumeScore = when {
            bestResume == null -> 15
            bestResume.lastAiScore > 0 -> bestResume.lastAiScore
            else -> {
                var pts = 30
                if (bestResume.careerObjective.isNotBlank()) pts += 15
                if (bestResume.educationSummary.isNotBlank()) pts += 15
                if (bestResume.technicalSkills.isNotEmpty()) pts += 15
                if (bestResume.projectsSummary.isNotBlank()) pts += 15
                if (bestResume.experienceSummary.isNotBlank()) pts += 10
                pts.coerceIn(0, 100)
            }
        }

        val interviewScore = if (interviews.isEmpty()) {
            20
        } else {
            interviews.map {
                (it.communicationScore + it.technicalScore + it.relevanceScore + it.structureScore) / 4
            }.average().toInt().coerceIn(0, 100)
        }

        val total = (
            skillsAvg * 0.25 +
                projectsScore * 0.20 +
                learningScore * 0.20 +
                resumeScore * 0.15 +
                interviewScore * 0.20
            ).toInt().coerceIn(0, 100)

        return CareerReadinessBreakdown(
            totalScore = total,
            skillsScore = skillsAvg,
            projectsScore = projectsScore,
            learningScore = learningScore,
            resumeScore = resumeScore,
            interviewScore = interviewScore
        )
    }

    val presetCareers: List<CareerRecommendation> = listOf(
        CareerRecommendation(
            title = "AI Engineer",
            matchScore = 93,
            description = "Design, fine-tune, and deploy intelligent LLM, RAG, and deep learning systems into production applications.",
            whyItMatches = "Aligns directly with your Python strength, AI/ML interest, and hands-on RAG project portfolio.",
            technicalSkills = listOf("Python", "PyTorch", "Transformers", "RAG & Vector DBs", "FastAPI", "Docker"),
            softSkills = listOf("Experimentation Rigor", "Technical Writing", "Problem Decomposition"),
            beginnerPath = "Python, Linear Algebra, SQL, Scikit-Learn fundamentals",
            intermediatePath = "PyTorch neural nets, Embeddings, Hybrid RAG, Model Evals",
            advancedPath = "Fine-tuning, Distributed Inference, Agentic Tool Orchestration",
            exampleRoles = listOf("Applied AI Engineer", "LLM Systems Engineer", "ML Solutions Architect"),
            relevantProjects = listOf("Citation-Grounded RAG Assistant", "Multimodal Document Analyzer"),
            certifications = listOf("DeepLearning.AI Specialization", "Google Cloud ML Engineer"),
            prepTime = "4–6 months",
            difficulty = "High",
            responsibilities = "Build AI pipelines, evaluate hallucination/latency metrics, integrate models into apps.",
            trendNote = "High industry demand for engineers who pair classical ML intuition with reliable structured LLM systems."
        ),
        CareerRecommendation(
            title = "Full Stack Developer",
            matchScore = 88,
            description = "Architect end-to-end web and mobile products spanning responsive UIs, APIs, databases, and cloud deployment.",
            whyItMatches = "Matches your Kotlin/TypeScript experience and rapid product-building mindset.",
            technicalSkills = listOf("TypeScript", "React / Next.js", "Node.js", "PostgreSQL", "Docker", "CI/CD"),
            softSkills = listOf("Product Empathy", "Cross-team Collaboration", "Code Review"),
            beginnerPath = "HTML/CSS, JavaScript/TypeScript, Git, REST APIs",
            intermediatePath = "React State, Auth/OAuth, SQL Modeling, Automated Testing",
            advancedPath = "System Design, Caching, Observability, Microservices",
            exampleRoles = listOf("Full Stack Engineer", "Product Engineer", "Backend-leaning SWE"),
            relevantProjects = listOf("Real-time Collaborative SaaS Board", "Distributed Latency Profiler"),
            certifications = listOf("AWS Developer Associate", "Meta Full Stack Certificate"),
            prepTime = "3–5 months",
            difficulty = "Medium-High",
            responsibilities = "Design schemas, ship frontend flows, secure APIs, optimize database queries.",
            trendNote = "Full-stack engineers fluent in AI API integration are commanding strong early-career hiring velocity."
        ),
        CareerRecommendation(
            title = "Data Scientist",
            matchScore = 84,
            description = "Extract predictive insights from complex datasets using statistical modeling, experimentation, and storytelling.",
            whyItMatches = "Fits your analytical SQL skills and interest in measurable data-driven impact.",
            technicalSkills = listOf("Python", "SQL", "Pandas", "Statistics", "XGBoost", "A/B Testing"),
            softSkills = listOf("Data Storytelling", "Business Acumen", "Hypothesis Framing"),
            beginnerPath = "SQL queries, Descriptive Statistics, Pandas/Matplotlib",
            intermediatePath = "Hypothesis Testing, Supervised ML, Feature Engineering",
            advancedPath = "Causal Inference, Uplift Modeling, Experimentation Platforms",
            exampleRoles = listOf("Data Scientist", "Product Analyst", "Decision Scientist"),
            relevantProjects = listOf("Churn Prediction & SHAP Dashboard", "Pricing Experiment Simulator"),
            certifications = listOf("Google Advanced Data Analytics", "IBM Data Science"),
            prepTime = "4–5 months",
            difficulty = "Medium-High",
            responsibilities = "Design A/B tests, build predictive models, translate metrics for leadership.",
            trendNote = "Organizations prioritize candidates who connect statistical rigor to real product decisions."
        ),
        CareerRecommendation(
            title = "Cloud & DevOps Engineer",
            matchScore = 79,
            description = "Automate cloud infrastructure, CI/CD delivery, observability, and resilient Kubernetes workloads.",
            whyItMatches = "Complements your DevTrace telemetry project and backend optimization interest.",
            technicalSkills = listOf("Linux", "Docker", "Kubernetes", "Terraform", "CI/CD", "OpenTelemetry"),
            softSkills = listOf("Incident Calmness", "Security Mindset", "Automation Discipline"),
            beginnerPath = "Linux CLI, Networking basics, Git workflows, Containers",
            intermediatePath = "Docker Compose, GitHub Actions, Cloud IAM, Monitoring",
            advancedPath = "Kubernetes Operators, Terraform IaC, Chaos Engineering",
            exampleRoles = listOf("DevOps Engineer", "Site Reliability Engineer", "Platform Engineer"),
            relevantProjects = listOf("Zero-Downtime Blue/Green Deploy Pipeline", "K8s Autoscaler Lab"),
            certifications = listOf("CKA (Kubernetes)", "AWS Solutions Architect"),
            prepTime = "4–6 months",
            difficulty = "High",
            responsibilities = "Maintain 99.9%+ uptime, secure cloud infra, accelerate deployment pipelines.",
            trendNote = "Platform engineering & FinOps automation continue steady growth across SaaS teams."
        ),
        CareerRecommendation(
            title = "Cybersecurity Analyst",
            matchScore = 75,
            description = "Protect applications, networks, and cloud identities through threat modeling, auditing, and incident response.",
            whyItMatches = "Great fit if you enjoy defensive architecture, zero-trust rules, and vulnerability hunting.",
            technicalSkills = listOf("Networking", "Linux", "OWASP Top 10", "SIEM", "IAM", "Python Scripting"),
            softSkills = listOf("Adversarial Thinking", "Clear Incident Reporting", "Ethics"),
            beginnerPath = "TCP/IP, Linux security, OWASP Web Security basics",
            intermediatePath = "Threat Detection, SIEM Log Analysis, Cloud Security Posture",
            advancedPath = "Penetration Testing, Incident Forensics, AppSec Automation",
            exampleRoles = listOf("SOC Analyst", "Application Security Engineer", "Cloud Security Analyst"),
            relevantProjects = listOf("Automated OWASP Header & Secret Scanner", "SIEM Log Anomaly Detector"),
            certifications = listOf("CompTIA Security+", "Google Cybersecurity Certificate"),
            prepTime = "4–6 months",
            difficulty = "Medium-High",
            responsibilities = "Audit code/infra, triage security alerts, enforce least-privilege controls.",
            trendNote = "AppSec and AI/Cloud identity security remain top hiring priorities."
        ),
        CareerRecommendation(
            title = "UI/UX & Product Designer",
            matchScore = 72,
            description = "Craft intuitive, accessible digital experiences backed by user research, design systems, and prototyping.",
            whyItMatches = "Pairs well with mobile/frontend craft and user-centered problem solving.",
            technicalSkills = listOf("Figma", "Design Systems", "User Research", "Accessibility", "Prototyping"),
            softSkills = listOf("Empathy", "Critique Facilitation", "Visual Storytelling"),
            beginnerPath = "Visual hierarchy, Typography, Wireframing in Figma",
            intermediatePath = "Component Tokens, Usability Testing, Mobile Patterns",
            advancedPath = "Design Ops, Motion Micro-interactions, AI UX Patterns",
            exampleRoles = listOf("Product Designer", "UX Researcher", "Design Engineer"),
            relevantProjects = listOf("Accessible Campus Wayfinding Case Study", "SaaS Design System"),
            certifications = listOf("Google UX Design Certificate"),
            prepTime = "3–5 months",
            difficulty = "Medium",
            responsibilities = "Run user interviews, design interactive prototypes, partner with engineers.",
            trendNote = "Design Engineers who bridge Figma systems and Compose/React code are in high demand."
        )
    )
}
