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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.domain.OfflineStemAiEngine
import com.ethiostem.bridge.util.TextbookOcrHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var response by remember { mutableStateOf(OfflineStemAiEngine.askQuestion("")) }
    var isScanning by remember { mutableStateOf(false) }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }
    val quickPrompts = listOf("Velocity", "Mitochondria", "Ohm's Law", "pH Scale", "Scalar", "ATP")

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
                    query = scannedText
                    response = OfflineStemAiEngine.askQuestion(scannedText)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Scan Physical Textbook Button
            FilledTonalButton(
                onClick = {
                    val newUri = TextbookOcrHelper.createTempImageUri(context)
                    pendingImageUri = newUri
                    cameraLauncher.launch(newUri)
                },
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
                onValueChange = {
                    query = it
                    response = OfflineStemAiEngine.askQuestion(it)
                },
                label = { Text("Scanned or typed English STEM text") },
                placeholder = { Text("e.g., What is mitochondria or pH scale?") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
                            response = OfflineStemAiEngine.askQuestion("")
                        }) {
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
                        onClick = {
                            query = sample
                            response = OfflineStemAiEngine.askQuestion(sample)
                        },
                        label = { Text(sample) }
                    )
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
