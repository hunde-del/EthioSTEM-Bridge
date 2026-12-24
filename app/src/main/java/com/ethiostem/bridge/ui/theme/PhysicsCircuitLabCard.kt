package com.ethiostem.bridge.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (1500 / current.coerceIn(0.2f, 10f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "dash_phase"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Circuit Schematic Canvas Card
        Surface(
            color = StandardCardWhite,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ohm's Law Circuit Schematic (V = I × R)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )

                Spacer(modifier = Modifier.height(14.dp))

                val wireColor = VioletPrimary
                val bulbBrightness = (power / 120f).coerceIn(0.15f, 1f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    val left = size.width * 0.15f
                    val right = size.width * 0.85f
                    val top = size.height * 0.2f
                    val bottom = size.height * 0.8f

                    // Draw dashed electron current flow
                    drawRect(
                        color = wireColor,
                        topLeft = Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                        style = Stroke(width = 6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), -phase))
                    )

                    // Battery node on left
                    drawCircle(color = VioletPrimary, radius = 28f, center = Offset(left, size.height * 0.5f))

                    // Bulb glow on right
                    drawCircle(color = Color(0xFFFFB300).copy(alpha = bulbBrightness * 0.5f), radius = 48f * bulbBrightness + 16f, center = Offset(right, size.height * 0.5f))
                    drawCircle(color = Color(0xFFFFB300).copy(alpha = bulbBrightness), radius = 28f, center = Offset(right, size.height * 0.5f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("🔋 Battery (${voltage.toInt()} V)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                    Text("💡 Bulb (${String.format(Locale.US, "%.1f", power)} W)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                }
            }
        }

        // 2. Calculated-Current Deep Plum Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                MetricItem("Voltage (V)", "${voltage.toInt()} V", CoralHighlight)
                MetricItem("Resistance (R)", "${resistance.toInt()} Ω", CoralHighlight)
                MetricItem("Current (I)", String.format(Locale.US, "%.2f A", current), Color.White)
            }
        }

        // 3. Sliders Card
        Surface(
            color = StandardCardWhite,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Adjust Voltage: ${voltage.toInt()} V",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )
                Slider(
                    value = voltage,
                    onValueChange = { voltage = it },
                    valueRange = 1f..24f,
                    colors = SliderDefaults.colors(thumbColor = VioletPrimary, activeTrackColor = VioletPrimary)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Adjust Resistance: ${resistance.toInt()} Ω",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )
                Slider(
                    value = resistance,
                    onValueChange = { resistance = it },
                    valueRange = 1f..100f,
                    colors = SliderDefaults.colors(thumbColor = VioletPrimary, activeTrackColor = VioletPrimary)
                )
            }
        }

        // 4. Explanation Card
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("How It Works • እንዴት ይሰራል?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = VioletPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Increasing Voltage pushes more current (I = V / R) and makes the bulb glow brighter. Increasing Resistance slows down the electric current.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkPlumText
                )
                Spacer(modifier = Modifier.height(6.dp))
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
private fun MetricItem(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = valueColor)
    }
}
