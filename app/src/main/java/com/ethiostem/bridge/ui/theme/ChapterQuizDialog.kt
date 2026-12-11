package com.ethiostem.bridge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethiostem.bridge.data.QuizQuestion
import com.ethiostem.bridge.data.StemChapter
import com.ethiostem.bridge.data.db.EthioStemDbHelper
import com.ethiostem.bridge.data.db.QuizResultModel
import com.ethiostem.bridge.util.QuizGenerator
import kotlinx.coroutines.launch

@Composable
fun ChapterQuizDialog(
    chapter: StemChapter,
    lang: MotherTongue,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dbHelper = remember { EthioStemDbHelper.getInstance(context) }

    val questions = remember(chapter) { QuizGenerator.generateQuestionsForChapter(chapter) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isSubmitted by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var isQuizCompleted by remember { mutableStateOf(false) }

    var pastResults by remember { mutableStateOf<List<QuizResultModel>>(emptyList()) }

    LaunchedEffect(chapter.id) {
        pastResults = dbHelper.getQuizResultsForChapter(chapter.id)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Title & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Chapter Self-Check Quiz",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = "${chapter.subject} • Grade ${chapter.grade}: ${chapter.titleEn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                HorizontalDivider()

                if (questions.isEmpty()) {
                    Text(
                        text = "No self-check questions available for this chapter yet.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (isQuizCompleted) {
                    // Quiz Result Screen
                    val percentage = (score * 100) / questions.size
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (percentage >= 60) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (percentage >= 60) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Quiz Completed!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Your Score: $score / ${questions.size} ($percentage%)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (percentage >= 60) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Text(
                                text = if (percentage >= 80) "🎉 Excellent understanding of STEM concepts!"
                                else if (percentage >= 60) "👍 Good job! Review key terms for higher score."
                                else "📚 Keep reading the chapter and try again!",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    // Past Attempts List
                    if (pastResults.isNotEmpty()) {
                        Text(
                            text = "Past Quiz Attempts:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        pastResults.take(3).forEach { res ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Score: ${res.score}/${res.totalQuestions} (${res.percentage}%)")
                                    Text(
                                        text = if (res.percentage >= 60) "Passed" else "Needs Review",
                                        fontWeight = FontWeight.Bold,
                                        color = if (res.percentage >= 60) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            currentQuestionIndex = 0
                            selectedOptionIndex = null
                            isSubmitted = false
                            score = 0
                            isQuizCompleted = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retake Quiz", fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Active Question Screen
                    val currentQuestion = questions[currentQuestionIndex]

                    LinearProgressIndicator(
                        progress = { (currentQuestionIndex + 1).toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Question ${currentQuestionIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = currentQuestion.questionEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val questionLangText = if (lang == MotherTongue.AMHARIC) currentQuestion.questionAm else currentQuestion.questionOm
                    if (questionLangText.isNotBlank()) {
                        Text(
                            text = questionLangText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Options List
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val options = currentQuestion.optionsEn
                        options.forEachIndexed { optIdx, optionText ->
                            val isCorrect = optIdx == currentQuestion.correctOptionIndex
                            val isSelected = optIdx == selectedOptionIndex

                            val containerColor = when {
                                !isSubmitted -> if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                isCorrect -> Color(0xFFC8E6C9) // Green for correct answer
                                isSelected -> Color(0xFFFFCDD2) // Red for wrong selected answer
                                else -> MaterialTheme.colorScheme.surface
                            }

                            OutlinedCard(
                                onClick = {
                                    if (!isSubmitted) {
                                        selectedOptionIndex = optIdx
                                    }
                                },
                                colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${('A' + optIdx)}. ",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // Immediate Answer Feedback / Explanation
                    if (isSubmitted) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "💡 Explanation:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentQuestion.explanationEn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (lang == MotherTongue.AMHARIC) currentQuestion.explanationAm else currentQuestion.explanationOm,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Submit / Next Question Button
                    Button(
                        onClick = {
                            if (!isSubmitted) {
                                if (selectedOptionIndex != null) {
                                    isSubmitted = true
                                    if (selectedOptionIndex == currentQuestion.correctOptionIndex) {
                                        score++
                                    }
                                }
                            } else {
                                if (currentQuestionIndex < questions.size - 1) {
                                    currentQuestionIndex++
                                    selectedOptionIndex = null
                                    isSubmitted = false
                                } else {
                                    // Complete Quiz & Save Result to Database
                                    isQuizCompleted = true
                                    val finalScore = score
                                    val total = questions.size
                                    val pct = (finalScore * 100) / total
                                    scope.launch {
                                        dbHelper.insertQuizResult(
                                            QuizResultModel(
                                                chapterId = chapter.id,
                                                subject = chapter.subject,
                                                score = finalScore,
                                                totalQuestions = total,
                                                percentage = pct
                                            )
                                        )
                                        pastResults = dbHelper.getQuizResultsForChapter(chapter.id)
                                    }
                                }
                            }
                        },
                        enabled = selectedOptionIndex != null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (!isSubmitted) "Submit Answer"
                            else if (currentQuestionIndex < questions.size - 1) "Next Question →"
                            else "View Final Score",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
