package com.banku.ioslauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IosBlue = Color(0xFF0A84FF)
val IosGreen = Color(0xFF30D158)
val IosOrange = Color(0xFFFF9F0A)
val IosRed = Color(0xFFFF453A)
val IosPurple = Color(0xFFBF5AF2)
val IosGlassDark = Color(0x991C1C1E)
val IosGlassLight = Color(0x38FFFFFF)
val IosGlassBorder = Color(0x33FFFFFF)

private val IosDarkColors = darkColorScheme(
    primary = IosBlue,
    secondary = IosGreen,
    tertiary = IosPurple,
    background = Color.Black,
    surface = Color(0xFF1C1C1E),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun IosLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IosDarkColors,
        content = content
    )
}
