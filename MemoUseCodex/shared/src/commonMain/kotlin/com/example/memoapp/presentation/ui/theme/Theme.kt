package com.example.memoapp.presentation.ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MemoColors = lightColors(
    primary = Color(0xFF256A5E),
    primaryVariant = Color(0xFF174D45),
    secondary = Color(0xFFB54631),
    background = Color(0xFFF7F7F2),
    surface = Color(0xFFFFFFFF),
    error = Color(0xFFB3261E),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1D1F1E),
    onSurface = Color(0xFF1D1F1E)
)

@Composable
fun MemoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = MemoColors,
        typography = androidx.compose.material.Typography(),
        shapes = androidx.compose.material.Shapes(),
        content = content
    )
}
