package com.ethiostem.bridge.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
            shape = RoundedCornerShape(24.dp),
            color = WarmIvoryBackground,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .fillMaxHeight(0.88f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 10.dp, top = 16.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconBadge(
                            icon = Icons.Rounded.Quiz,
                            tint = VioletPrimary,
                            backgroundColor = LavenderSelected,
                            size = 38.dp,
                            iconSize = 20.dp,
                            cornerRadius = 11.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Self-Check Quiz",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkPlumText
                            )
                            Text(
                                text = "Grade ${chapter.grade} • ${chapter.subject}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedPlumGray
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close quiz", tint = DarkPlumText)
                    }
                }

                HorizontalDivider(color = SubtleBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (questions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No self-check questions are available for this unit yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedPlumGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (isQuizCompleted) {
                        val percentage = (score * 100) / questions.size
                        val passed = percentage >= 60
                        val scoreRingColor = if (passed) MintText else PeachText
                        val animatedSweep by animateFloatAsState(
                            targetValue = percentage / 100f,
                            animationSpec = tween(700),
                            label = "quiz_score_ring"
                        )

                        Surface(
                            color = if (passed) MintSurface else PeachSurface,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, if (passed) MintBorder else PeachBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(104.dp)
                                ) {
                                    CircularProgressIndicator(
                                        progress = { animatedSweep },
                                        color = scoreRingColor,
                                        trackColor = Color.White.copy(alpha = 0.6f),
                                        strokeWidth = 9.dp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$percentage%",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = scoreRingColor
                                        )
                                        Text(
                                            text = "$score/${questions.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkPlumText
                                        )
                                    }
                                }

                                Text(
                                    text = if (percentage >= 80) "Outstanding mastery!"
                                    else if (passed) "Great work!"
                                    else "Keep practicing!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkPlumText
                                )

                                Text(
                                    text = if (percentage >= 80) "You have a strong grasp of this unit's concepts."
                                    else if (passed) "Review any missed terms to reach 100%."
                                    else "Re-read the bilingual explanations and try again.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkPlumText.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (pastResults.isNotEmpty()) {
                            Text(
                                text = "Recent Attempts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                            pastResults.take(3).forEachIndexed { idx, res ->
                                ElevatedPlumCard(cornerRadius = 14.dp, elevation = 1.dp) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (idx == 0) "Latest attempt • ${res.score}/${res.totalQuestions}"
                                            else "Attempt • ${res.score}/${res.totalQuestions}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DarkPlumText
                                        )
                                        StatusPill(
                                            text = if (res.percentage >= 60) "${res.percentage}% • Passed" else "${res.percentage}% • Review",
                                            containerColor = if (res.percentage >= 60) MintSurface else PeachSurface,
                                            contentColor = if (res.percentage >= 60) MintText else PeachText
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text("Done", fontWeight = FontWeight.Bold, color = DarkPlumText)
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
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retake Quiz", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        val currentQuestion = questions[currentQuestionIndex]

                        // Progress Header
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${currentQuestionIndex + 1} of ${questions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = VioletPrimary
                                )
                                Text(
                                    text = "Score: $score",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MutedPlumGray
                                )
                            }
                            SmoothProgressBar(
                                progress = (currentQuestionIndex + 1).toFloat() / questions.size,
                                color = VioletPrimary,
                                trackColor = SubtleBorder,
                                height = 7.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        AnimatedContent(
                            targetState = currentQuestionIndex,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                            label = "quiz_question_swap"
                        ) { qIdx ->
                            val q = questions[qIdx]
                            val localizedPrompt = when (lang) {
                                MotherTongue.AMHARIC -> q.questionAm
                                MotherTongue.AFAAN_OROMO -> q.questionOm
                                MotherTongue.ENGLISH -> ""
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Hero Question Card
                                HeroGradientCard(cornerRadius = 20.dp, contentPadding = PaddingValues(18.dp)) {
                                    Column {
                                        StatusPill(
                                            text = "SELF-CHECK",
                                            containerColor = CoralHighlight.copy(alpha = 0.2f),
                                            contentColor = CoralHighlight
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = q.questionEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        if (localizedPrompt.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = localizedPrompt,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.86f)
                                            )
                                        }
                                    }
                                }

                                // Options (shows English + local translation subtly when relevant)
                                val localOptions = when (lang) {
                                    MotherTongue.AMHARIC -> q.optionsAm
                                    MotherTongue.AFAAN_OROMO -> q.optionsOm
                                    MotherTongue.ENGLISH -> emptyList()
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    q.optionsEn.forEachIndexed { optIdx, optionText ->
                                        val isCorrect = optIdx == q.correctOptionIndex
                                        val isSelected = optIdx == selectedOptionIndex

                                        val targetBg = when {
                                            !isSubmitted -> if (isSelected) LavenderSelected else StandardCardWhite
                                            isCorrect -> MintSurface
                                            isSelected -> ErrorSurface
                                            else -> StandardCardWhite
                                        }
                                        val targetBorder = when {
                                            !isSubmitted -> if (isSelected) VioletPrimary else SubtleBorder
                                            isCorrect -> MintText
                                            isSelected -> ErrorText
                                            else -> SubtleBorder
                                        }
                                        val badgeBg = when {
                                            !isSubmitted -> if (isSelected) VioletPrimary else WarmIvoryBackground
                                            isCorrect -> MintText
                                            isSelected -> ErrorText
                                            else -> WarmIvoryBackground
                                        }
                                        val badgeFg = when {
                                            !isSubmitted && isSelected -> Color.White
                                            isSubmitted && (isCorrect || isSelected) -> Color.White
                                            else -> DarkPlumText
                                        }

                                        val animatedBg by animateColorAsState(targetBg, tween(200), label = "opt_bg")
                                        val animatedBorder by animateColorAsState(targetBorder, tween(200), label = "opt_border")

                                        InteractiveCard(
                                            onClick = { if (!isSubmitted) selectedOptionIndex = optIdx },
                                            containerColor = animatedBg,
                                            borderColor = animatedBorder,
                                            borderWidth = if (isSelected || (isSubmitted && isCorrect)) 1.5.dp else 1.dp,
                                            cornerRadius = 15.dp,
                                            elevation = 1.dp,
                                            contentPadding = PaddingValues(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(CircleShape)
                                                            .background(badgeBg)
                                                    ) {
                                                        Text(
                                                            text = ('A' + optIdx).toString(),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = badgeFg
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column {
                                                        Text(
                                                            text = optionText,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = if (isSelected || (isSubmitted && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                                            color = DarkPlumText
                                                        )
                                                        val localOpt = localOptions.getOrNull(optIdx)
                                                        if (!localOpt.isNullOrBlank() && localOpt != optionText) {
                                                            Text(
                                                                text = localOpt,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MutedPlumGray
                                                            )
                                                        }
                                                    }
                                                }
                                                if (isSubmitted && isCorrect) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Correct",
                                                        tint = MintText,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                } else if (isSubmitted && isSelected && !isCorrect) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Cancel,
                                                        contentDescription = "Incorrect",
                                                        tint = ErrorText,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Explanation Feedback Banner
                        if (isSubmitted) {
                            val isAnswerCorrect = selectedOptionIndex == currentQuestion.correctOptionIndex
                            Surface(
                                color = if (isAnswerCorrect) MintSurface else LavenderSelected,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, if (isAnswerCorrect) MintBorder else LavenderBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isAnswerCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = if (isAnswerCorrect) MintText else VioletPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isAnswerCorrect) "Correct! Explanation" else "Explanation",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isAnswerCorrect) MintText else VioletPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = currentQuestion.explanationEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DarkPlumText
                                    )
                                    val localExp = when (lang) {
                                        MotherTongue.AMHARIC -> currentQuestion.explanationAm
                                        MotherTongue.AFAAN_OROMO -> currentQuestion.explanationOm
                                        MotherTongue.ENGLISH -> ""
                                    }
                                    if (localExp.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = localExp,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedPlumGray,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Sticky Action Button
                if (questions.isNotEmpty() && !isQuizCompleted) {
                    val currentQuestion = questions[currentQuestionIndex]
                    Surface(
                        color = StandardCardWhite,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            HorizontalDivider(color = SubtleBorder)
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
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VioletPrimary,
                                    contentColor = Color.White,
                                    disabledContainerColor = SubtleBorder,
                                    disabledContentColor = MutedPlumGray
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp)
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = if (!isSubmitted) "Check answer"
                                    else if (currentQuestionIndex < questions.size - 1) "Next question"
                                    else "View final score",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
