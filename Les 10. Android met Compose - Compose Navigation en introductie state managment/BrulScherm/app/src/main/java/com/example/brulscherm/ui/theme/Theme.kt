package com.example.brulscherm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// kleuren van het brul logo
val BrulGeel = Color(0xFFF9ED32)
val BrulZwart = Color(0xFF1A1A1A)
val BrulCreme = Color(0xFFFFFBE6)

// welke kleur waar komt
private val BrulKleuren = lightColorScheme(
    primary = BrulZwart,      // top bar
    onPrimary = BrulGeel,     // tekst op de top bar
    background = BrulCreme,   // achtergrond van het scherm
    onBackground = BrulZwart, // tekst op de achtergrond
    surface = BrulCreme,
    onSurface = BrulZwart
)

@Composable
fun BrulTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BrulKleuren,
        content = content
    )
}
