package com.example.pizzeria.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColoresPizzeria = lightColorScheme(
    primary = RojoTomate,
    onPrimary = Color.White,
    primaryContainer = RojoClaro,
    onPrimaryContainer = RojoOscuro,
    secondary = Albahaca,
    secondaryContainer = MasaTostada,
    onSecondaryContainer = RojoOscuro,
    background = Masa,
    surface = Masa,
    surfaceVariant = MasaTostada
)

@Composable
fun PizzeriaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColoresPizzeria,
        typography = Typography,
        content = content
    )
}
