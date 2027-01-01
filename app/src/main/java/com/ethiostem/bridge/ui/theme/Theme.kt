package com.ethiostem.bridge.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EthioSTEMColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = DeepPlumHero,
    onPrimaryContainer = Color.White,
    secondary = LavenderSelected,
    onSecondary = DarkPlumText,
    secondaryContainer = LavenderSelected,
    onSecondaryContainer = VioletPrimary,
    tertiary = CoralHighlight,
    onTertiary = DarkPlumText,
    tertiaryContainer = PeachSurface,
    onTertiaryContainer = PeachText,
    background = WarmIvoryBackground,
    onBackground = DarkPlumText,
    surface = StandardCardWhite,
    onSurface = DarkPlumText,
    surfaceVariant = WarmIvoryElevated,
    onSurfaceVariant = MutedPlumGray,
    outline = SubtleBorder,
    outlineVariant = SubtleBorder,
    error = ErrorText,
    onError = Color.White,
    errorContainer = ErrorSurface,
    onErrorContainer = ErrorText
)

private val EthioSTEMShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EthioSTEMBridgeTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EthioSTEMColorScheme,
        typography = Typography,
        shapes = EthioSTEMShapes,
        content = content
    )
}
