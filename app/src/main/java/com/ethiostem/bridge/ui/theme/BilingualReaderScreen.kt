package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.util.CurriculumPackHelper
import kotlinx.coroutines.launch

enum class MotherTongue(val label: String) {
    AMHARIC("አማርኛ"),
    AFAAN_OROMO("Afaan Oromo")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilingualReaderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var chapters by remember { mutableStateOf(OfflineStemRepository.loadFromAssets(context)) }
    var selectedChapter by remember { mutableStateOf(chapters.firstOrNull()) }
    var selectedLang by remember { mutableStateOf(MotherTongue.AMHARIC) }

    val packPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                CurriculumPackHelper.importJsonPackFromUri(context, uri)
                    .onSuccess {
                        val updated = OfflineStemRepository.reloadAll(context)
                        chapters = updated
                        selectedChapter = updated.lastOrNull()
                        Toast.makeText(context, "Subject pack imported (${updated.size} chapters)!", Toast.LENGTH_LONG).show()
                    }
                    .onFailure {
                        Toast.makeText(context, "Invalid JSON pack: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    val currentChapter = selectedChapter ?: return

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("EthioSTEM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { CurriculumPackHelper.shareChapterPack(context, listOf(currentChapter)) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Subject Pack")
                    }
                    IconButton(onClick = { packPickerLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Import Subject Pack")
                    }
                    FilterChip(
                        selected = true,
                        onClick = {
                            selectedLang = if (selectedLang == MotherTongue.AMHARIC) MotherTongue.AFAAN_OROMO else MotherTongue.AMHARIC
                        },
                        label = { Text(selectedLang.label) },
                        leadingIcon = { Icon(Icons.Default.Translate, contentDescription = "Switch Language", modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chapters) { chapter ->
                        FilterChip(
                            selected = chapter.id == currentChapter.id,
                            onClick = { selectedChapter = chapter },
                            label = { Text("G${chapter.grade} ${chapter.subject}") }
                        )
                    }
                }
            }
            item { ChapterHeaderCard(chapter = currentChapter, lang = selectedLang) }
            items(currentChapter.sections) { section -> BilingualSectionCard(section = section, lang = selectedLang) }
            item {
                Text("Key Scientific Terms", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            items(currentChapter.glossary) { term -> GlossaryCard(term = term, lang = selectedLang) }
        }
    }
}
