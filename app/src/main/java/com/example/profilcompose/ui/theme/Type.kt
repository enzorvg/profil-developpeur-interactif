package com.example.profilcompose.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// On part de la typographie Material 3 par défaut et on ne modifie que
// les styles utilisés dans l'écran (nom, titres de section, textes, libellés).
private val defaultTypography = Typography()

val Typography = Typography(
    // Nom du développeur
    headlineMedium = defaultTypography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),
    // Titres de section ("À propos", "Compétences", ...)
    titleLarge = defaultTypography.titleLarge.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp
    ),
    // Rôle sous le nom, titre d'une carte projet
    titleMedium = defaultTypography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold
    ),
    // Textes courants
    bodyMedium = defaultTypography.bodyMedium.copy(
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    // Petits libellés techniques (technologies d'un projet) : police monospace "code"
    labelMedium = defaultTypography.labelMedium.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium
    )
)
