package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.demo.CompetitionDemoData
import com.example.data.model.ApplicationStatus
import com.example.data.model.CatalogOpportunity
import com.example.data.model.OpportunityApplication
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpportunitiesScreen(
    applications: List<OpportunityApplication>,
    opportunityAiState: AiTaskState<String>,
    computeMatchScore: (CatalogOpportunity) -> Int,
    onSaveOrUpdate: (CatalogOpportunity, ApplicationStatus) -> Unit,
    onUpdateApplication: (OpportunityApplication) -> Unit,
    onRunAssistant: (CatalogOpportunity, String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var remoteOnly by remember { mutableStateOf(false) }
    var paidOnly by remember { mutableStateOf(false) }
    var selectedOpportunity by remember { mutableStateOf<CatalogOpportunity?>(null) }

    val categories = listOf(
        "All", "Internships", "Full-time jobs", "Hackathons", "Coding competitions",
        "Workshops", "Scholarships", "Fellowships", "Technical events", "Research opportunities"
    )

    val filtered = remember(search, selectedCategory, remoteOnly, paidOnly) {
        CompetitionDemoData.demoCatalogOpportunities.filter { opp ->
            (selectedCategory == "All" || opp.category.equals(selectedCategory, ignoreCase = true)) &&
                (!remoteOnly || opp.remote) &&
                (!paidOnly || opp.paid) &&
                (search.isBlank() || opp.title.contains(search, true) || opp.organization.contains(search, true) || opp.skillsRequired.any { it.contains(search, true) })
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CareerTheme.colors.bgSecondary,
            contentColor = CareerTheme.colors.cyan
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Discover (${filtered.size})") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Tracker (${applications.size})") })
        }

        if (activeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    SectionHeader(
                        title = "Opportunity Discovery",
                        subtitle = "Sample Demo Catalog • Clearly labeled sample data (no fabricated live postings)"
                    )
                }
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        placeholder = { Text("Search roles, organizations, or skills...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = remoteOnly, onClick = { remoteOnly = !remoteOnly }, label = { Text("Remote Only") })
                        FilterChip(selected = paidOnly, onClick = { paidOnly = !paidOnly }, label = { Text("Paid / Funded") })
                    }
                }

                when (opportunityAiState) {
                    is AiTaskState.Loading -> item { AiLoadingCard("Drafting tailored application guidance...") }
                    is AiTaskState.Error -> item { AiErrorBanner(opportunityAiState.message) }
                    is AiTaskState.Success -> item {
                        GlassCard(borderColor = CareerTheme.colors.cyan) {
                            StatusBadge("AI APPLICATION ASSISTANT", CareerTheme.colors.cyan)
                            Spacer(Modifier.height(6.dp))
                            Text(opportunityAiState.data, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    else -> {}
                }

                items(filtered, key = { it.id }) { opp ->
                    val match = computeMatchScore(opp)
                    val tracked = applications.firstOrNull { it.opportunityId == opp.id }
                    GlassCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(opp.category, CareerTheme.colors.violet)
                                StatusBadge("$match% Match", CareerTheme.colors.success)
                            }
                            StatusBadge("DEMO DATA", CareerTheme.colors.warning)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(opp.title, style = MaterialTheme.typography.titleMedium)
                        Text("${opp.organization} • ${opp.location} • Deadline: ${opp.deadline}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.cyan)
                        Spacer(Modifier.height(6.dp))
                        Text(opp.description, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text("Eligibility: ${opp.eligibility} • ${if (opp.paid) "Paid" else "Unpaid/Free"}", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            opp.skillsRequired.forEach { StatusBadge(it, CareerTheme.colors.cyan) }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSaveOrUpdate(opp, ApplicationStatus.SAVED) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (tracked != null) tracked.status else "Save")
                            }
                            Button(
                                onClick = { selectedOpportunity = opp },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null)
                                Spacer(Modifier.width(4.dp))
                                Text("AI Prep")
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    SectionHeader("Application Tracker", "Update statuses across Saved -> Applied -> Selected")
                }
                itemsIndexed(applications, key = { idx, app -> app.id.ifBlank { "app_${idx}_${app.opportunityId}" } }) { _, app ->
                    GlassCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(app.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            StatusBadge(ApplicationStatus.fromRaw(app.status).label, CareerTheme.colors.cyan)
                        }
                        Text("${app.organization} • Deadline: ${app.deadline}", style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ApplicationStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = app.status == st.name,
                                    onClick = { onUpdateApplication(app.copy(status = st.name)) },
                                    label = { Text(st.label) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedOpportunity?.let { opp ->
        AlertDialog(
            onDismissRequest = { selectedOpportunity = null },
            title = { Text("AI Application Assistant") },
            text = { Text("Choose how CareerOS AI should help you prepare for ${opp.title}.") },
            confirmButton = {
                Button(onClick = {
                    onRunAssistant(opp, "COVER_LETTER")
                    selectedOpportunity = null
                }) { Text("Draft Cover Letter") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onRunAssistant(opp, "PREP")
                    selectedOpportunity = null
                }) { Text("Skills & Answers") }
            }
        )
    }
}
