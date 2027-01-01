package com.ethiostem.bridge.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.*
import com.ethiostem.bridge.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MotionKinematicsLabCard(modifier: Modifier = Modifier) {
    var initialVelocity by remember { mutableFloatStateOf(0f) } // u (m/s)
    var acceleration by remember { mutableFloatStateOf(2f) }      // a (m/s²)
    var time by remember { mutableFloatStateOf(5f) }              // t (s)

    val finalVelocity = initialVelocity + (acceleration * time)
    val displacement = (initialVelocity * time) + (0.5f * acceleration * time * time)

    val isFreeFallPreset = acceleration == -9.8f

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Live Motion Canvas Visualizer Card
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
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = CoralHighlight, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Motion & Free Fall Lab",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    StatusPill(
                        text = "v = u + at",
                        containerColor = PeachSurface,
                        contentColor = CoralHighlight
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = WarmIvoryBackground,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(14.dp)
                    ) {
                        val width = size.width
                        val height = size.height
                        val trackY = height * 0.7f

                        // Draw background track grid
                        val gridLineCount = 10
                        val stepX = width / gridLineCount
                        for (i in 0..gridLineCount) {
                            val x = i * stepX
                            drawLine(
                                color = SubtleBorder.copy(alpha = 0.5f),
                                start = Offset(x, 0f),
                                end = Offset(x, height),
                                strokeWidth = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                            )
                        }

                        // Track line
                        drawLine(
                            color = DarkPlumText.copy(alpha = 0.6f),
                            start = Offset(0f, trackY),
                            end = Offset(width, trackY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )

                        // Position particle mapped to displacement (scaled for visual bounds)
                        val normS = (displacement / 150f).coerceIn(0f, 1f)
                        val particleX = (width * 0.08f) + normS * (width * 0.84f)

                        // Particle body
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(CoralHighlight, CoralHighlight.copy(alpha = 0.8f))
                            ),
                            radius = 16f,
                            center = Offset(particleX, trackY)
                        )

                        // Velocity Vector Arrow
                        val normV = (finalVelocity / 60f).coerceIn(-1f, 1f)
                        val arrowLen = normV * (width * 0.25f)
                        val arrowEndX = particleX + arrowLen

                        if (arrowLen != 0f) {
                            drawLine(
                                color = VioletPrimary,
                                start = Offset(particleX, trackY - 24f),
                                end = Offset(arrowEndX, trackY - 24f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                            // Arrowhead
                            val headDirection = if (arrowLen > 0) 1f else -1f
                            drawLine(
                                color = VioletPrimary,
                                start = Offset(arrowEndX, trackY - 24f),
                                end = Offset(arrowEndX - (10f * headDirection), trackY - 30f),
                                strokeWidth = 5f
                            )
                            drawLine(
                                color = VioletPrimary,
                                start = Offset(arrowEndX, trackY - 24f),
                                end = Offset(arrowEndX - (10f * headDirection), trackY - 18f),
                                strokeWidth = 5f
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Numerical Results Dashboard
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricBox(
                        label = "DISPLACEMENT (s)",
                        value = "%.2f m".format(Locale.US, displacement),
                        color = VioletPrimary
                    )
                    MetricBox(
                        label = "FINAL VELOCITY (v)",
                        value = "%.2f m/s".format(Locale.US, finalVelocity),
                        color = CoralHighlight
                    )
                    MetricBox(
                        label = "TIME (t)",
                        value = "%.1f s".format(Locale.US, time),
                        color = MintText
                    )
                }
            }
        }

        // 2. Interactive Variable Sliders & Presets Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kinematic Variables",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    OutlinedButton(
                        onClick = {
                            acceleration = if (isFreeFallPreset) 2f else -9.8f
                            if (!isFreeFallPreset) initialVelocity = 20f
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isFreeFallPreset) "Reset Linear" else "Earth Free Fall (g=-9.8)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                // Initial Velocity u
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Initial Velocity (u)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f m/s".format(Locale.US, initialVelocity), fontWeight = FontWeight.Bold, color = VioletPrimary)
                    }
                    Slider(
                        value = initialVelocity,
                        onValueChange = { initialVelocity = it },
                        valueRange = 0f..40f,
                        colors = SliderDefaults.colors(thumbColor = VioletPrimary, activeTrackColor = VioletPrimary)
                    )
                }

                // Acceleration a
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Acceleration (a)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f m/s²".format(Locale.US, acceleration), fontWeight = FontWeight.Bold, color = CoralHighlight)
                    }
                    Slider(
                        value = acceleration,
                        onValueChange = { acceleration = it },
                        valueRange = -10f..10f,
                        colors = SliderDefaults.colors(thumbColor = CoralHighlight, activeTrackColor = CoralHighlight)
                    )
                }

                // Time t
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Time Duration (t)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f s".format(Locale.US, time), fontWeight = FontWeight.Bold, color = MintText)
                    }
                    Slider(
                        value = time,
                        onValueChange = { time = it },
                        valueRange = 0.5f..10f,
                        colors = SliderDefaults.colors(thumbColor = MintText, activeTrackColor = MintText)
                    )
                }
            }
        }

        // 3. Trilingual Educational Explanation Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "💡 Kinematics Equations & Concepts",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )

                Text(
                    text = "• English: Displacement s = ut + ½at² and Final Velocity v = u + at. In Earth's free fall, gravity provides constant acceleration a = -9.8 m/s² downward.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )

                Text(
                    text = "• አማርኛ፦ ቦታ መለወጥ s = ut + ½at² እና የመጨረሻ ቪሎሲቲ v = u + at። በምድር ስበት በነፃነት የሚወድቅ አካል (Free Fall) ቋሚ አክሰሌሬሽን a = -9.8 m/s² አለው።",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )

                Text(
                    text = "• Afaan Oromo: Displacement s = ut + ½at² fi Final Velocity v = u + at. Kufaatii uumamaa lafa keessatti acceleration dhaabbataan g = -9.8 m/s² ta'a.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = DarkPlumText.copy(alpha = 0.7f))
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
