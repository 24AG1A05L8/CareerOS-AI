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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.model.DifficultyLevel
import com.example.data.model.FlashcardItem
import com.example.data.model.LearningActivityItem
import com.example.data.model.LearningItemType
import com.example.data.model.QuizQuestion
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareerTheme
import com.example.ui.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningHubScreen(
    learningItems: List<LearningActivityItem>,
    learningAiState: AiTaskState<String>,
    quizState: AiTaskState<List<QuizQuestion>>,
    flashcardsState: AiTaskState<List<FlashcardItem>>,
    onRunTool: (mode: String, input: String, difficulty: String, category: String) -> Unit,
    onGenerateQuiz: (topic: String, difficulty: String) -> Unit,
    onGenerateFlashcards: (topic: String, difficulty: String) -> Unit,
    onSaveActivity: (title: String, category: String, type: LearningItemType, content: String, score: Int) -> Unit
) {
    val categories = listOf(
        "Programming", "Web Development", "Artificial Intelligence", "Machine Learning",
        "Data Science", "Cybersecurity", "Cloud Computing", "Database Management",
        "Communication", "Aptitude", "Interview Preparation"
    )
    val tools = listOf(
        "TUTOR" to "AI Tutor",
        "ELI5" to "Beginner ELI5",
        "CODE" to "Code Explainer",
        "QUIZ" to "MCQ Quiz",
        "FLASHCARDS" to "Flashcards",
        "STUDY_PLAN" to "Study Plan",
        "SUMMARIZER" to "Summarizer"
    )

    var selectedCategory by remember { mutableStateOf("Artificial Intelligence") }
    var selectedTool by remember { mutableStateOf("TUTOR") }
    var selectedDifficulty by remember { mutableStateOf(DifficultyLevel.INTERMEDIATE.name) }
    var inputPrompt by remember { mutableStateOf("Transformer Self-Attention and Embeddings") }

    val clipboard = LocalClipboardManager.current
    val selectedQuizAnswers = remember { mutableStateMapOf<Int, Int>() }
    var quizSubmitted by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SectionHeader(
                title = "AI Learning & Upskilling Hub",
                subtitle = "Personalized tutor, quizzes, flashcards, code explainer & study planner"
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tools.forEach { (id, label) ->
                    FilterChip(
                        selected = selectedTool == id,
                        onClick = { selectedTool = id },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            GlassCard {
                Text("Difficulty Level", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DifficultyLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = selectedDifficulty == lvl.name,
                            onClick = { selectedDifficulty = lvl.name },
                            label = { Text(lvl.label) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = inputPrompt,
                    onValueChange = { inputPrompt = it },
                    label = {
                        Text(
                            when (selectedTool) {
                                "CODE" -> "Paste code snippet to explain line-by-line"
                                "SUMMARIZER" -> "Paste notes or documentation text to summarize"
                                "QUIZ" -> "Enter topic for 5-question MCQ quiz"
                                "FLASHCARDS" -> "Enter topic for revision flashcards"
                                "STUDY_PLAN" -> "Enter goal or exam/skill for 7-day study plan"
                                else -> "Ask a technical question or enter a topic"
                            }
                        )
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        when (selectedTool) {
                            "QUIZ" -> {
                                selectedQuizAnswers.clear()
                                quizSubmitted = false
                                onGenerateQuiz(inputPrompt, selectedDifficulty)
                            }
                            "FLASHCARDS" -> onGenerateFlashcards(inputPrompt, selectedDifficulty)
                            else -> onRunTool(selectedTool, inputPrompt, selectedDifficulty, selectedCategory)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.violet),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Run ${tools.first { it.first == selectedTool }.second}")
                }
            }
        }

        // Quiz View
        if (selectedTool == "QUIZ") {
            when (quizState) {
                is AiTaskState.Loading -> item { AiLoadingCard("Generating interactive MCQ quiz...") }
                is AiTaskState.Error -> item { AiErrorBanner(quizState.message) }
                is AiTaskState.Success -> {
                    val questions = quizState.data
                    items(questions.indices.toList()) { idx ->
                        val q = questions[idx]
                        val chosen = selectedQuizAnswers[idx]
                        GlassCard {
                            Text("Q${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            q.options.forEachIndexed { optIdx, optText ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RadioButton(
                                        selected = chosen == optIdx,
                                        onClick = { if (!quizSubmitted) selectedQuizAnswers[idx] = optIdx }
                                    )
                                    Text(optText, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (quizSubmitted) {
                                val correct = chosen == q.correctIndex
                                StatusBadge(
                                    text = if (correct) "Correct" else "Answer: ${q.options.getOrElse(q.correctIndex) { "" }}",
                                    color = if (correct) CareerTheme.colors.success else CareerTheme.colors.warning
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary)
                            }
                        }
                    }
                    if (questions.isNotEmpty()) {
                        item {
                            val scoreCount = questions.indices.count { selectedQuizAnswers[it] == questions[it].correctIndex }
                            val pct = ((scoreCount.toFloat() / questions.size) * 100).toInt()
                            Button(
                                onClick = {
                                    quizSubmitted = true
                                    onSaveActivity(
                                        "Quiz: ${inputPrompt.take(50)}",
                                        selectedCategory,
                                        LearningItemType.QUIZ_RESULT,
                                        "Scored $scoreCount/${questions.size} ($pct%). Weak-area note: Review missed questions.",
                                        pct
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CareerTheme.colors.cyan),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (quizSubmitted) "Score: $scoreCount/${questions.size} ($pct%)" else "Submit Quiz & Detect Weak Areas")
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        // Flashcards View
        if (selectedTool == "FLASHCARDS") {
            when (flashcardsState) {
                is AiTaskState.Loading -> item { AiLoadingCard("Generating revision flashcards...") }
                is AiTaskState.Error -> item { AiErrorBanner(flashcardsState.message) }
                is AiTaskState.Success -> {
                    items(flashcardsState.data) { card ->
                        var flipped by remember(card.front) { mutableStateOf(false) }
                        GlassCard(
                            onClick = { flipped = !flipped },
                            borderColor = if (flipped) CareerTheme.colors.cyan else CareerTheme.colors.violet.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(if (flipped) "ANSWER" else card.topicTag, if (flipped) CareerTheme.colors.cyan else CareerTheme.colors.violet)
                                Icon(Icons.Rounded.Flip, contentDescription = "Flip flashcard", tint = CareerTheme.colors.textSecondary)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (flipped) card.back else card.front,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap card to flip",
                                style = MaterialTheme.typography.labelSmall,
                                color = CareerTheme.colors.textSecondary
                            )
                        }
                    }
                }
                else -> {}
            }
        }

        // Text Tools Output (Tutor, ELI5, Code, Study Plan, Summarizer)
        if (selectedTool != "QUIZ" && selectedTool != "FLASHCARDS") {
            when (learningAiState) {
                is AiTaskState.Loading -> item { AiLoadingCard("Generating personalized explanation...") }
                is AiTaskState.Error -> item { AiErrorBanner(learningAiState.message) }
                is AiTaskState.Success -> {
                    item {
                        GlassCard(borderColor = CareerTheme.colors.cyan.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge("GEMINI AI OUTPUT", CareerTheme.colors.cyan)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { clipboard.setText(AnnotatedString(learningAiState.data)) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy AI output")
                                    }
                                    OutlinedButton(onClick = {
                                        val type = when (selectedTool) {
                                            "STUDY_PLAN" -> LearningItemType.STUDY_PLAN
                                            "SUMMARIZER" -> LearningItemType.SUMMARY
                                            else -> LearningItemType.BOOKMARK
                                        }
                                        onSaveActivity(inputPrompt.take(60), selectedCategory, type, learningAiState.data, 100)
                                    }) {
                                        Icon(Icons.Rounded.BookmarkAdd, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Bookmark")
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(learningAiState.data, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                else -> {}
            }
        }

        // Saved Learning History & Bookmarks
        item {
            SectionHeader("Learning History & Bookmarks", "${learningItems.size} saved items")
        }
        itemsIndexed(learningItems, key = { idx, item -> item.id.ifBlank { "learn_${idx}_${item.title}" } }) { _, item ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    StatusBadge(LearningItemType.fromRaw(item.itemType).label, CareerTheme.colors.violet)
                }
                Spacer(Modifier.height(4.dp))
                Text(item.content, style = MaterialTheme.typography.bodySmall, color = CareerTheme.colors.textSecondary, maxLines = 3)
            }
        }
    }
}
