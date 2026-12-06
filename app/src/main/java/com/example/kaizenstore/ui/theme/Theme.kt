package com.example.kaizenstore.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Butter = Color(0xFFFFD45A)
private val Ink = Color(0xFF302B22)
private val Cream = Color(0xFFFFFBF1)
private val PaleYellow = Color(0xFFFFF1C9)
private val Muted = Color(0xFF817765)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB87900),
    onPrimary = Color.White,
    secondary = Color(0xFFE7B83F),
    background = Cream,
    surface = Color.White,
    onSurface = Ink,
    onBackground = Ink,
    surfaceVariant = PaleYellow,
    onSurfaceVariant = Muted
)

@Composable
fun KaizenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = Typography(), content = content)
}
