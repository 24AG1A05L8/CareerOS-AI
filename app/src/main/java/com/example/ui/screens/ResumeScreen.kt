package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.model.ResumeAnalysisResult
import com.example.data.model.ResumeProfile
import com.example.data.model.ResumeTemplateStyle
import com.example.data.model.UserProfile
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeScreen(
    userProfile: UserProfile,
    resumes: List<ResumeProfile>,
    analysisState: AiTaskState<ResumeAnalysisResult>,
    coverLetterState: AiTaskState<String>,
    onUpsertResume: (ResumeProfile) -> Unit,
    onAnalyzeResume: (ResumeProfile?, jobDescription: String, pdfBytes: ByteArray?) -> Unit,
    onGenerateCoverLetter: (ResumeProfile, targetRole: String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedResumeId by remember(resumes.size) { mutableStateOf(resumes.firstOrNull()?.id.orEmpty()) }
    val activeResume = resumes.firstOrNull { it.id == selectedResumeId }
        ?: resumes.firstOrNull()
        ?: ResumeProfile(
            fullName = userProfile.fullName,
            email = userProfile.email,
            location = userProfile.location,
            headline = userProfile.desiredRole
        )

    var versionName by remember(activeResume.id) { mutableStateOf(activeResume.versionName) }
    var templateStyle by remember(activeResume.id) { mutableStateOf(activeResume.templateStyle) }
    var fullName by remember(activeResume.id) { mutableStateOf(activeResume.fullName) }
    var headline by remember(activeResume.id) { mutableStateOf(activeResume.headline) }
    var objective by remember(activeResume.id) { mutableStateOf(activeResume.careerObjective) }
    var education by remember(activeResume.id) { mutableStateOf(activeResume.educationSummary) }
    var skillsText by remember(activeResume.id) { mutableStateOf(activeResume.technicalSkills.joinToString(", ")) }
    var projects by remember(activeResume.id) { mutableStateOf(activeResume.projectsSummary) }
    var experience by remember(activeResume.id) { mutableStateOf(activeResume.experienceSummary) }
    var certifications by remember(activeResume.id) { mutableStateOf(activeResume.certificationsSummary) }
    var achievements by remember(activeResume.id) { mutableStateOf(activeResume.achievementsSummary) }

    var jobDescription by remember { mutableStateOf("") }
    var coverLetterRole by remember { mutableStateOf(userProfile.desiredRole.ifBlank { "AI Engineer Intern" }) }
    var uploadedPdfName by remember { mutableStateOf<String?>(null) }
    var uploadedPdfBytes by remember { mutableStateOf<ByteArray?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null && bytes.size <= 18 * 1024 * 1024) {
                    uploadedPdfBytes = bytes
                    uploadedPdfName = uri.lastPathSegment ?: "resume.pdf"
                    onNotify("PDF attached (${bytes.size / 1024} KB)")
                } else {
                    onNotify("PDF must be under 18 MB")
                }
            } catch (e: Exception) {
                onNotify("Could not read PDF: ${e.localizedMessage}")
            }
        }
    }

    fun currentEditedResume() = activeResume.copy(
        versionName = versionName.ifBlank { "Resume v1" },
        templateStyle = templateStyle,
        fullName = fullName.ifBlank { userProfile.fullName },
        headline = headline,
        careerObjective = objective,
        educationSummary = education,
        technicalSkills = skillsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
        projectsSummary = projects,
        experienceSummary = experience,
        certificationsSummary = certifications,
        achievementsSummary = achievements
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CareerTheme.colors.bgSecondary,
            contentColor = CareerTheme.colors.cyan
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Builder") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Preview & PDF") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("AI Analyzer") })
        }

        when (activeTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    SectionHeader(
                        title = "Resume Versions",
                        subtitle = "${resumes.size} saved versions",
                        action = {
                            OutlinedButton(onClick = {
                                onUpsertResume(
                                    ResumeProfile(
                                        versionName = "Resume v${resumes.size + 1}",
                                        fullName = userProfile.fullName,
                                        email = userProfile.email,
                                        headline = userProfile.desiredRole
                                    )
                                )
                            }) {
                                Icon(Icons.Rounded.Add, null)
                                Spacer(Modifier.width(4.dp))
                                Text("New")
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        resumes.forEach { r ->
                            FilterChip(
                                selected = r.id == activeResume.id,
                                onClick = { selectedResumeId = r.id },
                                label = { Text(r.versionName) }
                            )
                        }
                    }
                }
                item {
                    GlassCard {
                        Text("Template Style", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResumeTemplateStyle.entries.forEach { t ->
                                FilterChip(selected = templateStyle == t.name, onClick = { templateStyle = t.name }, label = { Text(t.label) })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(versionName, { versionName = it }, label = { Text("Version Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(fullName, { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(headline, { headline = it }, label = { Text("Professional Headline") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(objective, { objective = it }, label = { Text("Career Objective") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(education, { education = it }, label = { Text("Education") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(skillsText, { skillsText = it }, label = { Text("Technical Skills (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(projects, { projects = it }, label = { Text("Projects Summary") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(experience, { experience = it }, label = { Text("Internships & Experience") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(certifications, { certifications = it }, label = { Text("Certifications") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(achievements, { achievements = it }, label = { Text("Achievements & Positions") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onUpsertResume(currentEditedResume()) },
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save Resume Version") }
                    }
                }
            }

            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    val edited = currentEditedResume()
                    val checks = listOf(
                        "Objective" to edited.careerObjective.isNotBlank(),
                        "Education" to edited.educationSummary.isNotBlank(),
                        "Skills" to edited.technicalSkills.isNotEmpty(),
                        "Projects" to edited.projectsSummary.isNotBlank(),
                        "Experience" to edited.experienceSummary.isNotBlank()
                    )
                    GlassCard {
                        Text(
                            "Section Completeness (${checks.count { it.second }}/${checks.size})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            checks.forEach { (label, ok) ->
                                StatusBadge(
                                    text = if (ok) "$label ✓" else "$label Missing",
                                    color = if (ok) CareerTheme.colors.success else CareerTheme.colors.warning
                                )
                            }
                        }
                    }
                }
                item {
                    val edited = currentEditedResume()
                    GlassCard(borderColor = CareerTheme.colors.cyan.copy(alpha = 0.5f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(ResumeTemplateStyle.fromRaw(edited.templateStyle).label, CareerTheme.colors.violet)
                            Button(
                                onClick = { exportAndShareResumePdf(context, edited, onNotify) },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.cyan)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, null, tint = androidx.compose.ui.graphics.Color(0xFF042630))
                                Spacer(Modifier.width(6.dp))
                                Text("Export PDF", color = androidx.compose.ui.graphics.Color(0xFF042630))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(edited.fullName, style = MaterialTheme.typography.headlineLarge)
                        Text(edited.headline, style = MaterialTheme.typography.titleSmall, color = CareerTheme.colors.cyan)
                        Text("${edited.email} • ${edited.location}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = CareerTheme.colors.cardBorder)
                        ResumePreviewBlock("CAREER OBJECTIVE", edited.careerObjective)
                        ResumePreviewBlock("EDUCATION", edited.educationSummary)
                        ResumePreviewBlock("TECHNICAL SKILLS", edited.technicalSkills.joinToString(" • "))
                        ResumePreviewBlock("PROJECTS", edited.projectsSummary)
                        ResumePreviewBlock("EXPERIENCE", edited.experienceSummary)
                        ResumePreviewBlock("CERTIFICATIONS", edited.certificationsSummary)
                        ResumePreviewBlock("ACHIEVEMENTS", edited.achievementsSummary)
                    }
                }
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    GlassCard {
                        SectionHeader(
                            title = "AI Resume Analyzer & Cover Letter",
                            subtitle = "Explainable quality review (does not guarantee ATS acceptance or employment)"
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.UploadFile, null)
                            Spacer(Modifier.width(8.dp))
                            Text(uploadedPdfName?.let { "Attached PDF: $it" } ?: "Upload Resume PDF (Optional)")
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = jobDescription,
                            onValueChange = { jobDescription = it },
                            label = { Text("Target Job Description (Optional)") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val edited = currentEditedResume()
                                onAnalyzeResume(edited, jobDescription, uploadedPdfBytes)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (uploadedPdfBytes != null) "Analyze Uploaded PDF with Gemini" else "Analyze Current Resume")
                        }
                    }
                }

                when (analysisState) {
                    is AiTaskState.Loading -> item { AiLoadingCard("Evaluating formatting, impact & keyword match...") }
                    is AiTaskState.Error -> item { AiErrorBanner(analysisState.message) }
                    is AiTaskState.Success -> {
                        val res = analysisState.data
                        item {
                            GlassCard(borderColor = CareerTheme.colors.cyan) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Explainable Resume Score", style = MaterialTheme.typography.titleLarge)
                                    StatusBadge("${res.overallScore} / 100", CareerTheme.colors.success)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Formatting: ${res.formattingScore}% • Clarity: ${res.clarityScore}% • Keywords: ${res.keywordMatchScore}% • Impact: ${res.projectImpactScore}%", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.cyan)
                                Spacer(Modifier.height(8.dp))
                                Text(res.summaryFeedback, style = MaterialTheme.typography.bodySmall)
                                if (res.missingKeywords.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("Missing Keywords: ${res.missingKeywords.joinToString()}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.warning)
                                }
                                if (res.bulletUpgrades.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("Stronger Bullet Suggestions:", style = MaterialTheme.typography.titleSmall)
                                    res.bulletUpgrades.forEach { b -> Text("• $b", style = MaterialTheme.typography.bodySmall) }
                                }
                                if (res.atsFormattingTips.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("Formatting Suggestions:", style = MaterialTheme.typography.titleSmall)
                                    res.atsFormattingTips.forEach { t -> Text("• $t", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary) }
                                }
                            }
                        }
                    }
                    else -> {}
                }

                item {
                    GlassCard {
                        Text("AI Cover Letter Generator", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(coverLetterRole, { coverLetterRole = it }, label = { Text("Target Role & Company") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onGenerateCoverLetter(currentEditedResume(), coverLetterRole) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Generate Cover Letter") }
                    }
                }

                when (coverLetterState) {
                    is AiTaskState.Loading -> item { AiLoadingCard("Drafting tailored cover letter...") }
                    is AiTaskState.Error -> item { AiErrorBanner(coverLetterState.message) }
                    is AiTaskState.Success -> item {
                        GlassCard(borderColor = CareerTheme.colors.violet) {
                            StatusBadge("COVER LETTER DRAFT", CareerTheme.colors.violet)
                            Spacer(Modifier.height(6.dp))
                            Text(coverLetterState.data, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun ResumePreviewBlock(heading: String, body: String) {
    if (body.isBlank()) return
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(heading, style = MaterialTheme.typography.labelMedium, color = CareerTheme.colors.violet)
        Spacer(Modifier.height(2.dp))
        Text(body, style = MaterialTheme.typography.bodySmall)
    }
}

private fun exportAndShareResumePdf(
    context: Context,
    resume: ResumeProfile,
    onNotify: (String) -> Unit
) {
    try {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
            color = android.graphics.Color.BLACK
        }
        val headingPaint = Paint().apply {
            textSize = 12f
            isFakeBoldText = true
            color = android.graphics.Color.rgb(99, 66, 245)
        }
        val bodyPaint = Paint().apply {
            textSize = 10.5f
            color = android.graphics.Color.DKGRAY
        }

        var y = 48f
        canvas.drawText(resume.fullName, 40f, y, titlePaint)
        y += 18f
        canvas.drawText("${resume.headline} | ${resume.email} | ${resume.location}", 40f, y, bodyPaint)
        y += 24f

        fun drawSection(title: String, content: String) {
            if (content.isBlank() || y > 790f) return
            canvas.drawText(title, 40f, y, headingPaint)
            y += 14f
            val wrappedLines = content.lines().flatMap { line ->
                if (line.isBlank()) listOf("") else line.chunked(82)
            }.take(12)
            wrappedLines.forEach { line ->
                if (y <= 800f) {
                    canvas.drawText(line, 40f, y, bodyPaint)
                    y += 13f
                }
            }
            y += 10f
        }

        drawSection("OBJECTIVE", resume.careerObjective)
        drawSection("EDUCATION", resume.educationSummary)
        drawSection("TECHNICAL SKILLS", resume.technicalSkills.joinToString(", "))
        drawSection("PROJECTS", resume.projectsSummary)
        drawSection("EXPERIENCE", resume.experienceSummary)
        drawSection("CERTIFICATIONS", resume.certificationsSummary)
        drawSection("ACHIEVEMENTS", resume.achievementsSummary)

        doc.finishPage(page)

        val dir = File(context.cacheDir, "resumes").apply { mkdirs() }
        val file = File(dir, "CareerOS_Resume_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export Resume PDF"))
        onNotify("Resume PDF exported!")
    } catch (e: Exception) {
        onNotify("PDF export failed: ${e.localizedMessage}")
    }
}
