package com.ethiostem.bridge.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private data class PhSamplePreset(val name: String, val ph: Float)

@Composable
fun ChemistryPhLabCard(modifier: Modifier = Modifier) {
    var phValue by remember { mutableFloatStateOf(7.0f) }

    val presets = remember {
        listOf(
            PhSamplePreset("Lemon", 2.0f),
            PhSamplePreset("Vinegar", 3.0f),
            PhSamplePreset("Coffee", 5.0f),
            PhSamplePreset("Water", 7.0f),
            PhSamplePreset("Soap", 10.0f),
            PhSamplePreset("Bleach", 13.0f)
        )
    }

    val phColors = remember {
        listOf(
            Color(0xFFD32F2F), Color(0xFFE64A19), Color(0xFFF57C00), Color(0xFFFFB300),
            Color(0xFFFDD835), Color(0xFFC0CA33), Color(0xFF7CB342), Color(0xFF43A047),
            Color(0xFF00ACC1), Color(0xFF1E88E5), Color(0xFF3949AB), Color(0xFF5E35B1),
            Color(0xFF8E24AA), Color(0xFFC2185B)
        )
    }

    val targetLiquidColor = remember(phValue) {
        phColors[phValue.toInt().coerceIn(0, phColors.lastIndex)]
    }

    val solutionColor by animateColorAsState(
        targetValue = targetLiquidColor,
        animationSpec = tween(320),
        label = "ph_liquid_color"
    )

    val reactivity = remember(phValue) { (abs(phValue - 7f) / 7f).coerceIn(0f, 1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "beaker_bubbles")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "meniscus_wave"
    )
    val bubbleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "bubble_rise"
    )

    val (badgeLabel, classificationEn, classificationAm, classificationOm) = when {
        phValue < 6.5f -> listOf(
            "ACIDIC",
            "Acidic solution — high H⁺ ion concentration (e.g., lemon juice, HCl).",
            "አሲዳማ ውህድ (ከፍተኛ H⁺ አዮኖች) — ለምሳሌ፡ የሎሚ ጭማቂ፣ HCl",
            "Bulbulamii Asidii (Ayoonii H⁺ olaanaa) — fkn: Cuunfaa Loomii, HCl"
        )
        phValue <= 7.5f -> listOf(
            "NEUTRAL",
            "Neutral solution — balanced H⁺ and OH⁻ ions (e.g., pure water).",
            "ገለልተኛ ውህድ (የተመጣጠነ H⁺ እና OH⁻) — ለምሳሌ፡ ንጹህ ውሃ",
            "Bulbulamii Walaba/Neutral (H⁺ fi OH⁻ walqixa) — fkn: Bishaan Qulqulluu"
        )
        else -> listOf(
            "BASIC / ALKALINE",
            "Basic solution — high OH⁻ ion concentration (e.g., soap, NaOH).",
            "ቤዛዊ ውህድ (ከፍተኛ OH⁻ አዮኖች) — ለምሳሌ፡ ሳሙና፣ NaOH",
            "Bulbulamii Beezii/Alkaalaayinii (Ayoonii OH⁻ olaanaa) — fkn: Saamunaa, NaOH"
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Glass Beaker & Universal Indicator Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 3.dp) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Science, contentDescription = null, tint = PeachText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "pH Indicator Beaker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    StatusPill(
                        text = badgeLabel,
                        containerColor = solutionColor.copy(alpha = 0.16f),
                        contentColor = solutionColor
                    )
                }

                // Animated Glass Beaker Visualization
                Surface(
                    color = WarmIvoryBackground,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Canvas(modifier = Modifier.size(width = 136.dp, height = 152.dp)) {
                            val w = size.width
                            val h = size.height
                            val bLeft = w * 0.16f
                            val bRight = w * 0.84f
                            val bTop = h * 0.12f
                            val bBottom = h * 0.90f
                            val liquidTop = h * 0.38f

                            // Liquid with gentle sinusoidal meniscus
                            val liquidPath = Path().apply {
                                moveTo(bLeft + 4f, bBottom - 10f)
                                lineTo(bLeft + 4f, liquidTop)
                                val steps = 18
                                for (i in 0..steps) {
                                    val t = i.toFloat() / steps
                                    val x = (bLeft + 4f) + t * (bRight - bLeft - 8f)
                                    val y = liquidTop + sin(wavePhase + t * 4.5f) * (2.5f + reactivity * 3.5f)
                                    lineTo(x, y)
                                }
                                lineTo(bRight - 4f, bBottom - 10f)
                                close()
                            }
                            drawPath(path = liquidPath, color = solutionColor.copy(alpha = 0.88f))

                            // Soft top surface sheen
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.2f),
                                topLeft = Offset(bLeft + 10f, liquidTop + 6f),
                                size = Size(12f, bBottom - liquidTop - 22f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )

                            // Rising reaction bubbles (more active near pH 0 or 14)
                            val bubbleSeeds = listOf(0.28f, 0.45f, 0.62f, 0.74f, 0.36f)
                            bubbleSeeds.forEachIndexed { idx, xFrac ->
                                val offsetP = (bubbleProgress + idx * 0.21f) % 1f
                                val bx = bLeft + (bRight - bLeft) * xFrac
                                val by = (bBottom - 14f) - offsetP * (bBottom - liquidTop - 20f)
                                val radius = 3f + (idx % 3) * 1.4f + reactivity * 1.5f
                                val alpha = (1f - offsetP) * (0.25f + reactivity * 0.5f)
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = radius,
                                    center = Offset(bx, by)
                                )
                            }

                            // Beaker glass outline with slight flared lip
                            val beakerOutline = Path().apply {
                                moveTo(bLeft - 8f, bTop)
                                lineTo(bLeft, bTop + 10f)
                                lineTo(bLeft, bBottom - 14f)
                                quadraticTo(bLeft, bBottom, bLeft + 14f, bBottom)
                                lineTo(bRight - 14f, bBottom)
                                quadraticTo(bRight, bBottom, bRight, bBottom - 14f)
                                lineTo(bRight, bTop + 10f)
                                lineTo(bRight + 8f, bTop)
                            }
                            drawPath(
                                path = beakerOutline,
                                color = DeepPlumHero.copy(alpha = 0.55f),
                                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                            )

                            // Measurement graduation ticks
                            listOf(0.45f, 0.60f, 0.75f).forEach { yFrac ->
                                drawLine(
                                    color = Color.White.copy(alpha = 0.65f),
                                    start = Offset(bRight - 18f, h * yFrac),
                                    end = Offset(bRight - 6f, h * yFrac),
                                    strokeWidth = 2.5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "pH",
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedPlumGray,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", phValue),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = solutionColor
                            )
                            Text(
                                text = when {
                                    phValue < 3f -> "Strong Acid"
                                    phValue < 6.5f -> "Weak Acid"
                                    phValue <= 7.5f -> "Neutral"
                                    phValue <= 11f -> "Weak Base"
                                    else -> "Strong Base"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkPlumText
                            )
                        }
                    }
                }

                // 0–14 Spectrum Bar with dynamic marker pin
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0 • Acid", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                        Text("7 • Neutral", style = MaterialTheme.typography.labelSmall, color = MintText, fontWeight = FontWeight.Bold)
                        Text("14 • Base", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8E24AA), fontWeight = FontWeight.Bold)
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                        val markerFraction = (phValue / 14f).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(7.dp)),
                            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                        ) {
                            phColors.forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(color)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .offset(x = (maxWidth - 10.dp) * markerFraction)
                                .size(width = 10.dp, height = 22.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(DeepPlumHero)
                        )
                    }
                }

                Slider(
                    value = phValue,
                    onValueChange = { phValue = it },
                    valueRange = 0f..14f,
                    colors = SliderDefaults.colors(
                        thumbColor = solutionColor,
                        activeTrackColor = solutionColor,
                        inactiveTrackColor = SubtleBorder
                    )
                )

                Text(
                    text = "Sample Presets",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MutedPlumGray
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets) { preset ->
                        val selected = abs(phValue - preset.ph) < 0.25f
                        FilterChip(
                            selected = selected,
                            onClick = { phValue = preset.ph },
                            label = {
                                Text(
                                    text = "${preset.name} (${preset.ph.toInt()})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = WarmIvoryBackground,
                                labelColor = DarkPlumText,
                                selectedContainerColor = PeachText,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtleBorder,
                                selectedBorderColor = PeachText
                            )
                        )
                    }
                }
            }
        }

        // 2. Bilingual Classification Card
        Surface(
            color = PeachSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, PeachBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Solution Properties",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PeachText
                )
                Text(
                    text = classificationEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkPlumText,
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider(color = PeachBorder)
                Text(text = "አማርኛ፦ $classificationAm", style = MaterialTheme.typography.bodySmall, color = DarkPlumText)
                Text(text = "Afaan Oromoo: $classificationOm", style = MaterialTheme.typography.bodySmall, color = MutedPlumGray)
            }
        }
    }
}
