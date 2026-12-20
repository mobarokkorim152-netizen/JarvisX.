package com.jarvisx.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF05080F)
val Panel = Color(0xFF0B1424)
val Cyan = Color(0xFF00E5FF)
val Blue = Color(0xFF1E6BFF)
val TextDim = Color(0xFF8FA6C4)

@Composable
fun JarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan, secondary = Blue, background = Bg, surface = Panel,
            onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}
