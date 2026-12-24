package com.ethiostem.bridge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.BilingualSection
import com.ethiostem.bridge.data.GlossaryTerm
import com.ethiostem.bridge.data.StemChapter
import com.ethiostem.bridge.ui.theme.*

@Composable
fun ChapterHeaderCard(
    chapter: StemChapter,
    progress: Float = 0.70f,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    Surface(
        color = StandardCardWhite,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = LavenderSelected,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "GRADE ${chapter.grade} • ${chapter.subject.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = VioletPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark Chapter",
                        tint = VioletPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = chapter.titleEn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${chapter.titleAm} • ${chapter.titleOm}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPlumGray
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Line
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Chapter Progress", style = MaterialTheme.typography.labelSmall, color = MutedPlumGray)
                    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = VioletPrimary)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = VioletPrimary,
                    trackColor = SubtleBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}

@Composable
fun SegmentedLanguageSelector(
    selectedLang: MotherTongue,
    onLangSelected: (MotherTongue) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        MotherTongue.entries.forEachIndexed { index, lang ->
            SegmentedButton(
                selected = selectedLang == lang,
                onClick = { onLangSelected(lang) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = MotherTongue.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = LavenderSelected,
                    activeContentColor = VioletPrimary,
                    inactiveContainerColor = StandardCardWhite,
                    inactiveContentColor = MutedPlumGray
                )
            ) {
                Text(
                    text = when (lang) {
                        MotherTongue.ENGLISH -> "English"
                        MotherTongue.AMHARIC -> "አማርኛ"
                        MotherTongue.AFAAN_OROMO -> "Afaan Oromo"
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = MaterialTheme.typography.labelLarge.fontSize
                )
            }
        }
    }
}

@Composable
fun PlumFormulaBand(
    formulaTitle: String = "Essential Formula",
    formulaEquation: String = "V = I × R  (Voltage = Current × Resistance)",
    formulaDetails: String = "Where V = Potential Difference (Volts), I = Electric Current (Amperes A), R = Resistance (Ohms Ω)",
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Functions,
                    contentDescription = null,
                    tint = CoralHighlight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formulaTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CoralHighlight
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formulaEquation,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formulaDetails,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun BilingualSectionCard(
    section: BilingualSection,
    selectedLang: MotherTongue
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // 1. English Excerpt Card (Always visible alongside)
        Surface(
            color = StandardCardWhite,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Surface(
                    color = WarmIvoryBackground,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "ENGLISH TEXTBOOK EXCERPT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MutedPlumGray,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = section.headingEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = section.bodyEn,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = MaterialTheme.typography.bodyLarge.fontSize * 1.45f,
                    color = DarkPlumText
                )
            }
        }

        // 2. Lavender Local Language Explanation Card
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (selectedLang) {
                            MotherTongue.AMHARIC -> "አማርኛ ማብራሪያ (Amharic Explanation)"
                            MotherTongue.AFAAN_OROMO -> "Ibsa Afaan Oromootiin (Oromo Explanation)"
                            MotherTongue.ENGLISH -> "English Key Explanation"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (selectedLang) {
                        MotherTongue.AMHARIC -> section.explanationAm
                        MotherTongue.AFAAN_OROMO -> section.explanationOm
                        MotherTongue.ENGLISH -> section.keyTakeawayEn
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = MaterialTheme.typography.bodyLarge.fontSize * 1.45f,
                    fontWeight = FontWeight.Medium,
                    color = DarkPlumText
                )
            }
        }
    }
}

@Composable
fun PeachWorkedExampleCard(
    problemEn: String = "Calculate the electric current (I) passing through a resistor of R = 10 Ω connected across a voltage source of V = 20 V.",
    solutionEn: String = "Using Ohm's Law: I = V / R\nI = 20 V / 10 Ω = 2.0 Amperes (A)",
    explanationAm: String = "በኦህም ህግ መሰረት፡ ፍሰት I = V / R = 20 / 10 = 2.0 ኤምፒየር ይሆናል።",
    modifier: Modifier = Modifier
) {
    Surface(
        color = PeachSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = null,
                    tint = PeachText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WORKED EXAMPLE",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = PeachText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = problemEn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = PeachText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = Color.White.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Step-by-step Solution:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PeachText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = solutionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PeachText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = explanationAm,
                        style = MaterialTheme.typography.bodySmall,
                        color = PeachText.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
fun GlossaryCard(term: GlossaryTerm, selectedLang: MotherTongue) {
    Surface(
        color = StandardCardWhite,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = term.termEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )
                val translation = when (selectedLang) {
                    MotherTongue.AMHARIC -> term.termAm
                    MotherTongue.AFAAN_OROMO -> term.termOm
                    MotherTongue.ENGLISH -> ""
                }
                if (translation.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• $translation",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = VioletPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = term.definitionEn,
                style = MaterialTheme.typography.bodySmall,
                color = DarkPlumText
            )
            val defTranslation = when (selectedLang) {
                MotherTongue.AMHARIC -> term.definitionAm
                MotherTongue.AFAAN_OROMO -> term.definitionOm
                MotherTongue.ENGLISH -> ""
            }
            if (defTranslation.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = defTranslation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedPlumGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
