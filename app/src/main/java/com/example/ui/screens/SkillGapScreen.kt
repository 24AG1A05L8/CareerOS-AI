package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.SkillGapAnalysisResult
import com.example.data.model.SkillPriority
import com.example.data.model.UserSkill
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillGapScreen(
    selectedCareer: String,
    skills: List<UserSkill>,
    skillGapState: AiTaskState<SkillGapAnalysisResult>,
    onUpsertSkill: (UserSkill) -> Unit,
    onDeleteSkill: (String) -> Unit,
    onRunAnalysis: (targetRole: String, jobDescription: String) -> Unit,
    onAddSkillFromGap: (name: String, priority: String) -> Unit
) {
    var targetRole by remember(selectedCareer) { mutableStateOf(selectedCareer.ifBlank { "AI Engineer" }) }
    var jobDescription by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val strong = skills.filter { it.proficiency >= 75 }
    val developing = skills.filter { it.proficiency in 45..74 }
    val weak = skills.filter { it.proficiency < 45 }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SectionHeader(
                title = "AI Skill Gap Analyzer",
                subtitle = "Self-reported proficiency vs. target role expectations (self-reported levels are not independently verified)",
                action = {
                    OutlinedButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Add Skill")
                    }
                }
            )
        }

        // Visual Summary Counts
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassCard(modifier = Modifier.weight(1f), borderColor = CareerTheme.colors.success.copy(alpha = 0.5f)) {
                    Text("${strong.size}", style = MaterialTheme.typography.headlineMedium, color = CareerTheme.colors.success)
                    Text("Strong", style = MaterialTheme.typography.labelSmall)
                }
                GlassCard(modifier = Modifier.weight(1f), borderColor = CareerTheme.colors.warning.copy(alpha = 0.5f)) {
                    Text("${developing.size}", style = MaterialTheme.typography.headlineMedium, color = CareerTheme.colors.warning)
                    Text("Developing", style = MaterialTheme.typography.labelSmall)
                }
                GlassCard(modifier = Modifier.weight(1f), borderColor = CareerTheme.colors.error.copy(alpha = 0.5f)) {
                    Text("${weak.size}", style = MaterialTheme.typography.headlineMedium, color = CareerTheme.colors.error)
                    Text("Needs Focus", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Analysis Form
        item {
            GlassCard {
                OutlinedTextField(
                    value = targetRole,
                    onValueChange = { targetRole = it },
                    label = { Text("Target Career / Job Role") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = jobDescription,
                    onValueChange = { jobDescription = it },
                    label = { Text("Optional Job Description (paste requirements)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onRunAnalysis(targetRole, jobDescription) },
                    colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Analyze Skill Gaps with Gemini")
                }
            }
        }

        when (skillGapState) {
            is AiTaskState.Loading -> item { AiLoadingCard("Comparing self-reported skills against role requirements...") }
            is AiTaskState.Error -> item { AiErrorBanner(skillGapState.message) }
            is AiTaskState.Success -> {
                val res = skillGapState.data
                item {
                    GlassCard(borderColor = CareerTheme.colors.cyan) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Before vs. Target Gap Report", style = MaterialTheme.typography.titleLarge)
                            StatusBadge("${res.readinessPercent}% Role Fit", CareerTheme.colors.cyan)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Estimated learning time: ~${res.estimatedWeeks} weeks", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.warning)
                        Spacer(Modifier.height(8.dp))
                        if (res.strongSkills.isNotEmpty()) {
                            Text("Strong: ${res.strongSkills.joinToString()}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.success)
                        }
                        if (res.developingSkills.isNotEmpty()) {
                            Text("Developing: ${res.developingSkills.joinToString()}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.warning)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Missing Skills & Action Plan", style = MaterialTheme.typography.titleSmall)
                        res.missingSkills.forEach { m ->
                            GlassCard(modifier = Modifier.padding(vertical = 4.dp), borderColor = CareerTheme.colors.error.copy(alpha = 0.4f)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("${m.name} (~${m.estimatedHours}h)", style = MaterialTheme.typography.titleSmall)
                                    StatusBadge(m.priority, CareerTheme.colors.error)
                                }
                                Text("Resource: ${m.resourceTip}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                                Text("Practice: ${m.practiceTask}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(onClick = { onAddSkillFromGap(m.name, m.priority) }) {
                                    Text("Track '${m.name}'")
                                }
                            }
                        }
                        if (res.actionPlan.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("Personalized Action Plan", style = MaterialTheme.typography.titleSmall)
                            res.actionPlan.forEach { step ->
                                Text("• $step", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (res.suggestedProjects.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Suggested Projects: ${res.suggestedProjects.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                        }
                    }
                }
            }
            else -> {}
        }

        // Editable Self-Reported Skills List
        item {
            SectionHeader("Your Skills (Adjust sliders & re-run analysis)", "${skills.size} tracked")
        }
        itemsIndexed(skills, key = { idx, sk -> sk.id.ifBlank { "skill_${idx}_${sk.name}" } }) { _, sk ->
            var sliderVal by remember(sk.id, sk.proficiency) { mutableFloatStateOf(sk.proficiency.toFloat()) }
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sk.name, style = MaterialTheme.typography.titleMedium)
                        Text("${sk.category} • Priority: ${SkillPriority.fromRaw(sk.priority).label}", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
                    }
                    IconButton(onClick = { onDeleteSkill(sk.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete skill", tint = CareerTheme.colors.error)
                    }
                }
                Spacer(Modifier.height(6.dp))
                SkillProgressBar(sk.name, sliderVal.toInt(), sk.targetLevel)
                Slider(
                    value = sliderVal,
                    onValueChange = { sliderVal = it },
                    onValueChangeFinished = {
                        onUpsertSkill(sk.copy(proficiency = sliderVal.toInt()))
                    },
                    valueRange = 0f..100f
                )
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Programming") }
        var proficiency by remember { mutableFloatStateOf(40f) }
        var target by remember { mutableFloatStateOf(85f) }
        var priority by remember { mutableStateOf(SkillPriority.HIGH.name) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Self-Reported Skill") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Skill Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                    Text("Current Proficiency: ${proficiency.toInt()}%")
                    Slider(value = proficiency, onValueChange = { proficiency = it }, valueRange = 0f..100f)
                    Text("Target Level: ${target.toInt()}%")
                    Slider(value = target, onValueChange = { target = it }, valueRange = 50f..100f)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SkillPriority.entries.forEach { p ->
                            FilterChip(selected = priority == p.name, onClick = { priority = p.name }, label = { Text(p.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onUpsertSkill(
                            UserSkill(
                                name = name.trim(),
                                category = category.trim().ifBlank { "General" },
                                proficiency = proficiency.toInt(),
                                targetLevel = target.toInt(),
                                priority = priority,
                                selfReported = true
                            )
                        )
                        showAddDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
