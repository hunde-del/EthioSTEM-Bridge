package com.ethiostem.bridge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethiostem.bridge.data.StemChapter
import com.ethiostem.bridge.data.db.EthioStemDbHelper
import com.ethiostem.bridge.data.db.QuizResultModel
import com.ethiostem.bridge.ui.theme.*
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
            shape = RoundedCornerShape(22.dp),
            color = WarmIvoryBackground,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.88f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Bar with Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = VioletPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Chapter Self-Check Quiz",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = DarkPlumText)
                    }
                }

                Text(
                    text = "${chapter.subject} • Grade ${chapter.grade}: ${chapter.titleEn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedPlumGray
                )

                HorizontalDivider(color = SubtleBorder)

                if (questions.isEmpty()) {
                    Text(
                        text = "No self-check questions available for this chapter yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedPlumGray
                    )
                } else if (isQuizCompleted) {
                    // Completed Results Screen
                    val percentage = (score * 100) / questions.size
                    Surface(
                        color = if (percentage >= 60) MintSurface else PeachSurface,
                        shape = RoundedCornerShape(18.dp),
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
                                tint = if (percentage >= 60) MintText else PeachText,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Quiz Completed!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                            Text(
                                text = "Your Score: $score / ${questions.size} ($percentage%)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (percentage >= 60) MintText else PeachText
                            )
                            Text(
                                text = if (percentage >= 80) "🎉 Excellent understanding of STEM concepts!"
                                else if (percentage >= 60) "👍 Good job! Review key terms for a higher score."
                                else "📚 Keep reading the chapter and try again!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkPlumText
                            )
                        }
                    }

                    if (pastResults.isNotEmpty()) {
                        Text(
                            text = "Past Quiz Attempts:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                        pastResults.take(3).forEach { res ->
                            Surface(
                                color = StandardCardWhite,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, SubtleBorder, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Score: ${res.score}/${res.totalQuestions} (${res.percentage}%)", style = MaterialTheme.typography.bodySmall, color = DarkPlumText)
                                    Text(
                                        text = if (res.percentage >= 60) "Passed" else "Needs Review",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (res.percentage >= 60) MintText else PeachText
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
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Retake Quiz", fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Active Question Screen
                    val currentQuestion = questions[currentQuestionIndex]

                    // Progress indicator
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Question ${currentQuestionIndex + 1} of ${questions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VioletPrimary
                            )
                            Text(
                                text = "${((currentQuestionIndex + 1) * 100) / questions.size}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MutedPlumGray
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (currentQuestionIndex + 1).toFloat() / questions.size },
                            color = VioletPrimary,
                            trackColor = SubtleBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }

                    // Deep-plum Question Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Surface(
                                color = CoralHighlight.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "SELF-CHECK QUESTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralHighlight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = currentQuestion.questionEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            val questionLangText = when (lang) {
                                MotherTongue.AMHARIC -> currentQuestion.questionAm
                                MotherTongue.AFAAN_OROMO -> currentQuestion.questionOm
                                MotherTongue.ENGLISH -> ""
                            }
                            if (questionLangText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = questionLangText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // Four Answer Rows (Lavender background for selected answer)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val options = currentQuestion.optionsEn
                        options.forEachIndexed { optIdx, optionText ->
                            val isCorrect = optIdx == currentQuestion.correctOptionIndex
                            val isSelected = optIdx == selectedOptionIndex

                            val containerColor = when {
                                !isSubmitted -> if (isSelected) LavenderSelected else StandardCardWhite
                                isCorrect -> MintSurface
                                isSelected -> PeachSurface
                                else -> StandardCardWhite
                            }

                            val borderColor = when {
                                !isSubmitted -> if (isSelected) VioletPrimary else SubtleBorder
                                isCorrect -> MintText
                                isSelected -> PeachText
                                else -> SubtleBorder
                            }

                            Surface(
                                onClick = {
                                    if (!isSubmitted) {
                                        selectedOptionIndex = optIdx
                                    }
                                },
                                color = containerColor,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (isSelected || (isSubmitted && isCorrect)) 2.dp else 1.dp,
                                        color = borderColor,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (isSelected) VioletPrimary else WarmIvoryBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${('A' + optIdx)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else DarkPlumText
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = DarkPlumText
                                    )
                                }
                            }
                        }
                    }

                    // Immediate Answer Explanation Feedback
                    if (isSubmitted) {
                        Surface(
                            color = LavenderSelected,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "💡 Explanation:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = VioletPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentQuestion.explanationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkPlumText
                                )
                            }
                        }
                    }

                    // Bottom "Check answer" / "Next question" Button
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
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(
                            text = if (!isSubmitted) "Check answer"
                            else if (currentQuestionIndex < questions.size - 1) "Next question →"
                            else "View Final Score",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
