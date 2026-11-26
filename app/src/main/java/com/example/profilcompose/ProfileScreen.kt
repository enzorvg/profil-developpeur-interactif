package com.example.profilcompose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profilcompose.ui.theme.ProfilComposeTheme

// Écran principal de la fiche profil : reçoit tout le profil en un seul paramètre.
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        ProfileHeader(
            name = profile.name,
            role = profile.role,
            availability = profile.availability,
            isAvailable = profile.isAvailable,
            modifier = Modifier.fillMaxWidth()
        )
        ProfileDescription(
            description = profile.description,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        SkillList(
            skills = profile.skills.map { it.name },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        InfoLine(
            label = "Contact",
            value = profile.email,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        ContactButton(
            text = "Contacter ${profile.name}",
            onClick = onContactClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

// En-tête : avatar, nom, rôle et disponibilité sur un fond coloré
// arrondi en bas (MaterialTheme.shapes.large).
@Composable
fun ProfileHeader(
    name: String,
    role: String,
    availability: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            ProfileAvatar(isAvailable = isAvailable)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = role,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            AvailabilityBadge(
                text = availability,
                isAvailable = isAvailable
            )
        }
    }
}

// Avatar rond avec une pastille superposée en bas à droite.
// Box permet d'empiler l'image et la pastille l'une sur l'autre.
@Composable
fun ProfileAvatar(
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.avatar_placeholder),
            contentDescription = "Photo de profil",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
        )
        // Pastille : coche si disponible, outil si déjà en poste / en alternance.
        Surface(
            shape = CircleShape,
            color = if (isAvailable) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.tertiary
            },
            contentColor = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(34.dp)
        ) {
            Icon(
                imageVector = if (isAvailable) Icons.Default.Check else Icons.Default.Build,
                contentDescription = null,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}

// Badge de disponibilité : une icône et un texte alignés sur une même ligne (Row).
@Composable
fun AvailabilityBadge(
    text: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (isAvailable) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer
        },
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

// Courte description du profil.
@Composable
fun ProfileDescription(
    description: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SectionTitle(title = "À propos")
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Titre de section réutilisé plusieurs fois dans la fiche.
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(bottom = 4.dp)
    )
}

// Liste des compétences : un SkillItem par compétence.
@Composable
fun SkillList(
    skills: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SectionTitle(title = "Compétences")
        skills.forEach { skill ->
            SkillItem(
                skill = skill,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

// Une compétence affichée dans une petite "pastille".
@Composable
fun SkillItem(
    skill: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier
    ) {
        Text(
            text = skill,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

// Information secondaire sous la forme "Libellé : valeur".
@Composable
fun InfoLine(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SectionTitle(title = label)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Bouton d'action : il signale le clic au parent via le callback onClick.
@Composable
fun ContactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(text = text)
    }
}

@Preview(showBackground = true, name = "Profil Enzo - en alternance")
@Composable
fun ProfileScreenEnzoPreview() {
    ProfilComposeTheme {
        ProfileScreen(
            profile = enzoProfile,
            onContactClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Profil Camille - full-stack")
@Composable
fun ProfileScreenCamillePreview() {
    ProfilComposeTheme {
        ProfileScreen(
            profile = camilleProfile,
            onContactClick = {}
        )
    }
}
