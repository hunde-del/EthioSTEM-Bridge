package com.ethiostem.bridge.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EthioSTEMColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = DeepPlumHero,
    onPrimaryContainer = Color.White,
    secondary = LavenderSelected,
    onSecondary = DarkPlumText,
    secondaryContainer = LavenderSelected,
    onSecondaryContainer = DarkPlumText,
    tertiary = CoralHighlight,
    onTertiary = DarkPlumText,
    tertiaryContainer = PeachSurface,
    onTertiaryContainer = PeachText,
    background = WarmIvoryBackground,
    onBackground = DarkPlumText,
    surface = StandardCardWhite,
    onSurface = DarkPlumText,
    surfaceVariant = WarmIvoryBackground,
    onSurfaceVariant = MutedPlumGray,
    outline = SubtleBorder,
    outlineVariant = SubtleBorder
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
        content = content
    )
}
