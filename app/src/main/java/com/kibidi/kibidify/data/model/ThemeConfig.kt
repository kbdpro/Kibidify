package com.kibidi.kibidify.data.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class LayoutMode {
    MODERN,
    ZEN_MINIMAL,
    VINYL,
    LYRICS
}

enum class ColorPreset(val displayName: String, val primary: Long, val background: Long) {
    DYNAMIC("Otomatik (Albüm Kapağı Rengi)", 0xFF1DB954, 0xFF121212),
    AMOLED("Saf AMOLED Siyah", 0xFF00E676, 0xFF000000),
    CYBERPUNK("Cyberpunk Neon", 0xFFE040FB, 0xFF0D0221),
    SUNSET("Gün Batımı (Amber)", 0xFFFF6D00, 0xFF1A110D),
    NORDIC_ICE("İskandinav Mavisi", 0xFF00B4D8, 0xFF0B132B)
}

data class ThemeConfig(
    val layoutMode: LayoutMode = LayoutMode.MODERN,
    val colorPreset: ColorPreset = ColorPreset.DYNAMIC,
    val customPrimary: Color = Color(0xFF1DB954),
    val customBackground: Color = Color(0xFF121212),
    val showVisualizer: Boolean = true,
    val albumArtCornerRadius: Int = 16,
    val enableAutoplay: Boolean = true,
    val maxAudioCacheMb: Int = 50
)
