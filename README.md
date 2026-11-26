# Profil développeur – version améliorée

Application Android en Jetpack Compose qui présente le profil d'Enzo Ravignon, développeur full-stack & DevOps en alternance chez Gcontact.

Cette version reprend la première application « Profil développeur » ([dépôt du premier devoir](https://github.com/enzorvg/profil-developpeur-compose)) et la transforme en une interface plus complète :
- un en-tête avec avatar et badge de disponibilité ;
- une liste horizontale de compétences ;
- des cartes de projets ;
- une zone contact.

L'application suit un thème Material 3 personnalisé, en clair et en sombre. Toutes les données sont locales et écrites directement dans le code Kotlin (`ProfileData.kt`).

## Captures d'écran

| Thème clair | Zone contact | Thème sombre |
|---|---|---|
| ![Thème clair](docs/screenshot.png) | ![Zone contact](docs/screenshot-contact.png) | ![Thème sombre](docs/screenshot-dark.png) |

## Composants Compose utilisés

| Composant | Où |
|---|---|
| `Text` | Nom, rôle, titres de section, descriptions, niveaux |
| `Button` | « Me contacter » (`ContactButton`), le clic remonte par un callback |
| `Icon` | Pastille de l'avatar, badge, compétences, projets, champs de contact, bouton |
| `Image` | Avatar placeholder (`res/drawable/avatar_placeholder.xml`), découpé en rond |
| `Card` | `SkillCard`, `ProjectCard` et `ContactSection` |
| `OutlinedTextField` (lecture seule) | Email, localisation et disponibilité (`ReadOnlyInfoField`) |

## Layouts utilisés

| Layout | Où |
|---|---|
| `Column` | Contenu de l'en-tête, des cartes et de la zone contact |
| `Row` | Badge de disponibilité (icône + texte), titre de projet (icône + titre), chips de technologies |
| `Box` | `ProfileAvatar` : l'image et la pastille sont superposées, la pastille est alignée en bas à droite |
| `Spacer` | Espaces entre l'avatar, le nom, le rôle et le badge, et entre une icône et son texte |
| `Surface` | Fond de l'en-tête (`shapes.large`), badge, pastille de l'avatar, `TechnologyChip`, fond des previews |

## Listes avec LazyColumn et LazyRow

- **`LazyColumn`** : c'est l'écran entier (`ProfileScreen`).
  - Chaque section est un `item { }`.
  - Les projets sont affichés avec `items(profile.projects, key = { it.title })`, soit une `ProjectCard` par projet.
  - L'écran défile verticalement et seuls les éléments visibles sont composés.
- **`LazyRow`** : les compétences (`SkillsSection`), affichées avec `items(skills, key = { it.name })`, soit une `SkillCard` par compétence.
  - `contentPadding` ajoute une marge au début et à la fin de la liste sans couper les cartes pendant le défilement.
  - `Arrangement.spacedBy(12.dp)` espace les cartes.
- Une `LazyRow` dans une `LazyColumn` fonctionne, car elles défilent dans deux directions différentes. Les projets ne sont pas dans une deuxième `LazyColumn`, que Compose interdit d'imbriquer : ce sont des `items` de la liste principale.
- **Composables réutilisables :**
  - `SkillCard` (icône, nom, niveau) ;
  - `ProjectCard` (titre, description, technologies) ;
  - `TechnologyChip` ;
  - `ReadOnlyInfoField`.

## Choix de thème

- **Couleurs (`Color.kt`, `Theme.kt`)** :
  - Trois couleurs : un bleu « tech » en `primary` (en-tête, titres, bouton), un vert d'eau en `secondary` (compétences) et un orange en `tertiary` (badge et pastille de disponibilité).
  - Chaque couleur a sa version claire et sa version sombre, avec la couleur de texte adaptée (`onPrimary`, `onPrimaryContainer`…), pour que tout reste lisible dans les deux modes.
  - Le thème suit le réglage du téléphone (`isSystemInDarkTheme()`).
  - Les couleurs dynamiques sont désactivées pour garder la même identité visuelle partout.
- **Typographie (`Type.kt`)** : on part de la typographie Material 3 et on ne modifie que les styles utilisés.
  - Le nom est en gras et en grand (`headlineMedium`).
  - Le texte courant est plus aéré (`bodyMedium`).
  - Les technologies sont en police monospace (`labelMedium`), pour un rappel « code ».
- **Formes (`Shape.kt`)** :
  - `small` (8 dp) pour les chips, le badge, les champs et le bouton ;
  - `medium` (16 dp) pour les cartes ;
  - `large`, arrondi seulement en bas, pour le fond de l'en-tête.
- Les composants lisent toujours `MaterialTheme.colorScheme`, `MaterialTheme.typography` et `MaterialTheme.shapes`, jamais de couleur en dur.

## Previews

Dans `ProfileScreen.kt` :
- écran complet en **thème clair** ;
- écran complet en **thème sombre** ;
- écran avec un **autre profil** (Camille), pour montrer que les composables sont réutilisables ;
- `SkillCard` seule ;
- `ProjectCard` seule.

## Quelles notions du chapitre Compose UI avez-vous réutilisées dans cette application ?

J'ai réutilisé :
- les **composants fondamentaux** : `Text`, `Button`, `Icon`, `Image`, `Card` et `OutlinedTextField` en lecture seule ;
- les **layouts** : `Column`, `Row`, `Box` pour superposer la pastille sur l'avatar, `Spacer` et `Surface` ;
- les **listes modernes** : `LazyColumn` pour l'écran et les projets, `LazyRow` pour les compétences, avec `items`, `key`, `contentPadding` et `Arrangement.spacedBy` ;
- des **cartes réutilisables** : `SkillCard`, `ProjectCard`, `TechnologyChip` et `ReadOnlyInfoField` ;
- **Material Design 3** : un thème personnalisé (`colorScheme`, `typography`, `shapes`) avec un rendu clair et un rendu sombre.

J'ai aussi gardé les bonnes pratiques du premier devoir :
- les données et les callbacks sont passés en paramètres ;
- chaque composable accepte un `modifier` ;
- les previews montrent plusieurs cas.

## Lancer le projet

Ouvrir le dossier dans Android Studio, puis lancer la configuration `app` sur un émulateur ou un téléphone (minSdk 26).
