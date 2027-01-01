package com.ethiostem.bridge.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*

data class SubjectVisualStyle(
    val icon: ImageVector,
    val accent: Color,
    val surface: Color,
    val border: Color,
    val tagline: String
)

fun subjectStyleFor(subject: String): SubjectVisualStyle {
    return when (subject.trim().lowercase()) {
        "physics" -> SubjectVisualStyle(
            icon = Icons.Rounded.Bolt,
            accent = VioletPrimary,
            surface = LavenderSelected,
            border = LavenderBorder,
            tagline = "Forces, motion & electricity"
        )
        "chemistry" -> SubjectVisualStyle(
            icon = Icons.Rounded.Science,
            accent = PeachText,
            surface = PeachSurface,
            border = PeachBorder,
            tagline = "Reactions, acids & bonding"
        )
        "biology" -> SubjectVisualStyle(
            icon = Icons.Rounded.Biotech,
            accent = MintText,
            surface = MintSurface,
            border = MintBorder,
            tagline = "Cells, genetics & ecosystems"
        )
        else -> SubjectVisualStyle(
            icon = Icons.Rounded.Calculate,
            accent = MathText,
            surface = MathSurface,
            border = Color(0xFFD5D0E6),
            tagline = "Algebra, geometry & calculus"
        )
    }
}

/**
 * Rich deep-plum gradient hero surface with soft decorative glow accents.
 */
@Composable
fun HeroGradientCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = DeepPlumHero.copy(alpha = 0.25f),
                spotColor = DeepPlumHero.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(DeepPlumGradientStart, DeepPlumHero, DeepPlumGradientEnd)
                )
            )
            .drawBehind {
                // Soft ambient radial highlights to give depth without visual clutter
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CoralHighlight.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.18f),
                        radius = size.width * 0.48f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.18f),
                    radius = size.width * 0.48f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(VioletSoft.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.95f),
                        radius = size.width * 0.45f
                    ),
                    center = Offset(size.width * 0.08f, size.height * 0.95f),
                    radius = size.width * 0.45f
                )
            }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Tactile card surface with soft shadow, crisp hairline border, and spring press scale.
 */
@Composable
fun InteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = StandardCardWhite,
    borderColor: Color = SubtleBorder,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 18.dp,
    elevation: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_press_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 0.dp else elevation,
                shape = shape,
                ambientColor = DarkPlumText.copy(alpha = 0.06f),
                spotColor = DarkPlumText.copy(alpha = 0.08f)
            )
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = VioletPrimary.copy(alpha = 0.14f)),
                onClick = onClick
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Clean elevated static card with subtle shadow and border.
 */
@Composable
fun ElevatedPlumCard(
    modifier: Modifier = Modifier,
    containerColor: Color = StandardCardWhite,
    borderColor: Color = SubtleBorder,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 18.dp,
    elevation: Dp = 2.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        color = containerColor,
        shape = shape,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = DarkPlumText.copy(alpha = 0.06f),
                spotColor = DarkPlumText.copy(alpha = 0.08f)
            ),
        content = content
    )
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false,
    leadingIcon: ImageVector? = null,
    borderColor: Color? = null
) {
    val shape = RoundedCornerShape(999.dp)
    Surface(
        color = containerColor,
        shape = shape,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(contentColor)
                )
            }
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IconBadge(
    icon: ImageVector,
    tint: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 12.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = VioletPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SmoothProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = VioletPrimary,
    trackColor: Color = SubtleBorder,
    height: Dp = 6.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 480),
        label = "smooth_progress"
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        color = color,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(999.dp))
    )
}

@Composable
fun InlineBanner(
    visible: Boolean,
    message: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = contentColor.copy(alpha = 0.22f),
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + expandVertically(tween(220)),
        exit = fadeOut(tween(180)) + shrinkVertically(tween(180)),
        modifier = modifier
    ) {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
            }
        }
    }
}
