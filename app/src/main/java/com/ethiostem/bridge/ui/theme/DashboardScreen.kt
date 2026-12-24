package com.ethiostem.bridge.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.ui.theme.*
import kotlin.math.min

@Composable
fun DashboardScreen(
    onNavigateToTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allChapters = remember { OfflineStemRepository.loadFromAssets(context) }
    val totalChapters = allChapters.size
    val totalGlossaryTerms = remember(allChapters) { allChapters.sumOf { it.glossary.size } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // 1. Header Row: Brand mark + "EthioSTEM Bridge" at left, mint "Offline" chip at right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = VioletPrimary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🇪🇹", style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "EthioSTEM Bridge",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    Text(
                        text = "National STEM Curriculum",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedPlumGray
                    )
                }
            }

            // Mint "Offline" Chip at right
            Surface(
                color = MintSurface,
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MintText)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Offline",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MintText
                    )
                }
            }
        }

        // 2. Deep-plum hero card with "Ready to explore STEM?" and Atom illustration
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = CoralHighlight.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "BILINGUAL LEARNING",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CoralHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Ready to explore STEM?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Grade 9–12 physics, chemistry, biology & math with instant explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onNavigateToTab(1) },
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Start learning", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                // Atom illustration on the right
                AtomIllustration(
                    modifier = Modifier
                        .size(90.dp)
                )
            }
        }

        // 3. Three equal Quick start cards (Scan page, Virtual labs, Ask AI)
        Text(
            text = "Quick Start",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            QuickStartCard(
                title = "Scan page",
                icon = Icons.Default.CameraAlt,
                iconColor = VioletPrimary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(3) } // AI & Scanner tab
            )

            QuickStartCard(
                title = "Virtual labs",
                icon = Icons.Default.Science,
                iconColor = MintText,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(2) } // Labs tab
            )

            QuickStartCard(
                title = "Ask AI",
                icon = Icons.Default.AutoAwesome,
                iconColor = PeachText,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(3) } // AI tab
            )
        }

        // 4. Continue reading card
        Text(
            text = "Continue Reading",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )

        Surface(
            color = StandardCardWhite,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = LavenderSelected,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = VioletPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Grade 9 Physics",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedPlumGray
                        )
                        Text(
                            text = "Current Electricity & Ohm's Law",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { 0.65f },
                            color = VioletPrimary,
                            trackColor = SubtleBorder,
                            modifier = Modifier
                                .width(120.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
                IconButton(
                    onClick = { onNavigateToTab(1) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(LavenderSelected)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Resume", tint = VioletPrimary)
                }
            }
        }

        // 5. Two-by-two subject grid
        Text(
            text = "STEM Subjects",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )

        val subjects = listOf(
            SubjectGridItem("Physics", "⚛️", "4 Units", VioletPrimary, LavenderSelected),
            SubjectGridItem("Chemistry", "🧪", "3 Units", PeachText, PeachSurface),
            SubjectGridItem("Biology", "🧬", "3 Units", MintText, MintSurface),
            SubjectGridItem("Mathematics", "📐", "2 Units", DarkPlumText, WarmIvoryBackground)
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SubjectCard(item = subjects[0], modifier = Modifier.weight(1f), onClick = { onNavigateToTab(1) })
                SubjectCard(item = subjects[1], modifier = Modifier.weight(1f), onClick = { onNavigateToTab(1) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SubjectCard(item = subjects[2], modifier = Modifier.weight(1f), onClick = { onNavigateToTab(1) })
                SubjectCard(item = subjects[3], modifier = Modifier.weight(1f), onClick = { onNavigateToTab(1) })
            }
        }

        // 6. Slim Offline index strip
        Surface(
            color = MintSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MintText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Offline Index: $totalChapters Course Units • $totalGlossaryTerms Bilingual Terms",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MintText
                )
            }
        }
    }
}

@Composable
private fun QuickStartCard(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = StandardCardWhite,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(90.dp)
            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.12f))
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText
            )
        }
    }
}

private data class SubjectGridItem(
    val name: String,
    val icon: String,
    val unitCount: String,
    val accentColor: Color,
    val surfaceColor: Color
)

@Composable
private fun SubjectCard(
    item: SubjectGridItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = StandardCardWhite,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = item.surfaceColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = item.icon, style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )
                Text(
                    text = item.unitCount,
                    style = MaterialTheme.typography.labelSmall,
                    color = item.accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AtomIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val radius = min(w, h) * 0.42f

        val orbitColor = CoralHighlight.copy(alpha = 0.75f)
        val electronColor = CoralHighlight

        // Center nucleus
        drawCircle(color = CoralHighlight, radius = 10f, center = center)
        drawCircle(color = Color.White, radius = 4f, center = center)

        // Orbit 1: Horizontal oval
        drawOval(
            color = orbitColor,
            topLeft = Offset(center.x - radius, center.y - radius * 0.35f),
            size = Size(radius * 2, radius * 0.7f),
            style = Stroke(width = 3.5f)
        )
        drawCircle(color = electronColor, radius = 5f, center = Offset(center.x + radius, center.y))

        // Orbit 2: Rotated 60 deg
        rotate(60f, center) {
            drawOval(
                color = orbitColor,
                topLeft = Offset(center.x - radius, center.y - radius * 0.35f),
                size = Size(radius * 2, radius * 0.7f),
                style = Stroke(width = 3.5f)
            )
            drawCircle(color = electronColor, radius = 5f, center = Offset(center.x - radius, center.y))
        }

        // Orbit 3: Rotated -60 deg
        rotate(-60f, center) {
            drawOval(
                color = orbitColor,
                topLeft = Offset(center.x - radius, center.y - radius * 0.35f),
                size = Size(radius * 2, radius * 0.7f),
                style = Stroke(width = 3.5f)
            )
            drawCircle(color = electronColor, radius = 5f, center = Offset(center.x, center.y - radius * 0.35f))
        }
    }
}
