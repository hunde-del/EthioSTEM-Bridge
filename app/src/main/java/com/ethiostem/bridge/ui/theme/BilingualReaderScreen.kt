package com.ethiostem.bridge.ui

import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.BilingualSection
import com.ethiostem.bridge.data.GlossaryTerm
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.data.StemChapter

enum class MotherTongue(val label: String) {
    AMHARIC("አማርኛ"),
    AFAAN_OROMO("Afaan Oromo")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilingualReaderScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val chapters = remember { OfflineStemRepository.loadFromAssets(context) }
    var selectedChapter by remember { mutableStateOf(chapters.firstOrNull()) }
    var selectedLang by remember { mutableStateOf(MotherTongue.AMHARIC) }

    val currentChapter = selectedChapter ?: return

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "EthioSTEM Bridge",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    FilterChip(
                        selected = true,
                        onClick = {
                            selectedLang = if (selectedLang == MotherTongue.AMHARIC) {
                                MotherTongue.AFAAN_OROMO
                            } else {
                                MotherTongue.AMHARIC
                            }
                        },
                        label = { Text(selectedLang.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = "Switch Language",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Chapter Selector Row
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

            // Chapter Title Header Card
            item {
                ChapterHeaderCard(chapter = currentChapter, lang = selectedLang)
            }

            // Bilingual Sections
            items(currentChapter.sections) { section ->
                BilingualSectionCard(section = section, lang = selectedLang)
            }

            // Key Glossary Section
            item {
                Text(
                    text = "Key Scientific Terms",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(currentChapter.glossary) { term ->
                GlossaryCard(term = term, lang = selectedLang)
            }
        }
    }
}

@Composable
private fun ChapterHeaderCard(chapter: StemChapter, lang: MotherTongue) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "GRADE ${chapter.grade} • ${chapter.subject.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = chapter.titleEn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (lang == MotherTongue.AMHARIC) chapter.titleAm else chapter.titleOm,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun BilingualSectionCard(section: BilingualSection, lang: MotherTongue) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = section.headingEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = section.bodyEn,
                style = MaterialTheme.typography.bodyMedium
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            Text(
                text = if (lang == MotherTongue.AMHARIC) "በአማርኛ ማብራሪያ" else "Ibsa Afaan Oromootiin",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (lang == MotherTongue.AMHARIC) section.explanationAm else section.explanationOm,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "💡 ${section.keyTakeawayEn}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun GlossaryCard(term: GlossaryTerm, lang: MotherTongue) {
    OutlinedCard(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "${term.termEn} — ${if (lang == MotherTongue.AMHARIC) term.termAm else term.termOm}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = term.definitionEn,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (lang == MotherTongue.AMHARIC) term.definitionAm else term.definitionOm,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
