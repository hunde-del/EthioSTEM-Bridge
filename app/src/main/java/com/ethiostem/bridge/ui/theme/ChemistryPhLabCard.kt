package com.ethiostem.bridge.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*
import java.util.Locale

@Composable
fun ChemistryPhLabCard(modifier: Modifier = Modifier) {
    var phValue by remember { mutableFloatStateOf(7.0f) }

    val solutionColor by animateColorAsState(
        targetValue = when {
            phValue < 3.0f -> Color(0xFFE53935) // Strong Acid (Red)
            phValue < 6.5f -> Color(0xFFFFB300) // Weak Acid (Amber)
            phValue <= 7.5f -> Color(0xFF43A047) // Neutral (Green)
            phValue <= 11.0f -> Color(0xFF1E88E5) // Weak Base (Blue)
            else -> Color(0xFF8E24AA) // Strong Base (Purple)
        },
        label = "phColor"
    )

    val (classificationEn, classificationAm, classificationOm) = when {
        phValue < 6.5f -> Triple(
            "Acidic Solution (High H⁺ ions) — e.g., Lemon Juice, HCl",
            "አሲዳማ ውህድ (ከፍተኛ H⁺ አዮኖች) — ለምሳሌ፡ የሎሚ ጭማቂ፣ HCl",
            "Bulbulamii Asidii (Ayoonii H⁺ olaanaa) — fkn: Cuunfaa Loomii, HCl"
        )
        phValue <= 7.5f -> Triple(
            "Neutral Solution (Balanced H⁺ & OH⁻) — e.g., Pure Water",
            "ገለልተኛ ውህድ (የተመጣጠነ H⁺ እና OH⁻) — ለምሳሌ፡ ንጹህ ውሃ",
            "Bulbulamii Walaba/Neutral (H⁺ fi OH⁻ walqixa) — fkn: Bishaan Qulqulluu"
        )
        else -> Triple(
            "Basic / Alkaline Solution (High OH⁻ ions) — e.g., Soap, NaOH",
            "ቤዛዊ ውህድ (ከፍተኛ OH⁻ አዮኖች) — ለምሳሌ፡ ሳሙና፣ NaOH",
            "Bulbulamii Beezii/Alkaalaayinii (Ayoonii OH⁻ olaanaa) — fkn: Saamunaa, NaOH"
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Chemistry Beaker & pH Scale Card
        Surface(
            color = PeachSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PeachText.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Acid-Base pH Scale Experiment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PeachText
                )

                // Live Beaker Solution Indicator Box
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(solutionColor)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "pH %.1f", phValue),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = if (phValue < 6.5f) "ACIDIC" else if (phValue <= 7.5f) "NEUTRAL" else "BASIC / ALKALINE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                // 0 to 14 Scale Bar Indicator
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0 (Acid)", style = MaterialTheme.typography.labelSmall, color = PeachText, fontWeight = FontWeight.Bold)
                        Text("7 (Neutral)", style = MaterialTheme.typography.labelSmall, color = PeachText, fontWeight = FontWeight.Bold)
                        Text("14 (Base)", style = MaterialTheme.typography.labelSmall, color = PeachText, fontWeight = FontWeight.Bold)
                    }

                    // 14 Color Blocks Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val phColors = listOf(
                            Color(0xFFE53935), Color(0xFFF4511E), Color(0xFFFB8C00), Color(0xFFFFB300),
                            Color(0xFFFDD835), Color(0xFFC0CA33), Color(0xFF7CB342), Color(0xFF43A047),
                            Color(0xFF00ACC1), Color(0xFF1E88E5), Color(0xFF3949AB), Color(0xFF5E35B1),
                            Color(0xFF8E24AA), Color(0xFFD81B60)
                        )
                        phColors.forEachIndexed { idx, color ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(color)
                            )
                        }
                    }
                }

                // pH Slider
                Slider(
                    value = phValue,
                    onValueChange = { phValue = it },
                    valueRange = 0f..14f,
                    colors = SliderDefaults.colors(thumbColor = PeachText, activeTrackColor = PeachText)
                )

                // Sample Presets Buttons
                Text(
                    text = "Sample Presets:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PeachText
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { phValue = 2.0f },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PeachText),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Lemon (2.0)", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { phValue = 7.0f },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PeachText),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Water (7.0)", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { phValue = 13.0f },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PeachText),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Bleach (13.0)", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 2. Classification & Explanation Card
        Surface(
            color = StandardCardWhite,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Solution Properties:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )
                Text(text = classificationEn, style = MaterialTheme.typography.bodyMedium, color = DarkPlumText, fontWeight = FontWeight.SemiBold)
                HorizontalDivider(color = SubtleBorder)
                Text(text = "አማርኛ፦ $classificationAm", style = MaterialTheme.typography.bodySmall, color = MutedPlumGray)
                Text(text = "Afaan Oromoo፦ $classificationOm", style = MaterialTheme.typography.bodySmall, color = MutedPlumGray)
            }
        }
    }
}
