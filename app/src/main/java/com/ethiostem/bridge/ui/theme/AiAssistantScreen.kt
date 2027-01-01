package com.ethiostem.bridge.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.domain.ChatMessage
import com.ethiostem.bridge.domain.ChatSender
import com.ethiostem.bridge.domain.GeminiCloudAiHelper
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.TextbookOcrHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }

    val listState = rememberLazyListState()

    val initialWelcome = remember {
        ChatMessage(
            sender = ChatSender.AI,
            title = "Gemini AI Assistant 👋",
            textEn = "Hello! I am your online Gemini AI Tutor powered by Google generative AI. Ask me any science, math, or general question, or scan a textbook page with your camera!",
            subject = "Gemini Cloud AI",
            isOfficialCurriculum = true
        )
    }

    var messages by remember { mutableStateOf(listOf(initialWelcome)) }

    val quickPrompts = remember {
        listOf("Explain Photosynthesis", "Newton's Laws", "Ohm's Law formula", "What is quantum physics?", "Solve 2x + 5 = 15")
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun submitQuery(userText: String, isScanned: Boolean = false) {
        val trimmed = userText.trim()
        if (trimmed.isBlank()) return

        focusManager.clearFocus()

        if (!GeminiCloudAiHelper.isOnline(context)) {
            Toast.makeText(context, "No internet connection. Please check your network.", Toast.LENGTH_SHORT).show()
            return
        }

        val userMsg = ChatMessage(
            sender = ChatSender.USER,
            textEn = if (isScanned) "📸 Scanned Textbook Page:\n\"$trimmed\"" else trimmed,
            title = if (isScanned) "Scanned Page" else "Question"
        )

        messages = messages + userMsg
        query = ""
        isGenerating = true

        coroutineScope.launch {
            val cloudResult = GeminiCloudAiHelper.generateCloudExplanation(context, trimmed, chatHistory = messages)
            isGenerating = false

            if (cloudResult.isSuccess) {
                val aiText = cloudResult.getOrNull().orEmpty()
                val aiMsg = ChatMessage(
                    sender = ChatSender.AI,
                    title = "🤖 Gemini AI",
                    textEn = aiText,
                    subject = "Cloud Generative AI"
                )
                messages = messages + aiMsg
            } else {
                val err = cloudResult.exceptionOrNull()?.localizedMessage ?: "Failed to generate response."
                val errorMsg = ChatMessage(
                    sender = ChatSender.AI,
                    title = "Gemini Connection Error",
                    textEn = "⚠️ $err\nPlease check your internet connection.",
                    subject = "Error"
                )
                messages = messages + errorMsg
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingImageUri
        if (success && uri != null) {
            TextbookOcrHelper.extractTextFromUri(
                context = context,
                imageUri = uri,
                onSuccess = { scannedText ->
                    submitQuery(scannedText, isScanned = true)
                },
                onError = { errorMsg ->
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmIvoryBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = VioletPrimary,
                            backgroundColor = LavenderSelected,
                            size = 34.dp,
                            iconSize = 18.dp,
                            cornerRadius = 10.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Gemini AI Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkPlumText
                            )
                            Text(
                                text = "Online Generative AI • Cloud",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintText
                            )
                        }
                    }
                },
                actions = {
                    if (messages.size > 1) {
                        IconButton(onClick = { messages = listOf(initialWelcome) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear Chat",
                                tint = PeachText
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            // Chat Messages Thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 14.dp)
            ) {
                item {
                    HeroGradientCard(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = "GEMINI 3.5 FLASH LITE",
                                    containerColor = CoralHighlight.copy(alpha = 0.2f),
                                    contentColor = CoralHighlight
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Scan Textbook or Ask Anything",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Button(
                                onClick = {
                                    try {
                                        val newUri = TextbookOcrHelper.createTempImageUri(context)
                                        pendingImageUri = newUri
                                        cameraLauncher.launch(newUri)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, e.localizedMessage ?: "Camera error", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CoralHighlight,
                                    contentColor = DarkPlumText
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    ChatMessageBubble(msg)
                }

                if (isGenerating) {
                    item {
                        Surface(
                            color = PeachSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PeachBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(strokeWidth = 2.dp, color = PeachText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Gemini is thinking...", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = PeachText)
                            }
                        }
                    }
                }
            }

            // Quick Prompt Suggestions
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { sample ->
                    SuggestionChip(
                        onClick = { submitQuery(sample) },
                        label = { Text(sample, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = StandardCardWhite,
                            labelColor = DarkPlumText
                        ),
                        border = BorderStroke(1.dp, SubtleBorder)
                    )
                }
            }

            // Composer Input Bar
            Surface(
                color = StandardCardWhite,
                tonalElevation = 2.dp,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Ask Gemini anything...", style = MaterialTheme.typography.bodyMedium) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submitQuery(query) }),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = WarmIvoryBackground,
                            unfocusedContainerColor = WarmIvoryBackground
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { submitQuery(query) },
                        enabled = query.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (query.isNotBlank()) VioletPrimary else WarmIvoryElevated)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = if (query.isNotBlank()) Color.White else MutedPlumGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(msg: ChatMessage) {
    if (msg.sender == ChatSender.USER) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                color = VioletPrimary,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Text(
                    text = msg.textEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Surface(
                color = StandardCardWhite,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
                border = BorderStroke(1.dp, SubtleBorder),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = msg.subject.uppercase(),
                            containerColor = MintSurface,
                            contentColor = MintText
                        )
                    }

                    if (msg.title.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = msg.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPlumText
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = msg.textEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkPlumText
                    )
                }
            }
        }
    }
}
