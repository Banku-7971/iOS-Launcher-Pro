package com.banku.ioslauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class IosWallpaperPreset(
    val name: String,
    val baseColors: List<Color>,
    val glowPrimary: Color,
    val glowSecondary: Color
)

val IosWallpapers = listOf(
    IosWallpaperPreset(
        name = "iOS 18 Ultramarine",
        baseColors = listOf(Color(0xFF060B28), Color(0xFF142A6E), Color(0xFF1E1147), Color(0xFF060818)),
        glowPrimary = Color(0xAA2979FF),
        glowSecondary = Color(0x99D500F9)
    ),
    IosWallpaperPreset(
        name = "Desert Titanium",
        baseColors = listOf(Color(0xFF1A120D), Color(0xFF5A3722), Color(0xFF2B1C14), Color(0xFF0E0A08)),
        glowPrimary = Color(0xAAE6A15C),
        glowSecondary = Color(0x88FF6D3B)
    ),
    IosWallpaperPreset(
        name = "Emerald Aurora",
        baseColors = listOf(Color(0xFF031914), Color(0xFF0A4F44), Color(0xFF0E2942), Color(0xFF040D12)),
        glowPrimary = Color(0x9900E676),
        glowSecondary = Color(0x9900B0FF)
    ),
    IosWallpaperPreset(
        name = "Midnight Crimson",
        baseColors = listOf(Color(0xFF120612), Color(0xFF4A0E2E), Color(0xFF1C1038), Color(0xFF080510)),
        glowPrimary = Color(0xAAFF2D55),
        glowSecondary = Color(0x885E5CE6)
    )
)

@Composable
fun IosWallpaperBackground(
    wallpaperIndex: Int,
    modifier: Modifier = Modifier
) {
    val preset = IosWallpapers[wallpaperIndex.coerceIn(0, IosWallpapers.lastIndex)]
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors = preset.baseColors),
            size = size
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(preset.glowPrimary, Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.28f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.2f, size.height * 0.28f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(preset.glowSecondary, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.68f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.85f, size.height * 0.68f)
        )
    }
}
