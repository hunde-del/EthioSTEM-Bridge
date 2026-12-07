package com.ethiostem.bridge.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ScienceTealDark,
    onPrimary = Color(0xFF00363D),
    primaryContainer = ScienceTealContainerDark,
    onPrimaryContainer = OnScienceTealContainerDark,
    secondary = LabSlateDark,
    onSecondary = Color(0xFF1C3438),
    secondaryContainer = LabSlateContainerDark,
    onSecondaryContainer = OnLabSlateContainerDark,
    tertiary = EthioGoldDark,
    onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = EthioGoldContainerDark,
    onTertiaryContainer = OnEthioGoldContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = ScienceTealLight,
    onPrimary = Color.White,
    primaryContainer = ScienceTealContainerLight,
    onPrimaryContainer = OnScienceTealContainerLight,
    secondary = LabSlateLight,
    onSecondary = Color.White,
    secondaryContainer = LabSlateContainerLight,
    onSecondaryContainer = OnLabSlateContainerLight,
    tertiary = EthioGoldLight,
    onTertiary = Color.White,
    tertiaryContainer = EthioGoldContainerLight,
    onTertiaryContainer = OnEthioGoldContainerLight
)

@Composable
fun EthioSTEMBridgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
