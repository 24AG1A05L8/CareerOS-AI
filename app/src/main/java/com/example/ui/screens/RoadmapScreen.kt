package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.model.RoadmapStage
import com.example.data.model.RoadmapStatus
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoadmapScreen(
    selectedCareer: String,
    stages: List<RoadmapStage>,
    isGenerating: Boolean,
    onToggleTask: (RoadmapStage, String) -> Unit,
    onAddCustomTask: (RoadmapStage, String) -> Unit,
    onUpdateStage: (RoadmapStage, String, String) -> Unit,
    onRegenerateRoadmap: (String) -> Unit
) {
    var showRegenDialog by remember { mutableStateOf(false) }
    var targetCareerInput by remember(selectedCareer) { mutableStateOf(selectedCareer.ifBlank { "AI Engineer" }) }
    var addTaskStage by remember { mutableStateOf<RoadmapStage?>(null) }
    var newTaskTitle by remember { mutableStateOf("") }
    var editDeadlineStage by remember { mutableStateOf<RoadmapStage?>(null) }
    var deadlineInput by remember { mutableStateOf("") }

    val totalTasks = stages.sumOf { it.tasks.size }.coerceAtLeast(1)
    val doneTasks = stages.sumOf { s -> s.tasks.count { it.completed } }
    val progressPct = ((doneTasks.toFloat() / totalTasks) * 100).toInt().coerceIn(0, 100)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            GlassCard(borderColor = CareerTheme.colors.violet.copy(alpha = 0.5f)) {
                SectionHeader(
                    title = "AI Career Roadmap",
                    subtitle = "Goal: ${selectedCareer.ifBlank { "AI Engineer" }}",
                    action = {
                        Button(
                            onClick = { showRegenDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Regenerate")
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$doneTasks of $totalTasks tasks completed", style = MaterialTheme.typography.bodySmall)
                    Text("$progressPct%", style = MaterialTheme.typography.titleSmall, color = CareerTheme.colors.cyan)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (progressPct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = CareerTheme.colors.cyan,
                    trackColor = CareerTheme.colors.cardBorder
                )
            }
        }

        if (isGenerating) {
            item { AiLoadingCard("Gemini is crafting your personalized milestone roadmap...") }
        }

        itemsIndexed(stages, key = { idx, st -> st.id.ifBlank { "stage_${idx}_${st.title}" } }) { _, stage ->
            var expanded by remember(stage.id) { mutableStateOf(stage.status == RoadmapStatus.IN_PROGRESS.name) }
            val statusEnum = RoadmapStatus.fromRaw(stage.status)
            val statusColor = when (statusEnum) {
                RoadmapStatus.COMPLETED -> CareerTheme.colors.success
                RoadmapStatus.IN_PROGRESS -> CareerTheme.colors.cyan
                RoadmapStatus.PAUSED -> CareerTheme.colors.warning
                RoadmapStatus.NOT_STARTED -> CareerTheme.colors.textSecondary
            }

            GlassCard(borderColor = statusColor.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(statusEnum.label, statusColor)
                            if (stage.durationLabel.isNotBlank()) {
                                Text(stage.durationLabel, style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.textSecondary)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(stage.title, style = MaterialTheme.typography.titleMedium)
                        if (stage.deadlineLabel.isNotBlank()) {
                            Text("Deadline: ${stage.deadlineLabel}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.warning)
                        }
                    }
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Expand stage",
                        tint = CareerTheme.colors.cyan
                    )
                }

                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (stage.description.isNotBlank()) {
                            Text(stage.description, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        }
                        if (stage.requiredSkills.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                stage.requiredSkills.forEach { StatusBadge(it, CareerTheme.colors.violet) }
                            }
                        }
                        if (stage.objectives.isNotEmpty()) {
                            Text("Objectives: ${stage.objectives.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (stage.resources.isNotEmpty()) {
                            Text("Resources: ${stage.resources.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                        }
                        if (stage.projectSuggestion.isNotBlank()) {
                            Text("Capstone Idea: ${stage.projectSuggestion}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.success)
                        }

                        Text("Actionable Tasks", style = MaterialTheme.typography.titleSmall)
                        stage.tasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleTask(stage, task.id) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (task.completed) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                    contentDescription = "Toggle task",
                                    tint = if (task.completed) CareerTheme.colors.success else CareerTheme.colors.textSecondary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(task.title, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                newTaskTitle = ""
                                addTaskStage = stage
                            }) {
                                Icon(Icons.Rounded.Add, null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add Task")
                            }
                            IconButton(onClick = {
                                deadlineInput = stage.deadlineLabel
                                editDeadlineStage = stage
                            }) {
                                Icon(Icons.Rounded.EditCalendar, contentDescription = "Edit deadline")
                            }
                            IconButton(onClick = {
                                val nextStatus = if (statusEnum == RoadmapStatus.PAUSED) {
                                    RoadmapStatus.IN_PROGRESS.name
                                } else {
                                    RoadmapStatus.PAUSED.name
                                }
                                onUpdateStage(stage, nextStatus, stage.deadlineLabel)
                            }) {
                                Icon(
                                    if (statusEnum == RoadmapStatus.PAUSED) Icons.Rounded.PlayCircle else Icons.Rounded.PauseCircle,
                                    contentDescription = "Pause or Resume stage",
                                    tint = CareerTheme.colors.warning
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRegenDialog) {
        AlertDialog(
            onDismissRequest = { showRegenDialog = false },
            title = { Text("Regenerate AI Roadmap") },
            text = {
                OutlinedTextField(
                    value = targetCareerInput,
                    onValueChange = { targetCareerInput = it },
                    label = { Text("Target Career Role") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    showRegenDialog = false
                    if (targetCareerInput.isNotBlank()) onRegenerateRoadmap(targetCareerInput.trim())
                }) { Text("Generate") }
            },
            dismissButton = {
                TextButton(onClick = { showRegenDialog = false }) { Text("Cancel") }
            }
        )
    }

    addTaskStage?.let { target ->
        AlertDialog(
            onDismissRequest = { addTaskStage = null },
            title = { Text("Add Custom Task") },
            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("Task description") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAddCustomTask(target, newTaskTitle)
                    addTaskStage = null
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { addTaskStage = null }) { Text("Cancel") }
            }
        )
    }

    editDeadlineStage?.let { target ->
        AlertDialog(
            onDismissRequest = { editDeadlineStage = null },
            title = { Text("Update Stage Deadline") },
            text = {
                OutlinedTextField(
                    value = deadlineInput,
                    onValueChange = { deadlineInput = it },
                    label = { Text("Target deadline (e.g. Dec 20)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateStage(target, target.status, deadlineInput)
                    editDeadlineStage = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editDeadlineStage = null }) { Text("Cancel") }
            }
        )
    }
}
