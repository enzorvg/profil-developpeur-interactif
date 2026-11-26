package com.example.profilcompose.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Formes utilisées via MaterialTheme.shapes :
// small  -> chips de technologies, badge
// medium -> cartes (Card) de compétences, projets et contact
// large  -> fond de l'en-tête du profil (arrondi seulement en bas)
val Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
)
