package com.example.healthmeasureexercise.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HealthColorScheme = darkColorScheme(
    primary = Color(0xFFFFA52C),
    onPrimary = Color(0xFF2E220B),
    secondary = Color(0xFF7D8592),
    background = Color(0xFF0B0C10),
    surface = Color(0xFF111318),
    onSurface = Color.White
)

@Composable
fun HealthMeasureTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HealthColorScheme,
        content = content
    )
}
