package com.ethiostem.bridge.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.*
import com.ethiostem.bridge.ui.theme.*
import java.util.Locale
import kotlin.math.sqrt

@Composable
fun QuadraticGrapherLabCard(modifier: Modifier = Modifier) {
    var coefA by remember { mutableFloatStateOf(1f) }  // a
    var coefB by remember { mutableFloatStateOf(-2f) } // b
    var coefC by remember { mutableFloatStateOf(-3f) } // c

    val safeA = if (coefA == 0f) 0.001f else coefA
    val vertexH = -coefB / (2f * safeA)
    val vertexK = coefC - ((coefB * coefB) / (4f * safeA))
    val discriminant = (coefB * coefB) - (4f * coefA * coefC)

    val root1 = if (discriminant >= 0) (-coefB + sqrt(discriminant)) / (2f * safeA) else null
    val root2 = if (discriminant >= 0) (-coefB - sqrt(discriminant)) / (2f * safeA) else null

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Live Parabola Curve Canvas Visualizer Card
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
                        Icon(Icons.Rounded.Functions, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quadratic Parabola Grapher",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    StatusPill(
                        text = "f(x) = ax² + bx + c",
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
                            .height(200.dp)
                            .padding(12.dp)
                    ) {
                        val width = size.width
                        val height = size.height
                        val originX = width / 2f
                        val originY = height / 2f
                        val scaleX = width / 20f  // 1 unit = width/20
                        val scaleY = height / 20f // 1 unit = height/20

                        // Draw Axes
                        drawLine(
                            color = DarkPlumText.copy(alpha = 0.4f),
                            start = Offset(0f, originY),
                            end = Offset(width, originY),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = DarkPlumText.copy(alpha = 0.4f),
                            start = Offset(originX, 0f),
                            end = Offset(originX, height),
                            strokeWidth = 2f
                        )

                        // Grid lines
                        for (i in -10..10) {
                            val gx = originX + (i * scaleX)
                            val gy = originY - (i * scaleY)
                            if (gx in 0f..width) {
                                drawLine(
                                    color = SubtleBorder.copy(alpha = 0.3f),
                                    start = Offset(gx, 0f),
                                    end = Offset(gx, height),
                                    strokeWidth = 1f
                                )
                            }
                            if (gy in 0f..height) {
                                drawLine(
                                    color = SubtleBorder.copy(alpha = 0.3f),
                                    start = Offset(0f, gy),
                                    end = Offset(width, gy),
                                    strokeWidth = 1f
                                )
                            }
                        }

                        // Plot Parabola Path
                        val path = Path()
                        var started = false

                        val step = 0.2f
                        var xVal = -10f
                        while (xVal <= 10f) {
                            val yVal = (coefA * xVal * xVal) + (coefB * xVal) + coefC
                            val canvasX = originX + (xVal * scaleX)
                            val canvasY = originY - (yVal * scaleY)

                            if (canvasX in 0f..width && canvasY in -height..height * 2) {
                                if (!started) {
                                    path.moveTo(canvasX, canvasY)
                                    started = true
                                } else {
                                    path.lineTo(canvasX, canvasY)
                                }
                            }
                            xVal += step
                        }

                        drawPath(
                            path = path,
                            color = VioletPrimary,
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )

                        // Draw Vertex point
                        val vCanvasX = originX + (vertexH * scaleX)
                        val vCanvasY = originY - (vertexK * scaleY)
                        if (vCanvasX in 0f..width && vCanvasY in 0f..height) {
                            drawCircle(
                                color = CoralHighlight,
                                radius = 7f,
                                center = Offset(vCanvasX, vCanvasY)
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
                        label = "VERTEX (h, k)",
                        value = "(%.1f, %.1f)".format(Locale.US, vertexH, vertexK),
                        color = VioletPrimary
                    )
                    MetricBox(
                        label = "DISCRIMINANT Δ",
                        value = "%.1f".format(Locale.US, discriminant),
                        color = if (discriminant >= 0) MintText else CoralHighlight
                    )
                    MetricBox(
                        label = "REAL ROOTS",
                        value = if (root1 != null && root2 != null) "%.1f, %.1f".format(Locale.US, root1, root2) else "No Real Roots",
                        color = CoralHighlight
                    )
                }
            }
        }

        // 2. Interactive Coefficient Sliders Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Polynomial Coefficients",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    OutlinedButton(
                        onClick = {
                            coefA = 1f
                            coefB = -2f
                            coefC = -3f
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Standard", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Coefficient a
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Coefficient a (x²)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f".format(Locale.US, coefA), fontWeight = FontWeight.Bold, color = VioletPrimary)
                    }
                    Slider(
                        value = coefA,
                        onValueChange = { coefA = it },
                        valueRange = -4f..4f,
                        colors = SliderDefaults.colors(thumbColor = VioletPrimary, activeTrackColor = VioletPrimary)
                    )
                }

                // Coefficient b
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Coefficient b (x)", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f".format(Locale.US, coefB), fontWeight = FontWeight.Bold, color = CoralHighlight)
                    }
                    Slider(
                        value = coefB,
                        onValueChange = { coefB = it },
                        valueRange = -10f..10f,
                        colors = SliderDefaults.colors(thumbColor = CoralHighlight, activeTrackColor = CoralHighlight)
                    )
                }

                // Coefficient c
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Constant c", style = MaterialTheme.typography.bodyMedium, color = DarkPlumText)
                        Text("%.1f".format(Locale.US, coefC), fontWeight = FontWeight.Bold, color = MintText)
                    }
                    Slider(
                        value = coefC,
                        onValueChange = { coefC = it },
                        valueRange = -10f..10f,
                        colors = SliderDefaults.colors(thumbColor = MintText, activeTrackColor = MintText)
                    )
                }
            }
        }

        // 3. Trilingual Educational Explanation Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 2.dp) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "💡 Quadratic Function Properties",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )

                Text(
                    text = "• English: The vertex is at h = -b / 2a. The discriminant Δ = b² - 4ac determines real roots. If a > 0 parabola opens upward; if a < 0 parabola opens downward.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )

                Text(
                    text = "• አማርኛ፦ የፓራቦላው ቨርቴክስ (h, k) በ h = -b / 2a ይገኛል። ዲስትሪሚናንት Δ = b² - 4ac የሥሮችን አይነት ይወስናል። a > 0 ከሆነ ወደ ላይ ይከፈታል፤ a < 0 ከሆነ ወደ ታች ይከፈታል።",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText.copy(alpha = 0.85f)
                )

                Text(
                    text = "• Afaan Oromo: Vertex parabola h = -b / 2a irratti argama. Discriminant Δ = b² - 4ac sanyii roots murteessa. a > 0 yoo ta'e gara olitti bane; a < 0 yoo ta'e gara gadiitti bane.",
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
