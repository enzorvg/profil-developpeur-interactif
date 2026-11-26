package com.example.profilcompose.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = BackgroundLight,
    primaryContainer = BlueContainer90,
    onPrimaryContainer = OnBlueContainer10,
    secondary = Teal40,
    secondaryContainer = TealContainer90,
    onSecondaryContainer = OnTealContainer10,
    tertiary = Orange40,
    tertiaryContainer = OrangeContainer90,
    onTertiaryContainer = OnOrangeContainer10,
    background = BackgroundLight,
    surface = BackgroundLight,
    surfaceVariant = SurfaceVariantLight,
    onBackground = OnSurfaceLight,
    onSurface = OnSurfaceLight,
    onSurfaceVariant = OnSurfaceVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = BlueContainer30,
    primaryContainer = BlueContainer30,
    onPrimaryContainer = OnBlueContainer90,
    secondary = Teal80,
    secondaryContainer = TealContainer30,
    onSecondaryContainer = OnTealContainer90,
    tertiary = Orange80,
    tertiaryContainer = OrangeContainer30,
    onTertiaryContainer = OnOrangeContainer90,
    background = BackgroundDark,
    surface = BackgroundDark,
    surfaceVariant = SurfaceVariantDark,
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark
)

// Thème de l'application : palette claire ou sombre selon le réglage du téléphone
// (ou selon le paramètre darkTheme, utilisé par les previews).
// Pas de couleurs dynamiques (Material You) : on garde la même identité visuelle partout.
@Composable
fun ProfilComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
