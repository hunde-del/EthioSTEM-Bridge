package com.ethiostem.bridge.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.data.db.EthioStemDbHelper
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.UserSessionManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun DashboardScreen(
    onNavigateToTab: (Int) -> Unit,
    onOpenSubject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dbHelper = remember { EthioStemDbHelper.getInstance(context) }
    val currentUser = remember { UserSessionManager.getCurrentUser(context) }
    val allChapters = remember { OfflineStemRepository.loadFromAssets(context) }
    val bookmarks by dbHelper.bookmarksFlow.collectAsState(initial = emptyList())

    val totalChapters = allChapters.size
    val totalGlossaryTerms = remember(allChapters) { allChapters.sumOf { it.glossary.size } }

    val subjectCounts = remember(allChapters) {
        mapOf(
            "Physics" to allChapters.count { it.subject.equals("Physics", ignoreCase = true) },
            "Chemistry" to allChapters.count { it.subject.equals("Chemistry", ignoreCase = true) },
            "Biology" to allChapters.count { it.subject.equals("Biology", ignoreCase = true) },
            "Mathematics" to allChapters.count { it.subject.equals("Mathematics", ignoreCase = true) }
        )
    }

    val continueChapter = remember(allChapters, bookmarks, currentUser) {
        val bookmarkedId = bookmarks.firstOrNull()?.chapterId
        allChapters.find { it.id == bookmarkedId }
            ?: allChapters.firstOrNull { it.grade == (currentUser?.grade ?: 9) }
            ?: allChapters.firstOrNull()
    }

    val firstName = currentUser?.name?.substringBefore(" ")?.takeIf { it.isNotBlank() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DeepPlumHero, VioletPrimary)
                            )
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = CoralHighlight,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (firstName != null) "Selam, $firstName" else "EthioSTEM Bridge",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkPlumText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (currentUser != null) "Grade ${currentUser.grade} • National Curriculum" else "National STEM Curriculum",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedPlumGray
                    )
                }
            }

            StatusPill(
                text = "Offline",
                containerColor = MintSurface,
                contentColor = MintText,
                borderColor = MintBorder,
                leadingDot = true
            )
        }

        // 2. Hero Gradient Card with animated Atom Illustration
        HeroGradientCard(contentPadding = PaddingValues(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StatusPill(
                        text = "BILINGUAL LEARNING",
                        containerColor = CoralHighlight.copy(alpha = 0.2f),
                        contentColor = CoralHighlight
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Ready to explore STEM?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Master physics, chemistry, biology & math in English, አማርኛ, and Afaan Oromo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onNavigateToTab(1) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralHighlight,
                            contentColor = DarkPlumText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text(
                            text = "Start learning",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                AtomIllustration(modifier = Modifier.size(96.dp))
            }
        }

        // 3. Quick Start Actions
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader(title = "Quick Start")

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickStartCard(
                    title = "Scan page",
                    subtitle = "OCR & AI",
                    icon = Icons.Rounded.CameraAlt,
                    iconTint = VioletPrimary,
                    badgeBg = LavenderSelected,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTab(3) }
                )
                QuickStartCard(
                    title = "Virtual labs",
                    subtitle = "3 sims",
                    icon = Icons.Rounded.Science,
                    iconTint = MintText,
                    badgeBg = MintSurface,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTab(2) }
                )
                QuickStartCard(
                    title = "Ask tutor",
                    subtitle = "Bilingual",
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = PeachText,
                    badgeBg = PeachSurface,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTab(3) }
                )
            }
        }

        // 4. Continue Reading Card (uses real bookmark or user-grade chapter)
        if (continueChapter != null) {
            val style = subjectStyleFor(continueChapter.subject)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = if (bookmarks.any { it.chapterId == continueChapter.id }) "Bookmarked Unit" else "Recommended Next",
                    actionLabel = "Browse all",
                    onActionClick = { onNavigateToTab(1) }
                )

                InteractiveCard(
                    onClick = { onOpenSubject(continueChapter.subject) },
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconBadge(
                                icon = style.icon,
                                tint = style.accent,
                                backgroundColor = style.surface,
                                size = 48.dp,
                                iconSize = 24.dp,
                                cornerRadius = 14.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Grade ${continueChapter.grade} • ${continueChapter.subject}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = style.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = continueChapter.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPlumText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${continueChapter.sections.size} lessons • ${continueChapter.glossary.size} key terms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedPlumGray
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(LavenderSelected)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open lesson",
                                tint = VioletPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Two-by-two Subject Grid (with live chapter counts!)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader(title = "STEM Subjects")

            val subjects = listOf("Physics", "Chemistry", "Biology", "Mathematics")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SubjectCard(
                        subject = subjects[0],
                        unitCount = subjectCounts[subjects[0]] ?: 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSubject(subjects[0]) }
                    )
                    SubjectCard(
                        subject = subjects[1],
                        unitCount = subjectCounts[subjects[1]] ?: 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSubject(subjects[1]) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SubjectCard(
                        subject = subjects[2],
                        unitCount = subjectCounts[subjects[2]] ?: 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSubject(subjects[2]) }
                    )
                    SubjectCard(
                        subject = subjects[3],
                        unitCount = subjectCounts[subjects[3]] ?: 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSubject(subjects[3]) }
                    )
                }
            }
        }

        // 6. Offline Library Index Strip
        Surface(
            color = MintSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MintBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 22.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MintText,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "Offline library ready: $totalChapters units • $totalGlossaryTerms bilingual terms",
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
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    badgeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    InteractiveCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconBadge(
                icon = icon,
                tint = iconTint,
                backgroundColor = badgeBg,
                size = 42.dp,
                iconSize = 21.dp,
                cornerRadius = 13.dp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedPlumGray,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: String,
    unitCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = subjectStyleFor(subject)
    InteractiveCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                icon = style.icon,
                tint = style.accent,
                backgroundColor = style.surface,
                size = 44.dp,
                iconSize = 22.dp,
                cornerRadius = 13.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (subject == "Mathematics") "Math" else subject,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$unitCount ${if (unitCount == 1) "Unit" else "Units"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AtomIllustration(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "atom_orbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "electron_angle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val rx = min(w, h) * 0.44f
        val ry = rx * 0.36f

        val orbitColor = CoralHighlight.copy(alpha = 0.65f)
        val angles = listOf(0f, 60f, -60f)

        // Subtle nucleus halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CoralHighlight.copy(alpha = 0.45f), Color.Transparent),
                center = center,
                radius = rx * 0.55f
            ),
            radius = rx * 0.55f,
            center = center
        )

        // 3 tilted orbital rings + smoothly orbiting electrons
        angles.forEachIndexed { idx, tiltDeg ->
            val phase = orbitAngle + (idx * 2.1f)
            val ex = center.x + rx * cos(phase)
            val ey = center.y + ry * sin(phase)
            rotate(tiltDeg, center) {
                drawOval(
                    color = orbitColor,
                    topLeft = Offset(center.x - rx, center.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 2.6f)
                )
                drawCircle(color = CoralGlow.copy(alpha = 0.45f), radius = 8.5f, center = Offset(ex, ey))
                drawCircle(color = CoralHighlight, radius = 4.5f, center = Offset(ex, ey))
            }
        }

        // Core nucleus
        drawCircle(color = CoralHighlight, radius = 8.5f, center = center)
        drawCircle(color = Color.White, radius = 3.5f, center = center)
    }
}
