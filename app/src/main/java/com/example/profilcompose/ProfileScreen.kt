package com.example.profilcompose

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profilcompose.ui.theme.ProfilComposeTheme

// Écran principal de la fiche profil. Il est STATELESS : il ne stocke pas l'état
// principal, il reçoit toutes les valeurs à afficher en paramètres et signale
// les actions de l'utilisateur avec des callbacks (State Hoisting).
// Il ne sait pas d'où vient l'état (ViewModel, preview…).
// Tout l'écran est une LazyColumn : il défile verticalement, et chaque projet
// de la liste est un élément "items" composé seulement quand il est visible.
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    projects: List<Project>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            ProfileHeader(
                name = profile.name,
                role = profile.role,
                availability = profile.availability,
                isAvailable = profile.isAvailable,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            ProfileDescription(
                description = profile.description,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        item {
            SkillsSection(
                skills = profile.skills,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        item {
            SectionTitle(
                title = "Projets",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }
        item {
            ProjectSearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ProjectCountText(count = projects.size)
                FavoriteFilterChip(
                    selected = showOnlyFavorites,
                    onClick = onToggleFavoriteFilter
                )
            }
        }
        if (projects.isEmpty()) {
            item {
                EmptyProjectsMessage(
                    showOnlyFavorites = showOnlyFavorites,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
        // Un ProjectCard par projet visible
        items(items = projects, key = { project -> project.id }) { project ->
            ProjectCard(
                project = project,
                isFavorite = project.id in favoriteProjectIds,
                onFavoriteClick = { onFavoriteClick(project.id) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
        item {
            ContactSection(
                email = profile.email,
                location = profile.location,
                availability = profile.availability,
                onContactClick = onContactClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

// Champ de recherche des projets : stateless, il affiche le texte reçu
// et remonte chaque modification avec onQueryChange.
@Composable
fun ProjectSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        label = { Text(text = "Rechercher un projet") },
        placeholder = { Text(text = "Titre, technologie…") },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
        },
        // Bouton pour effacer la recherche, affiché seulement si du texte est saisi
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Effacer la recherche"
                    )
                }
            }
        },
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    )
}

// Nombre de projets affichés, accordé au singulier / pluriel.
@Composable
fun ProjectCountText(
    count: Int,
    modifier: Modifier = Modifier
) {
    val text = when (count) {
        0 -> "Aucun projet affiché"
        1 -> "1 projet affiché"
        else -> "$count projets affichés"
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

// Chip pour basculer entre « tous les projets » et « favoris uniquement ».
@Composable
fun FavoriteFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = "Favoris uniquement") },
        leadingIcon = {
            Icon(
                imageVector = if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
        },
        modifier = modifier
    )
}

// Message affiché quand aucun projet ne correspond à la recherche / au filtre.
@Composable
fun EmptyProjectsMessage(
    showOnlyFavorites: Boolean,
    modifier: Modifier = Modifier
) {
    Text(
        text = if (showOnlyFavorites) {
            "Aucun projet favori ne correspond. Ajoutez un projet aux favoris avec le cœur."
        } else {
            "Aucun projet ne correspond à votre recherche."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

// Carte réutilisable pour un projet : icône + titre + bouton favori, description,
// puis les technologies utilisées sous forme de petites chips.
// Elle ne stocke pas l'état favori : elle affiche isFavorite et signale le clic.
@Composable
fun ProjectCard(
    project: Project,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                        tint = if (isFavorite) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                project.technologies.forEach { technology ->
                    TechnologyChip(name = technology)
                }
            }
        }
    }
}

// Petite chip réutilisable pour afficher le nom d'une technologie.
@Composable
fun TechnologyChip(
    name: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

// Section compétences : un titre puis une liste horizontale (LazyRow).
// LazyRow ne compose que les cartes visibles à l'écran, et on fait défiler
// la liste horizontalement quand il y a plus de compétences que de place.
@Composable
fun SkillsSection(
    skills: List<Skill>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SectionTitle(
            title = "Compétences",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            // Marge au début et à la fin de la liste, sans couper les cartes pendant le défilement
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // key : identifie chaque élément de façon stable (ici le nom de la compétence)
            items(items = skills, key = { skill -> skill.name }) { skill ->
                SkillCard(skill = skill)
            }
        }
    }
}

// Carte réutilisable pour une compétence : icône, nom et niveau.
@Composable
fun SkillCard(
    skill: Skill,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = modifier.width(140.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = skill.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = skill.level,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// Zone contact : une Card qui regroupe les informations de contact
// (champs en lecture seule) et le bouton d'action principal.
// Les informations sont masquées par défaut : un bouton les affiche ou les cache.
// Cet état "affiché / masqué" est un ÉTAT LOCAL : il ne concerne que l'affichage
// de cette zone, aucune autre partie de l'écran ne le lit, et il ne fait pas partie
// des données de l'application. Il reste donc ici, et non dans le ViewModel.
@Composable
fun ContactSection(
    email: String,
    location: String,
    availability: String,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            // rememberSaveable : l'état est conservé après une rotation de l'écran
            var showContactDetails by rememberSaveable { mutableStateOf(false) }

            SectionTitle(title = "Contact")
            TextButton(onClick = { showContactDetails = !showContactDetails }) {
                Icon(
                    imageVector = if (showContactDetails) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = if (showContactDetails) {
                        "Masquer les informations de contact"
                    } else {
                        "Afficher les informations de contact"
                    }
                )
            }
            // Les champs apparaissent / disparaissent avec une petite animation
            AnimatedVisibility(visible = showContactDetails) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyInfoField(label = "Email", value = email, icon = Icons.Default.Email)
                    ReadOnlyInfoField(label = "Localisation", value = location, icon = Icons.Default.LocationOn)
                    ReadOnlyInfoField(label = "Disponibilité", value = availability, icon = Icons.Default.DateRange)
                }
            }
            ContactButton(
                text = "Me contacter",
                onClick = onContactClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// Champ réutilisable en lecture seule : affiche une information structurée
// (libellé + valeur + icône) avec le style d'un OutlinedTextField,
// sans que l'utilisateur puisse la modifier.
@Composable
fun ReadOnlyInfoField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = {}, // lecture seule : on ignore les modifications
        readOnly = true,
        singleLine = true,
        label = { Text(text = label) },
        leadingIcon = {
            Icon(imageVector = icon, contentDescription = null)
        },
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    )
}

// Bouton d'action : il signale le clic au parent via le callback onClick.
// Le clic ne fait pas de vraie action (voir MainActivity).
@Composable
fun ContactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
        Text(text = text)
    }
}

// ---------- Previews ----------
// Les previews utilisent directement l'écran STATELESS (ProfileScreen) :
// on lui donne les valeurs à afficher, sans ViewModel. Chaque preview montre
// donc un état différent de l'écran, choisi à la main.
// Chaque preview est enveloppée dans une Surface avec la couleur de fond du thème,
// pour voir le vrai rendu clair / sombre (sans Scaffold, le fond serait transparent).

// État 1 : recherche vide, tous les projets affichés, aucun favori (thème clair).
@Preview(name = "Écran - état initial (clair)", showBackground = true, heightDp = 1800)
@Composable
fun ProfileScreenInitialPreview() {
    ProfilComposeTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                profile = enzoProfile,
                projects = enzoProfile.projects,
                searchQuery = "",
                onSearchQueryChange = {},
                showOnlyFavorites = false,
                onToggleFavoriteFilter = {},
                favoriteProjectIds = emptySet(),
                onFavoriteClick = {},
                onContactClick = {}
            )
        }
    }
}

// État 2 : recherche « kotlin » active, filtre favoris activé et plusieurs favoris
// (thème sombre). La liste donnée correspond à ce que calculerait le ViewModel.
@Preview(
    name = "Écran - recherche + favoris (sombre)",
    showBackground = true,
    heightDp = 1400,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun ProfileScreenSearchFavoritesPreview() {
    val favoriteIds = setOf(1, 3, 5)
    ProfilComposeTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                profile = enzoProfile,
                projects = enzoProfile.projects.filter { it.id == 3 || it.id == 5 },
                searchQuery = "kotlin",
                onSearchQueryChange = {},
                showOnlyFavorites = true,
                onToggleFavoriteFilter = {},
                favoriteProjectIds = favoriteIds,
                onFavoriteClick = {},
                onContactClick = {}
            )
        }
    }
}

// État 3 : aucune correspondance, le message « aucun projet » s'affiche.
@Preview(name = "Écran - aucun résultat", showBackground = true, heightDp = 1100)
@Composable
fun ProfileScreenEmptyPreview() {
    ProfilComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                profile = enzoProfile,
                projects = emptyList(),
                searchQuery = "swift",
                onSearchQueryChange = {},
                showOnlyFavorites = false,
                onToggleFavoriteFilter = {},
                favoriteProjectIds = emptySet(),
                onFavoriteClick = {},
                onContactClick = {}
            )
        }
    }
}

// Même écran avec un autre profil : les composables sont réutilisables.
@Preview(name = "Écran - autre profil (Camille)", showBackground = true, heightDp = 1400)
@Composable
fun ProfileScreenCamillePreview() {
    ProfilComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                profile = camilleProfile,
                projects = camilleProfile.projects,
                searchQuery = "",
                onSearchQueryChange = {},
                showOnlyFavorites = false,
                onToggleFavoriteFilter = {},
                favoriteProjectIds = setOf(2),
                onFavoriteClick = {},
                onContactClick = {}
            )
        }
    }
}

// Previews des composants seuls
@Preview(name = "SkillCard", showBackground = true)
@Composable
fun SkillCardPreview() {
    ProfilComposeTheme {
        SkillCard(
            skill = Skill(name = "Kotlin", level = "Intermédiaire"),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "ProjectCard - favori / non favori", showBackground = true)
@Composable
fun ProjectCardPreview() {
    ProfilComposeTheme {
        Column {
            ProjectCard(
                project = enzoProfile.projects[0],
                isFavorite = true,
                onFavoriteClick = {},
                modifier = Modifier.padding(16.dp)
            )
            ProjectCard(
                project = enzoProfile.projects[1],
                isFavorite = false,
                onFavoriteClick = {},
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
