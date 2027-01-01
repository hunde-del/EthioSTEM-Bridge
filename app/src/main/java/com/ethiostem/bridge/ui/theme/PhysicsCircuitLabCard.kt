package com.ethiostem.bridge.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*
import java.util.Locale

@Composable
fun PhysicsCircuitLabCard(modifier: Modifier = Modifier) {
    var voltage by remember { mutableFloatStateOf(12f) }
    var resistance by remember { mutableFloatStateOf(6f) }
    val current = voltage / resistance
    val power = voltage * current

    val infiniteTransition = rememberInfiniteTransition(label = "electron_flow")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 44f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (1600 / current.coerceIn(0.25f, 8f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "dash_phase"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Live Circuit Schematic Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 3.dp) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ohm's Law Circuit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    StatusPill(
                        text = "V = I × R",
                        containerColor = LavenderSelected,
                        contentColor = VioletPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val bulbBrightness = (power / 90f).coerceIn(0.12f, 1f)

                Surface(
                    color = WarmIvoryBackground,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(195.dp)
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                    ) {
                        val left = size.width * 0.14f
                        val right = size.width * 0.86f
                        val top = size.height * 0.22f
                        val bottom = size.height * 0.78f
                        val midY = size.height * 0.5f
                        val midX = size.width * 0.5f

                        // Base solid wire loop
                        drawRoundRect(
                            color = LavenderBorder,
                            topLeft = Offset(left, top),
                            size = Size(right - left, bottom - top),
                            cornerRadius = CornerRadius(14f, 14f),
                            style = Stroke(width = 7f)
                        )

                        // Animated electron dashes flowing clockwise
                        drawRoundRect(
                            color = VioletPrimary,
                            topLeft = Offset(left, top),
                            size = Size(right - left, bottom - top),
                            cornerRadius = CornerRadius(14f, 14f),
                            style = Stroke(
                                width = 4.5f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 32f), -phase)
                            )
                        )

                        // === Battery symbol on left wire ===
                        drawRect(
                            color = WarmIvoryBackground,
                            topLeft = Offset(left - 22f, midY - 26f),
                            size = Size(44f, 52f)
                        )
                        // Long positive plate
                        drawLine(
                            color = DeepPlumHero,
                            start = Offset(left - 20f, midY - 10f),
                            end = Offset(left + 20f, midY - 10f),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        // Short thick negative plate
                        drawLine(
                            color = VioletPrimary,
                            start = Offset(left - 11f, midY + 10f),
                            end = Offset(left + 11f, midY + 10f),
                            strokeWidth = 9f,
                            cap = StrokeCap.Round
                        )
                        // Small '+' indicator above positive plate
                        drawLine(
                            color = CoralHighlight,
                            start = Offset(left + 22f, midY - 24f),
                            end = Offset(left + 32f, midY - 24f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = CoralHighlight,
                            start = Offset(left + 27f, midY - 29f),
                            end = Offset(left + 27f, midY - 19f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )

                        // === Resistor zig-zag on bottom wire ===
                        val resWidth = 110f
                        val resStart = midX - resWidth / 2f
                        drawRect(
                            color = WarmIvoryBackground,
                            topLeft = Offset(resStart - 6f, bottom - 22f),
                            size = Size(resWidth + 12f, 44f)
                        )
                        val resistorPath = Path().apply {
                            moveTo(resStart, bottom)
                            val step = resWidth / 6f
                            lineTo(resStart + step * 0.5f, bottom - 15f)
                            lineTo(resStart + step * 1.5f, bottom + 15f)
                            lineTo(resStart + step * 2.5f, bottom - 15f)
                            lineTo(resStart + step * 3.5f, bottom + 15f)
                            lineTo(resStart + step * 4.5f, bottom - 15f)
                            lineTo(resStart + step * 5.5f, bottom + 15f)
                            lineTo(resStart + resWidth, bottom)
                        }
                        drawPath(
                            path = resistorPath,
                            color = PeachText,
                            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // === Glowing Light Bulb on right wire ===
                        drawCircle(
                            color = WarmIvoryBackground,
                            radius = 30f,
                            center = Offset(right, midY)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFC107).copy(alpha = bulbBrightness * 0.72f),
                                    Color(0xFFFFD54F).copy(alpha = bulbBrightness * 0.25f),
                                    Color.Transparent
                                ),
                                center = Offset(right, midY),
                                radius = 44f + 38f * bulbBrightness
                            ),
                            radius = 44f + 38f * bulbBrightness,
                            center = Offset(right, midY)
                        )
                        drawCircle(
                            color = Color(0xFFFFF8E1).copy(alpha = 0.6f + 0.4f * bulbBrightness),
                            radius = 25f,
                            center = Offset(right, midY)
                        )
                        drawCircle(
                            color = Color(0xFFF59E0B).copy(alpha = 0.45f + 0.55f * bulbBrightness),
                            radius = 25f,
                            center = Offset(right, midY),
                            style = Stroke(width = 3.5f)
                        )
                        // Bulb filament
                        val filPath = Path().apply {
                            moveTo(right - 8f, midY + 11f)
                            lineTo(right - 8f, midY - 2f)
                            lineTo(right - 3f, midY - 9f)
                            lineTo(right + 3f, midY - 2f)
                            lineTo(right + 8f, midY - 9f)
                            lineTo(right + 8f, midY + 11f)
                        }
                        drawPath(
                            path = filPath,
                            color = if (bulbBrightness > 0.35f) Color(0xFFFF6F00) else MutedPlumGray,
                            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Battery: ${voltage.toInt()} V",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepPlumHero
                    )
                    Text(
                        text = "Resistor: ${resistance.toInt()} Ω",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PeachText
                    )
                    Text(
                        text = "Power: ${String.format(Locale.US, "%.1f", power)} W",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AmberText
                    )
                }
            }
        }

        // 2. Live Metrics Hero Panel
        HeroGradientCard(cornerRadius = 20.dp, contentPadding = PaddingValues(vertical = 18.dp, horizontal = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricItem("Voltage", "${voltage.toInt()} V", CoralHighlight)
                MetricItem("Resistance", "${resistance.toInt()} Ω", CoralHighlight)
                MetricItem("Current (I)", String.format(Locale.US, "%.2f A", current), Color.White)
            }
        }

        // 3. Controls & Presets Card
        ElevatedPlumCard(cornerRadius = 20.dp, elevation = 2.dp) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Voltage (V)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                    StatusPill(text = "${voltage.toInt()} V", containerColor = LavenderSelected, contentColor = VioletPrimary)
                }
                Slider(
                    value = voltage,
                    onValueChange = { voltage = it },
                    valueRange = 1f..24f,
                    colors = SliderDefaults.colors(
                        thumbColor = VioletPrimary,
                        activeTrackColor = VioletPrimary,
                        inactiveTrackColor = LavenderSelected
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Resistance (R)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                    StatusPill(text = "${resistance.toInt()} Ω", containerColor = PeachSurface, contentColor = PeachText)
                }
                Slider(
                    value = resistance,
                    onValueChange = { resistance = it },
                    valueRange = 1f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = PeachText,
                        activeTrackColor = PeachText,
                        inactiveTrackColor = PeachSurface
                    )
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text("Quick Presets", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MutedPlumGray)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PresetPill("Bright (18V, 4Ω)", modifier = Modifier.weight(1f)) {
                        voltage = 18f; resistance = 4f
                    }
                    PresetPill("Standard (12V, 6Ω)", modifier = Modifier.weight(1f)) {
                        voltage = 12f; resistance = 6f
                    }
                    PresetPill("Dim (6V, 30Ω)", modifier = Modifier.weight(1f)) {
                        voltage = 6f; resistance = 30f
                    }
                }
            }
        }

        // 4. Bilingual Explanation Card
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, LavenderBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("How it works • እንዴት ይሰራል?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = VioletPrimary)
                }
                Text(
                    text = "Increasing voltage pushes more current (I = V / R) and makes the bulb glow brighter. Increasing resistance slows down the flow of electrons.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkPlumText
                )
                Text(
                    text = "ቮልቴጅ (Voltage) ሲጨምር የኤሌክትሪክ ፍሰት (Current) ይጨምራል፤ አምፖሉም በደንብ ያበራል። ተቃውሞ (Resistance) ሲጨምር ግን ፍሰቱ ይቀንሳል።",
                    style = MaterialTheme.typography.bodySmall,
                    color = VioletPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun PresetPill(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = WarmIvoryBackground,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = valueColor)
    }
}
