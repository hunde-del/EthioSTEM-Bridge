package com.ethiostem.bridge.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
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
import com.ethiostem.bridge.domain.LocalNeuralLlmHelper
import com.ethiostem.bridge.domain.OfflineStemAiEngine
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.DeviceCapabilityHelper
import com.ethiostem.bridge.util.ModelFileHelper
import com.ethiostem.bridge.util.TextbookOcrHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val aiStatus = remember { DeviceCapabilityHelper.getDeviceAiStatus(context) }

    var isModelImported by remember { mutableStateOf(ModelFileHelper.isModelAvailable(context)) }
    var isImportingModel by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf("") }
    var extractedText by remember { mutableStateOf<String?>(null) }
    var response by remember { mutableStateOf(OfflineStemAiEngine.askQuestion("")) }
    var neuralSummary by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var isGeneratingNeural by remember { mutableStateOf(false) }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }
    var neuralJob by remember { mutableStateOf<Job?>(null) }

    val quickPrompts = remember {
        listOf("Velocity", "Mitochondria", "Ohm's Law", "pH Scale", "Scalar", "ATP")
    }

    fun processQueryHybrid(text: String, isScanned: Boolean = false) {
        focusManager.clearFocus()
        neuralJob?.cancel()
        query = text
        if (isScanned) {
            extractedText = text
        }
        response = OfflineStemAiEngine.askQuestion(text)
        neuralSummary = null

        if (text.isNotBlank() && LocalNeuralLlmHelper.isReady(context)) {
            isGeneratingNeural = true
            neuralJob = coroutineScope.launch {
                val result = LocalNeuralLlmHelper.generateStemExplanation(context, text)
                if (query == text) {
                    isGeneratingNeural = false
                    result.onSuccess { generated ->
                        neuralSummary = generated
                    }
                }
            }
        } else {
            isGeneratingNeural = false
        }
    }

    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isImportingModel = true
            coroutineScope.launch {
                val result = ModelFileHelper.importModelFromUri(context, uri)
                isImportingModel = false
                result.onSuccess {
                    LocalNeuralLlmHelper.close()
                    isModelImported = ModelFileHelper.isModelAvailable(context)
                    Toast.makeText(context, "Offline neural model imported!", Toast.LENGTH_LONG).show()
                    if (query.isNotBlank()) processQueryHybrid(query)
                }.onFailure { error ->
                    Toast.makeText(context, "Import failed: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingImageUri
        if (success && uri != null) {
            isScanning = true
            TextbookOcrHelper.extractTextFromUri(
                context = context,
                imageUri = uri,
                onSuccess = { scannedText ->
                    isScanning = false
                    processQueryHybrid(scannedText, isScanned = true)
                },
                onError = { errorMsg ->
                    isScanning = false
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
                        Text(
                            text = "AI Tutor & Scanner",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPlumText
                        )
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // 1. Scan Entry Hero Card
            HeroGradientCard(cornerRadius = 22.dp, contentPadding = PaddingValues(20.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "TEXTBOOK CAMERA OCR",
                            containerColor = CoralHighlight.copy(alpha = 0.2f),
                            contentColor = CoralHighlight
                        )
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = CoralHighlight,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Scan a textbook page",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Capture any English science paragraph for instant Amharic & Afaan Oromo explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            try {
                                val newUri = TextbookOcrHelper.createTempImageUri(context)
                                pendingImageUri = newUri
                                cameraLauncher.launch(newUri)
                            } catch (e: Exception) {
                                Toast.makeText(context, e.localizedMessage ?: "Camera unavailable", Toast.LENGTH_LONG).show()
                            }
                        },
                        enabled = !isScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralHighlight,
                            contentColor = DarkPlumText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = DarkPlumText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reading textbook page...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Page with Camera", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. Question Composer
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Ask about any STEM term or formula...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VioletPrimary) },
                trailingIcon = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    query = ""
                                    extractedText = null
                                    processQueryHybrid("")
                                }
                            ) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear", tint = MutedPlumGray)
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (query.isNotBlank()) VioletPrimary else WarmIvoryElevated)
                        ) {
                            IconButton(onClick = { processQueryHybrid(query) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Ask",
                                    tint = if (query.isNotBlank()) Color.White else MutedPlumGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { processQueryHybrid(query) }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VioletPrimary,
                    unfocusedBorderColor = SubtleBorder,
                    focusedContainerColor = StandardCardWhite,
                    unfocusedContainerColor = StandardCardWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Quick Prompt Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPrompts) { sample ->
                    val selected = query.equals(sample, ignoreCase = true)
                    SuggestionChip(
                        onClick = { processQueryHybrid(sample) },
                        label = {
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (selected) LavenderSelected else StandardCardWhite,
                            labelColor = if (selected) VioletPrimary else DarkPlumText
                        ),
                        border = BorderStroke(1.dp, if (selected) VioletPrimary else SubtleBorder)
                    )
                }
            }

            // 4. Extracted OCR Excerpt Card
            AnimatedVisibility(visible = extractedText != null) {
                ElevatedPlumCard(cornerRadius = 16.dp, elevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatusPill(
                            text = "SCANNED EXCERPT",
                            containerColor = WarmIvoryBackground,
                            contentColor = MutedPlumGray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = extractedText.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkPlumText
                        )
                    }
                }
            }

            // 5. On-Device Neural Model Output Card
            AnimatedVisibility(visible = isGeneratingNeural || neuralSummary != null) {
                Surface(
                    color = PeachSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, PeachBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "On-Device Neural Tutor",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = PeachText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (isGeneratingNeural) {
                            LinearProgressIndicator(
                                color = PeachText,
                                trackColor = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        } else {
                            Text(
                                text = neuralSummary.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkPlumText
                            )
                        }
                    }
                }
            }

            // 6. Bilingual Explanation Card
            Surface(
                color = LavenderSelected,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, LavenderBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = response,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(150)) },
                    label = "ai_response_swap"
                ) { resp ->
                    Column(modifier = Modifier.padding(18.dp)) {
                        StatusPill(
                            text = resp.relatedSubject.uppercase(),
                            containerColor = VioletPrimary,
                            contentColor = Color.White
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = resp.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPlumText
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = resp.answerEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkPlumText
                        )

                        HorizontalDivider(color = LavenderBorder, modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "አማርኛ • Amharic",
                            style = MaterialTheme.typography.labelLarge,
                            color = VioletPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = resp.answerAm,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkPlumText
                        )

                        HorizontalDivider(color = LavenderBorder, modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Afaan Oromoo • Oromo",
                            style = MaterialTheme.typography.labelLarge,
                            color = VioletPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = resp.answerOm,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkPlumText
                        )
                    }
                }
            }

            // 7. Device AI Status & Optional Neural Model Import Card (previously hidden!)
            ElevatedPlumCard(cornerRadius = 16.dp, elevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconBadge(
                            icon = Icons.Rounded.Memory,
                            tint = if (isModelImported) MintText else VioletPrimary,
                            backgroundColor = if (isModelImported) MintSurface else LavenderSelected,
                            size = 38.dp,
                            iconSize = 20.dp,
                            cornerRadius = 11.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isModelImported) "Neural Model Active" else "Offline AI Engine",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                            Text(
                                text = aiStatus.statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedPlumGray
                            )
                        }
                    }
                    if (aiStatus.supportsNeuralLlm && !isModelImported) {
                        TextButton(
                            onClick = { modelPickerLauncher.launch(arrayOf("*/*")) },
                            enabled = !isImportingModel
                        ) {
                            if (isImportingModel) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Import", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 8. Textbook Verification Note
            Surface(
                color = MintSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MintBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MintText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Tip: Always double-check AI explanations against your physical textbook when preparing for exams.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MintText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
