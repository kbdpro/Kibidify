package com.kibidi.kibidify.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kibidi.kibidify.data.model.ColorPreset
import com.kibidi.kibidify.data.model.ThemeConfig

@Composable
fun KibidifyTheme(
    themeConfig: ThemeConfig,
    dynamicPrimaryColor: Color? = null,
    content: @Composable () -> Unit
) {
    val primary = when (themeConfig.colorPreset) {
        ColorPreset.DYNAMIC -> dynamicPrimaryColor ?: themeConfig.customPrimary
        ColorPreset.AMOLED -> Color(ColorPreset.AMOLED.primary)
        ColorPreset.CYBERPUNK -> Color(ColorPreset.CYBERPUNK.primary)
        ColorPreset.SUNSET -> Color(ColorPreset.SUNSET.primary)
        ColorPreset.NORDIC_ICE -> Color(ColorPreset.NORDIC_ICE.primary)
    }

    val background = when (themeConfig.colorPreset) {
        ColorPreset.AMOLED -> Color(0xFF000000)
        ColorPreset.CYBERPUNK -> Color(0xFF0D0221)
        ColorPreset.SUNSET -> Color(0xFF140D07)
        ColorPreset.NORDIC_ICE -> Color(0xFF0B132B)
        else -> themeConfig.customBackground
    }

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.Black,
        secondary = primary.copy(alpha = 0.8f),
        background = background,
        surface = if (themeConfig.colorPreset == ColorPreset.AMOLED) Color(0xFF080808) else Color(0xFF1E1E1E),
        onBackground = Color.White,
        onSurface = Color(0xFFEEEEEE),
        surfaceVariant = Color(0xFF282828),
        onSurfaceVariant = Color(0xFFB3B3B3)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
