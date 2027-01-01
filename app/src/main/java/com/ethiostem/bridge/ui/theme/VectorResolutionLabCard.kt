package com.ethiostem.bridge.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.*
import com.ethiostem.bridge.ui.theme.*
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun VectorResolutionLabCard(modifier: Modifier = Modifier) {
    var magA by remember { mutableFloatStateOf(30f) }   // Magnitude A (N)
    var angleA by remember { mutableFloatStateOf(30f) } // Angle A (degrees)

    var magB by remember { mutableFloatStateOf(40f) }   // Magnitude B (N)
    var angleB by remember { mutableFloatStateOf(120f) }// Angle B (degrees)

    val radA = Math.toRadians(angleA.toDouble())
    val radB = Math.toRadians(angleB.toDouble())

    val ax = magA * cos(radA).toFloat()
    val ay = magA * sin(radA).toFloat()

    val bx = magB * cos(radB).toFloat()
    val by = magB * sin(radB).toFloat()

    val rx = ax + bx
    val ry = ay + by

    val resultantMag = sqrt(rx * rx + ry * ry)
    val resultantRad = atan2(ry.toDouble(), rx.toDouble())
    val resultantDeg = (Math.toDegrees(resultantRad) + 360) % 360

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Live Vector Plotter Canvas Card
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
                        Icon(Icons.Rounded.Navigation, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Vector Resolution & Resultant",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    StatusPill(
                        text = "R⃗ = A⃗ + B⃗",
                        containerColor = LavenderSelected,
                        contentColor = VioletPrimary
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
                            .height(210.dp)
                            .padding(12.dp)
                    ) {
                        val width = size.width
                        val height = size.height
                        val originX = width / 2f
                        val originY = height / 2f
                        val scale = (width * 0.4f) / 70f // Scale 70 N to 40% width

                        // Draw Axes
                        drawLine(
                            color = DarkPlumText.copy(alpha = 0.3f),
                            start = Offset(0f, originY),
                            end = Offset(width, originY),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = DarkPlumText.copy(alpha = 0.3f),
                            start = Offset(originX, 0f),
                            end = Offset(originX, height),
                            strokeWidth = 2f
                        )

                        // Helper function to draw vector arrows
                        fun drawVectorArrow(vx: Float, vy: Float, color: Color, strokeWidth: Float = 5f) {
                            val endX = originX + (vx * scale)
                            val endY = originY - (vy * scale) // invert Y for canvas
                            drawLine(
                                color = color,
                                start = Offset(originX, originY),
                                end = Offset(endX, endY),
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round
                            )
                            // Draw head dot
                            drawCircle(color = color, radius = strokeWidth + 2f, center = Offset(endX, endY))
                        }

                        // Draw Vector A (Blue)
                        drawVectorArrow(ax, ay, Color(0xFF1976D2), strokeWidth = 5f)

                        // Draw Vector B (Orange)
                        drawVectorArrow(bx, by, Color(0xFFF57C00), strokeWidth = 5f)

                        // Draw Resultant Vector R (Violet/Purple)
                        drawVectorArrow(rx, ry, VioletPrimary, strokeWidth = 7f)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Numerical Results Dashboard
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricBox(
                        label = "RESULTANT |R⃗|",
                        value = "%.1f N".format(Locale.US, resultantMag),
                        color = VioletPrimary
                    )
                    MetricBox(
                        label = "ANGLE θ",
                        value = "%.1f°".format(Locale.US, resultantDeg),
                        color = CoralHighlight
                    )
                    MetricBox(
                        label = "COMPONENTS (Rx, Ry)",
                        value = "(%.1f, %.1f)".format(Locale.US, rx, ry),
                        color = MintText
                    )
                }
            }
        }

        // 2. Interactive Vector Controls Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vector Inputs (A⃗ & B⃗)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    OutlinedButton(
                        onClick = {
                            magA = 30f; angleA = 30f
                            magB = 40f; angleB = 120f
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Default", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Vector A Magnitude & Angle
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Vector A Magnitude (|A⃗|)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f N @ %.0f°".format(Locale.US, magA, angleA), fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                    }
                    Slider(
                        value = magA,
                        onValueChange = { magA = it },
                        valueRange = 0f..60f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF1976D2), activeTrackColor = Color(0xFF1976D2))
                    )
                    Slider(
                        value = angleA,
                        onValueChange = { angleA = it },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF1976D2), activeTrackColor = Color(0xFF1976D2))
                    )
                }

                // Vector B Magnitude & Angle
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Vector B Magnitude (|B⃗|)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f N @ %.0f°".format(Locale.US, magB, angleB), fontWeight = FontWeight.Bold, color = Color(0xFFF57C00))
                    }
                    Slider(
                        value = magB,
                        onValueChange = { magB = it },
                        valueRange = 0f..60f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFF57C00), activeTrackColor = Color(0xFFF57C00))
                    )
                    Slider(
                        value = angleB,
                        onValueChange = { angleB = it },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFF57C00), activeTrackColor = Color(0xFFF57C00))
                    )
                }
            }
        }

        // 3. Trilingual Educational Explanation Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "💡 Vector Resolution & Analytical Addition",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )

                Text(
                    text = "• English: Vectors are resolved into Aₓ = A cos θ and Aᵧ = A sin θ. Resultant R = √(Rₓ² + Rᵧ²) with angle θ = tan⁻¹(Rᵧ / Rₓ).",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )

                Text(
                    text = "• አማርኛ፦ ቬክተሮች Aₓ = A cos θ እና Aᵧ = A sin θ ተብለው ይበተናሉ። ሪዘልታንት R = √(Rₓ² + Rᵧ²) እና ማዕዘን θ = tan⁻¹(Rᵧ / Rₓ) ይሆናል።",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )

                Text(
                    text = "• Afaan Oromo: Vector Aₓ = A cos θ fi Aᵧ = A sin θ kutaatti qoodama. Resultant R = √(Rₓ² + Rᵧ²) fi kofoon θ = tan⁻¹(Rᵧ / Rₓ) ta'a.",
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
