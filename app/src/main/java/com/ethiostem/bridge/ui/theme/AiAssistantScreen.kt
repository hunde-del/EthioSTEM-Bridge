package com.ethiostem.bridge.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.domain.LocalNeuralLlmHelper
import com.ethiostem.bridge.domain.OfflineStemAiEngine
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
    var response by remember { mutableStateOf(OfflineStemAiEngine.askQuestion("")) }
    var neuralSummary by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var isGeneratingNeural by remember { mutableStateOf(false) }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }
    var neuralJob by remember { mutableStateOf<Job?>(null) }
    val quickPrompts = listOf("Velocity", "Mitochondria", "Ohm's Law", "pH Scale", "Scalar", "ATP")

    fun processQueryHybrid(text: String) {
        neuralJob?.cancel()
        query = text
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

    // File Picker for Local Gemma .task Model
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
                    Toast.makeText(
                        context,
                        "Offline Neural Model imported successfully!",
                        Toast.LENGTH_LONG
                    ).show()
                    if (query.isNotBlank()) {
                        processQueryHybrid(query)
                    }
                }.onFailure { error ->
                    Toast.makeText(
                        context,
                        "Import failed: ${error.localizedMessage ?: "Unknown error"}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // High-Resolution Camera Launcher for Offline Textbook OCR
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
                    processQueryHybrid(scannedText)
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
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Offline AI & Scanner",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Device RAM & Hybrid AI Status Banner + Model Import Picker
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (aiStatus.supportsNeuralLlm && isModelImported) {
                                "Neural AI Ready (Offline Gemma Model Active)"
                            } else {
                                aiStatus.statusLabel
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    if (aiStatus.supportsNeuralLlm && !isModelImported) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                try {
                                    modelPickerLauncher.launch(arrayOf("*/*"))
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        e.localizedMessage ?: "Unable to open file picker",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            enabled = !isImportingModel,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = "Import AI Model",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isImportingModel) {
                                    "Importing Model File..."
                                } else {
                                    "Import Gemma (.task) Offline Model"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Scan Physical Textbook Button
            FilledTonalButton(
                onClick = {
                    try {
                        val newUri = TextbookOcrHelper.createTempImageUri(context)
                        pendingImageUri = newUri
                        cameraLauncher.launch(newUri)
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            e.localizedMessage ?: "Unable to open camera",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                enabled = !isScanning,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Scan Textbook")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isScanning) "Reading Textbook Text..." else "Scan English Textbook Page (HD OCR)",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Search / Scanned Text Input
            OutlinedTextField(
                value = query,
                onValueChange = { processQueryHybrid(it) },
                label = { Text("Scanned or typed English STEM text") },
                placeholder = { Text("e.g., What is mitochondria or pH scale?") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { processQueryHybrid("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Quick Sample Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPrompts) { sample ->
                    SuggestionChip(
                        onClick = { processQueryHybrid(sample) },
                        label = { Text(sample) }
                    )
                }
            }

            // Optional Neural LLM Card (Shown when Gemma .task model is active)
            if (isGeneratingNeural || neuralSummary != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "On-Device Neural AI Tutor",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (isGeneratingNeural) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        } else {
                            Text(
                                text = neuralSummary.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // AI Bilingual Result Card
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(response.relatedSubject) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = response.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = response.answerEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = "አማርኛ (Amharic)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = response.answerAm,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = "Afaan Oromoo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = response.answerOm,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}