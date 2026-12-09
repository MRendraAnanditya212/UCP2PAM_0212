package com.example.ucp2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Skema warna terang "Modern Agritech" yang digunakan secara konsisten di seluruh layar.
 */
private val ModernAgritechColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = ForestGreenDark,
    onTertiary = Color.White,
    background = WarmCreamBackground,
    onBackground = DarkInk,
    surface = PureCardSurface,
    onSurface = DarkInk,
    surfaceVariant = SoftCreamSurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = OutlineMuted,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

/**
 * Composable tema utama TernakKU yang membungkus MaterialTheme dengan palet Modern Agritech.
 *
 * @param content Konten UI yang akan dirender di dalam tema.
 */
@Composable
fun TernakKuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ModernAgritechColorScheme,
        typography = Typography,
        content = content
    )
}
