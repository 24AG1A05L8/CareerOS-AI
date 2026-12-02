package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.ProjectIdeaResult
import com.example.data.model.ProjectStatus
import com.example.data.model.StudentProject
import com.example.data.model.UserProfile
import com.example.data.model.UserSkill
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectsPortfolioScreen(
    profile: UserProfile,
    skills: List<UserSkill>,
    projects: List<StudentProject>,
    ideaState: AiTaskState<ProjectIdeaResult>,
    aiTextState: AiTaskState<String>,
    onUpsertProject: (StudentProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onGenerateIdea: (goal: String, level: String, techPrefs: String) -> Unit,
    onRunProjectAi: (mode: String, project: StudentProject, question: String) -> Unit,
    onSaveProfile: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var editingProject by remember { mutableStateOf<StudentProject?>(null) }
    var mentorDialogProject by remember { mutableStateOf<StudentProject?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CareerTheme.colors.bgSecondary,
            contentColor = CareerTheme.colors.cyan
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Projects") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("AI Idea Lab") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Portfolio") })
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        SectionHeader(
                            title = "Project Builder",
                            subtitle = "Build, document & review real-world portfolio projects",
                            action = {
                                Button(
                                    onClick = { editingProject = StudentProject() },
                                    colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet)
                                ) {
                                    Icon(Icons.Rounded.Add, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add")
                                }
                            }
                        )
                    }

                    when (aiTextState) {
                        is AiTaskState.Loading -> item { AiLoadingCard("Running Gemini Project Assistant...") }
                        is AiTaskState.Error -> item { AiErrorBanner(aiTextState.message) }
                        is AiTaskState.Success -> item {
                            GlassCard(borderColor = CareerTheme.colors.cyan) {
                                StatusBadge("AI PROJECT OUTPUT", CareerTheme.colors.cyan)
                                Spacer(Modifier.height(6.dp))
                                Text(aiTextState.data, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        else -> {}
                    }

                    itemsIndexed(projects, key = { idx, p -> p.id.ifBlank { "proj_${idx}_${p.title}" } }) { _, proj ->
                        val statusColor = when (ProjectStatus.fromRaw(proj.status)) {
                            ProjectStatus.COMPLETED -> CareerTheme.colors.success
                            ProjectStatus.IN_PROGRESS -> CareerTheme.colors.cyan
                            ProjectStatus.PLANNING -> CareerTheme.colors.warning
                        }
                        GlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge(ProjectStatus.fromRaw(proj.status).label, statusColor)
                                        StatusBadge(proj.category, CareerTheme.colors.violet)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(proj.title, style = MaterialTheme.typography.titleMedium)
                                }
                                Row {
                                    IconButton(onClick = { editingProject = proj }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit project")
                                    }
                                    IconButton(onClick = { onDeleteProject(proj.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete project", tint = CareerTheme.colors.error)
                                    }
                                }
                            }
                            if (proj.imageUri.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                AsyncImage(
                                    model = Uri.parse(proj.imageUri),
                                    contentDescription = "Project screenshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            if (proj.description.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(proj.description, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            }
                            if (proj.techStack.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    proj.techStack.forEach { StatusBadge(it, CareerTheme.colors.cyan) }
                                }
                            }
                            if (proj.aiReviewFeedback.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text("Latest Review: ${proj.aiReviewFeedback}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.success)
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunProjectAi("DOCS", proj, "") }) {
                                    Icon(Icons.Rounded.Description, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Gen README")
                                }
                                OutlinedButton(onClick = { onRunProjectAi("REVIEW", proj, "") }) {
                                    Icon(Icons.Rounded.RateReview, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("AI Review")
                                }
                                OutlinedButton(onClick = { mentorDialogProject = proj }) {
                                    Icon(Icons.Rounded.AutoAwesome, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ask Mentor")
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                var goal by remember { mutableStateOf(profile.selectedCareer.ifBlank { "AI Engineer" }) }
                var level by remember { mutableStateOf(profile.experienceLevel.ifBlank { "Intermediate" }) }
                var stack by remember { mutableStateOf("Python, Kotlin, FastAPI, Gemini") }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard {
                            Text("AI Project Idea Generator", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(goal, { goal = it }, label = { Text("Career Goal") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(level, { level = it }, label = { Text("Skill Level") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(stack, { stack = it }, label = { Text("Preferred Technologies") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onGenerateIdea(goal, level, stack) },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Generate Standout Project Idea")
                            }
                        }
                    }
                    when (ideaState) {
                        is AiTaskState.Loading -> item { AiLoadingCard("Designing architecture, phases & database schema...") }
                        is AiTaskState.Error -> item { AiErrorBanner(ideaState.message) }
                        is AiTaskState.Success -> {
                            val idea = ideaState.data
                            item {
                                GlassCard(borderColor = CareerTheme.colors.cyan) {
                                    Text(idea.title, style = MaterialTheme.typography.headlineMedium)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Problem: ${idea.problemStatement}", style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Solution: ${idea.proposedSolution}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        idea.techStack.forEach { StatusBadge(it, CareerTheme.colors.violet) }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("Key Features: ${idea.features.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall)
                                    Text("Phases: ${idea.phases.joinToString(" -> ")}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                                    Text("Database: ${idea.databaseSuggestion}", style = MaterialTheme.typography.bodySmall)
                                    Text("Expected Outcome: ${idea.expectedOutcome}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.success)
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            onUpsertProject(
                                                StudentProject(
                                                    title = idea.title,
                                                    category = "AI and Machine Learning",
                                                    description = idea.proposedSolution,
                                                    problemStatement = idea.problemStatement,
                                                    techStack = idea.techStack,
                                                    status = ProjectStatus.PLANNING.name
                                                )
                                            )
                                            activeTab = 0
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Save Idea to My Projects")
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }

            else -> {
                var slug by remember(profile.publicPortfolioSlug) { mutableStateOf(profile.publicPortfolioSlug.ifBlank { "student-portfolio" }) }
                var bio by remember(profile.portfolioBio) { mutableStateOf(profile.portfolioBio) }
                var showEmail by remember(profile.showEmailPublic) { mutableStateOf(profile.showEmailPublic) }
                val publicProjects = projects.filter { it.publicVisible }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlassCard(borderColor = CareerTheme.colors.violet.copy(alpha = 0.5f)) {
                            SectionHeader(
                                title = "Public Portfolio Preview",
                                subtitle = "Route: careeros.app/u/$slug",
                                action = {
                                    OutlinedButton(onClick = {
                                        val shareText = buildString {
                                            appendLine("${profile.fullName} — ${profile.selectedCareer}")
                                            appendLine("Portfolio: https://careeros.app/u/$slug")
                                            appendLine(bio)
                                            appendLine("Projects: ${publicProjects.joinToString { it.title }}")
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        try {
                                            context.startActivity(Intent.createChooser(intent, "Share Portfolio"))
                                        } catch (_: Exception) {
                                        }
                                    }) {
                                        Icon(Icons.Rounded.Share, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share")
                                    }
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(slug, { slug = it }, label = { Text("Custom Portfolio Slug") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(bio, { bio = it }, label = { Text("Public Introduction") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                                Text("Show email publicly", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = showEmail, onCheckedChange = { showEmail = it })
                            }
                            Button(
                                onClick = {
                                    onSaveProfile(profile.copy(publicPortfolioSlug = slug, portfolioBio = bio, showEmailPublic = showEmail))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Save Portfolio Settings") }
                        }
                    }
                    item {
                        GlassCard {
                            Text(profile.fullName, style = MaterialTheme.typography.headlineMedium)
                            Text("${profile.degree} ${profile.branch} • ${profile.collegeName}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                            if (showEmail && profile.email.isNotBlank()) {
                                Text(profile.email, style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
                            }
                            if (bio.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(bio, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                skills.take(8).forEach { StatusBadge(it.name, CareerTheme.colors.violet) }
                            }
                        }
                    }
                    items(publicProjects) { p ->
                        GlassCard {
                            Text(p.title, style = MaterialTheme.typography.titleMedium)
                            Text(p.description, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        }
                    }
                }
            }
        }
    }

    editingProject?.let { initial ->
        ProjectEditorDialog(
            initial = initial,
            onDismiss = { editingProject = null },
            onSave = {
                onUpsertProject(it)
                editingProject = null
            }
        )
    }

    mentorDialogProject?.let { target ->
        var q by remember { mutableStateOf("How can I make this project more production-ready for internship interviews?") }
        AlertDialog(
            onDismissRequest = { mentorDialogProject = null },
            title = { Text("AI Project Mentor") },
            text = {
                OutlinedTextField(q, { q = it }, label = { Text("Ask about ${target.title}") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = {
                    onRunProjectAi("MENTOR", target, q)
                    mentorDialogProject = null
                }) { Text("Ask Gemini") }
            },
            dismissButton = { TextButton(onClick = { mentorDialogProject = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectEditorDialog(
    initial: StudentProject,
    onDismiss: () -> Unit,
    onSave: (StudentProject) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var category by remember { mutableStateOf(initial.category) }
    var description by remember { mutableStateOf(initial.description) }
    var problem by remember { mutableStateOf(initial.problemStatement) }
    var stack by remember { mutableStateOf(initial.techStack.joinToString(", ")) }
    var github by remember { mutableStateOf(initial.githubUrl) }
    var live by remember { mutableStateOf(initial.liveUrl) }
    var status by remember { mutableStateOf(initial.status) }
    var imageUri by remember { mutableStateOf(initial.imageUri) }
    var publicVisible by remember { mutableStateOf(initial.publicVisible) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "New Project" else "Edit Project") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(380.dp)) {
                item {
                    OutlinedTextField(title, { title = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(problem, { problem = it }, label = { Text("Problem Statement") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(stack, { stack = it }, label = { Text("Tech Stack (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(github, { github = it }, label = { Text("GitHub URL") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(live, { live = it }, label = { Text("Live Deployment URL") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProjectStatus.entries.forEach { st ->
                            FilterChip(selected = status == st.name, onClick = { status = st.name }, label = { Text(st.label) })
                        }
                    }
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Image, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (imageUri.isBlank()) "Pick Screenshot (Photo Picker)" else "Screenshot Selected ✓")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Visible on Public Portfolio", modifier = Modifier.weight(1f))
                        Switch(checked = publicVisible, onCheckedChange = { publicVisible = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            category = category.trim().ifBlank { "Web Development" },
                            problemStatement = problem.trim(),
                            description = description.trim(),
                            techStack = stack.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            githubUrl = github.trim(),
                            liveUrl = live.trim(),
                            status = status,
                            imageUri = imageUri,
                            publicVisible = publicVisible
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
