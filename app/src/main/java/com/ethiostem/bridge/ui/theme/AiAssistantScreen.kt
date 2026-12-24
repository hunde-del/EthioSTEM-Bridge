package com.ethiostem.bridge.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

    val quickPrompts = listOf("Velocity", "Mitochondria", "Ohm's Law", "pH Scale", "Scalar", "ATP")

    fun processQueryHybrid(text: String, isScanned: Boolean = false) {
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
                    Toast.makeText(context, "Offline Neural Model imported successfully!", Toast.LENGTH_LONG).show()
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
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = VioletPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Assistant & Scanner",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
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
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // 1. Scan Entry Hero Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CoralHighlight.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "TEXTBOOK CAMERA OCR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CoralHighlight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = CoralHighlight
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Scan Physical Textbook Page",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Capture any page or formula for instant bilingual explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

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
                        enabled = !isScanning,
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isScanning) "Reading Textbook Page..." else "Scan Page with Camera",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Textbook-Check Reminder Chip / Banner
            Surface(
                color = MintSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = MintText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Textbook Reminder: Always cross-reference AI explanations with your physical grade textbook for national exams.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MintText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 3. Question Composer (Input Box)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Ask a STEM question or enter textbook text") },
                placeholder = { Text("e.g. What is mitochondria or Ohm's Law?") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = VioletPrimary) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = {
                                query = ""
                                extractedText = null
                                processQueryHybrid("")
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = MutedPlumGray)
                            }
                        }
                        IconButton(onClick = { processQueryHybrid(query) }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = VioletPrimary)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VioletPrimary,
                    unfocusedBorderColor = SubtleBorder,
                    focusedContainerColor = StandardCardWhite,
                    unfocusedContainerColor = StandardCardWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Quick Sample Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPrompts) { sample ->
                    SuggestionChip(
                        onClick = { processQueryHybrid(sample) },
                        label = { Text(sample, style = MaterialTheme.typography.labelMedium) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = StandardCardWhite,
                            labelColor = DarkPlumText
                        ),
                        border = BorderStroke(1.dp, SubtleBorder)
                    )
                }
            }

            // 5. Extracted-Text Excerpt Card (if scanned)
            if (extractedText != null) {
                Surface(
                    color = StandardCardWhite,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Extracted Textbook Excerpt:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MutedPlumGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = extractedText.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkPlumText
                        )
                    }
                }
            }

            // 6. On-Device Neural Model Card (if available)
            if (isGeneratingNeural || neuralSummary != null) {
                Surface(
                    color = PeachSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "On-Device Neural AI Tutor",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = PeachText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (isGeneratingNeural) {
                            LinearProgressIndicator(color = PeachText, modifier = Modifier.fillMaxWidth())
                        } else {
                            Text(
                                text = neuralSummary.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PeachText
                            )
                        }
                    }
                }
            }

            // 7. Lavender Explanation Card (Bilingual Response)
            Surface(
                color = LavenderSelected,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(
                        color = VioletPrimary,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = response.relatedSubject.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = response.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = response.answerEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkPlumText
                    )

                    HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "አማርኛ (Amharic Explanation)",
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = response.answerAm,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkPlumText
                    )

                    HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "Afaan Oromoo (Oromo Explanation)",
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = response.answerOm,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkPlumText
                    )
                }
            }
        }
    }
}
