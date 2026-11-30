package com.ethiostem.bridge.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualLabScreen(modifier: Modifier = Modifier) {
    var voltage by remember { mutableFloatStateOf(12f) }     // 1V to 24V
    var resistance by remember { mutableFloatStateOf(6f) }   // 1Ω to 20Ω
    val current = voltage / resistance                        // I = V / R (Amperes)
    val power = voltage * current                             // P = V * I (Watts)

    // Animate electron flow based on current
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Virtual Physics Lab",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive Circuit Canvas
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ohm's Law Circuit (V = I × R)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val wireColor = MaterialTheme.colorScheme.primary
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

                        // Animated dashed wire representing electron flow
                        drawRect(
                            color = wireColor,
                            topLeft = Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                            style = Stroke(
                                width = 6f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), -phase)
                            )
                        )

                        // Battery Symbol (Left side)
                        drawCircle(
                            color = Color(0xFF1565C0),
                            radius = 28f,
                            center = Offset(left, size.height * 0.5f)
                        )

                        // Glowing Light Bulb (Right side)
                        drawCircle(
                            color = Color(0xFFFFC107).copy(alpha = bulbBrightness * 0.45f),
                            radius = 48f * bulbBrightness + 16f,
                            center = Offset(right, size.height * 0.5f)
                        )
                        drawCircle(
                            color = Color(0xFFFFB300).copy(alpha = bulbBrightness),
                            radius = 28f,
                            center = Offset(right, size.height * 0.5f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🔋 Battery (${voltage.toInt()}V)", style = MaterialTheme.typography.labelMedium)
                        Text("💡 Bulb (${String.format(Locale.US, "%.1f", power)}W)", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Live Readings Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MetricItem("Voltage (V)", "${voltage.toInt()} V")
                    MetricItem("Resistance (R)", "${resistance.toInt()} Ω")
                    MetricItem("Current (I)", String.format(Locale.US, "%.2f A", current))
                }
            }

            // Interactive Controls
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Adjust Voltage: ${voltage.toInt()} V", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = voltage,
                        onValueChange = { voltage = it },
                        valueRange = 1f..24f
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Adjust Resistance: ${resistance.toInt()} Ω", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = resistance,
                        onValueChange = { resistance = it },
                        valueRange = 1f..20f
                    )
                }
            }

            // Bilingual Lab Explanation
            OutlinedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("How It Works • እንዴት ይሰራል?", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Increasing Voltage pushes more current (I = V/R) and makes the bulb glow brighter. Increasing Resistance slows down the flow.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ቮልቴጅ (Voltage) ሲጨምር የኤሌክትሪክ ፍሰት (Current) ይጨምራል፤ አምፖሉም በደንብ ያበራል። ተቃውሞ (Resistance) ሲጨምር ግን ፍሰቱ ይቀንሳል።",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
