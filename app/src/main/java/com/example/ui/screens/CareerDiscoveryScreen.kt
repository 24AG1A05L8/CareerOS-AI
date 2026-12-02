package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.demo.CompetitionDemoData
import com.example.data.model.CareerRecommendation
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareerDiscoveryScreen(
    discoveryState: AiTaskState<List<CareerRecommendation>>,
    onRunDiscovery: (String) -> Unit,
    onGenerateRoadmapForCareer: (String) -> Unit
) {
    var qInterest by remember { mutableStateOf("Building intelligent AI products & scalable apps") }
    var qStrength by remember { mutableStateOf("Python, logical problem solving, and quick prototyping") }
    var qWorkStyle by remember { mutableStateOf("Collaborative small product teams with rapid iteration") }
    var qCodingComfort by remember { mutableStateOf("Intermediate") }
    var qAmbition by remember { mutableStateOf("Land a high-impact engineering internship within 6 months") }

    var activeTab by remember { mutableIntStateOf(0) }
    val compareSelection = remember { mutableStateListOf<CareerRecommendation>() }
    var showComparison by remember { mutableStateOf(false) }

    val activeCareers = when (discoveryState) {
        is AiTaskState.Success -> discoveryState.data
        else -> CompetitionDemoData.presetCareers.take(3)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        androidx.compose.material3.TabRow(
            selectedTabIndex = activeTab,
            containerColor = CareerTheme.colors.bgSecondary,
            contentColor = CareerTheme.colors.cyan
        ) {
            androidx.compose.material3.Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Assessment") }
            )
            androidx.compose.material3.Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Matches (${activeCareers.size})") }
            )
        }

        if (activeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    SectionHeader(
                        title = "AI Career Discovery Engine",
                        subtitle = "Interest, aptitude & work-preference assessment powered by Gemini"
                    )
                }

                item {
                    GlassCard {
                        Text("1. What problems do you enjoy solving?", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "Building intelligent AI products & scalable apps",
                                "Designing clean, human-centric interfaces",
                                "Analyzing data patterns & statistical predictions",
                                "Securing systems, networks & cloud infra"
                            ).forEach { opt ->
                                FilterChip(selected = qInterest == opt, onClick = { qInterest = opt }, label = { Text(opt) })
                            }
                        }
                        Spacer(Modifier.height(10.dp))

                        Text("2. Coding & Technical Comfort Level", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Beginner", "Intermediate", "Advanced").forEach { lvl ->
                                FilterChip(selected = qCodingComfort == lvl, onClick = { qCodingComfort = lvl }, label = { Text(lvl) })
                            }
                        }
                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = qStrength,
                            onValueChange = { qStrength = it },
                            label = { Text("3. Your Core Strengths & Existing Skills") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = qWorkStyle,
                            onValueChange = { qWorkStyle = it },
                            label = { Text("4. Preferred Work Environment") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = qAmbition,
                            onValueChange = { qAmbition = it },
                            label = { Text("5. Career Ambition & Timeline") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = {
                                onRunDiscovery(
                                    "Interests: $qInterest\nStrengths: $qStrength\nCoding Level: $qCodingComfort\nWork Style: $qWorkStyle\nAmbition: $qAmbition"
                                )
                                activeTab = 1
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Run AI Career Compatibility Analysis")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (discoveryState is AiTaskState.Loading) {
                    item { AiLoadingCard("Analyzing interests, technical aptitude & compatibility...") }
                }
                if (discoveryState is AiTaskState.Error) {
                    item { AiErrorBanner(discoveryState.message) }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Recommended Career Paths",
                            style = MaterialTheme.typography.titleLarge,
                            color = CareerTheme.colors.textPrimary
                        )
                        OutlinedButton(
                            onClick = { showComparison = !showComparison },
                            enabled = compareSelection.size >= 2
                        ) {
                            Icon(Icons.Rounded.CompareArrows, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Compare (${compareSelection.size}/3)")
                        }
                    }
                }

                if (showComparison && compareSelection.size >= 2) {
                    item {
                        GlassCard(borderColor = CareerTheme.colors.cyan) {
                            Text("Side-by-Side Career Comparison", style = MaterialTheme.typography.titleMedium, color = CareerTheme.colors.cyan)
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                compareSelection.forEach { c ->
                                    GlassCard(
                                        modifier = Modifier.width(230.dp),
                                        borderColor = CareerTheme.colors.violet.copy(alpha = 0.5f)
                                    ) {
                                        Text(c.title, style = MaterialTheme.typography.titleMedium)
                                        StatusBadge("${c.matchScore}% Match", CareerTheme.colors.success)
                                        Spacer(Modifier.height(8.dp))
                                        Text("Difficulty: ${c.difficulty}", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.warning)
                                        Text("Prep Time: ${c.prepTime}", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.cyan)
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CareerTheme.colors.cardBorder)
                                        Text("Skills: ${c.technicalSkills.take(4).joinToString()}", style = MaterialTheme.typography.bodySmall)
                                        Spacer(Modifier.height(6.dp))
                                        Text("Responsibilities: ${c.responsibilities}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                                        Spacer(Modifier.height(6.dp))
                                        Text("Roles: ${c.exampleRoles.joinToString()}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                itemsIndexed(activeCareers, key = { idx, c -> "${idx}_${c.title}" }) { _, career ->
                    val selectedForCompare = compareSelection.any { it.title == career.title }
                    GlassCard(
                        borderColor = if (selectedForCompare) CareerTheme.colors.cyan else CareerTheme.colors.cardBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(career.title, style = MaterialTheme.typography.headlineMedium)
                                Text("Est. Prep: ${career.prepTime} • Difficulty: ${career.difficulty}", style = MaterialTheme.typography.labelSmall, color = CareerTheme.colors.cyan)
                            }
                            StatusBadge("${career.matchScore}% Match", CareerTheme.colors.success)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(career.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Why it matches: ${career.whyItMatches}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Spacer(Modifier.height(10.dp))

                        Text("Required Technical Skills", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            career.technicalSkills.forEach { StatusBadge(it, CareerTheme.colors.violet) }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Learning Progression", style = MaterialTheme.typography.titleSmall)
                        Text("• Beginner: ${career.beginnerPath}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Text("• Intermediate: ${career.intermediatePath}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Text("• Advanced: ${career.advancedPath}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text("Projects: ${career.relevantProjects.joinToString()}", style = MaterialTheme.typography.bodySmall)
                        Text("Certifications: ${career.certifications.joinToString()}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Text("Outlook: ${career.trendNote}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)

                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (selectedForCompare) {
                                        compareSelection.removeAll { it.title == career.title }
                                    } else if (compareSelection.size < 3) {
                                        compareSelection.add(career)
                                    }
                                },
                                border = BorderStroke(1.dp, if (selectedForCompare) CareerTheme.colors.cyan else CareerTheme.colors.cardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (selectedForCompare) "In Compare ✓" else "Compare")
                            }
                            Button(
                                onClick = { onGenerateRoadmapForCareer(career.title) },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                                modifier = Modifier.weight(1.4f)
                            ) {
                                Icon(Icons.Rounded.Timeline, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Generate Roadmap")
                            }
                        }
                    }
                }
            }
        }
    }
}
