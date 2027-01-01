package com.ethiostem.bridge.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.BilingualSection
import com.ethiostem.bridge.data.GlossaryTerm
import com.ethiostem.bridge.data.StemChapter
import com.ethiostem.bridge.ui.theme.*

@Composable
fun ChapterHeaderCard(
    chapter: StemChapter,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    val style = subjectStyleFor(chapter.subject)

    ElevatedPlumCard(cornerRadius = 22.dp, elevation = 3.dp) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "GRADE ${chapter.grade} • ${chapter.subject.uppercase()}",
                    containerColor = style.surface,
                    contentColor = style.accent,
                    leadingIcon = style.icon
                )
                FilledTonalIconButton(
                    onClick = onToggleBookmark,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isBookmarked) LavenderSelected else WarmIvoryBackground,
                        contentColor = if (isBookmarked) VioletPrimary else MutedPlumGray
                    )
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark chapter"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = chapter.titleEn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = DarkPlumText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${chapter.titleAm} • ${chapter.titleOm}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPlumGray
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "${chapter.sections.size} sections",
                    containerColor = WarmIvoryBackground,
                    contentColor = MutedPlumGray
                )
                StatusPill(
                    text = "${chapter.glossary.size} key terms",
                    containerColor = WarmIvoryBackground,
                    contentColor = MutedPlumGray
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
    Surface(
        color = WarmIvoryElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MotherTongue.entries.forEach { lang ->
                val selected = selectedLang == lang
                val bgColor by animateColorAsState(
                    targetValue = if (selected) StandardCardWhite else Color.Transparent,
                    animationSpec = tween(200),
                    label = "lang_pill_bg"
                )
                Surface(
                    onClick = { onLangSelected(lang) },
                    color = bgColor,
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = if (selected) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (lang) {
                                MotherTongue.ENGLISH -> "English"
                                MotherTongue.AMHARIC -> "አማርኛ"
                                MotherTongue.AFAAN_OROMO -> "Afaan Oromo"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) VioletPrimary else MutedPlumGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlumFormulaBand(
    formulaTitle: String = "Essential Formula",
    formulaEquation: String = "V = I × R",
    formulaDetails: String = "Voltage (V) = Electric Current (A) × Resistance (Ω)",
    modifier: Modifier = Modifier
) {
    HeroGradientCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Functions,
                    contentDescription = null,
                    tint = CoralHighlight,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formulaTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CoralHighlight
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formulaEquation,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formulaDetails,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f)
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
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // 1. English Excerpt Card
        ElevatedPlumCard(cornerRadius = 18.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp)) {
                StatusPill(
                    text = "ENGLISH TEXTBOOK",
                    containerColor = WarmIvoryBackground,
                    contentColor = MutedPlumGray
                )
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
                    color = DarkPlumText
                )
            }
        }

        // 2. Bilingual Local Explanation Card (smooth crossfade when language changes)
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, LavenderBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = selectedLang,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                label = "lang_explanation_swap"
            ) { lang ->
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (lang) {
                                MotherTongue.AMHARIC -> "አማርኛ ማብራሪያ"
                                MotherTongue.AFAAN_OROMO -> "Ibsa Afaan Oromoo"
                                MotherTongue.ENGLISH -> "Key Takeaway"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = VioletPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (lang) {
                            MotherTongue.AMHARIC -> section.explanationAm
                            MotherTongue.AFAAN_OROMO -> section.explanationOm
                            MotherTongue.ENGLISH -> section.keyTakeawayEn
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = DarkPlumText
                    )
                }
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
        border = BorderStroke(1.dp, PeachBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = null,
                    tint = PeachText,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "WORKED EXAMPLE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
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

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = Color.White.copy(alpha = 0.72f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Step-by-step solution",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PeachText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = solutionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = explanationAm,
                        style = MaterialTheme.typography.bodySmall,
                        color = PeachText
                    )
                }
            }
        }
    }
}

@Composable
fun GlossaryCard(term: GlossaryTerm, selectedLang: MotherTongue) {
    ElevatedPlumCard(cornerRadius = 16.dp, elevation = 1.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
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
                    StatusPill(
                        text = translation,
                        containerColor = LavenderSelected,
                        contentColor = VioletPrimary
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
