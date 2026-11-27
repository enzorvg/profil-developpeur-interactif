# Profil développeur interactif

Application Android en Jetpack Compose qui présente le profil d'Enzo Ravignon, développeur full-stack & DevOps en alternance chez Gcontact, sous la forme d'un petit portfolio interactif.

Cette version reprend l'application du devoir précédent ([profil-developpeur-ui](https://github.com/enzorvg/profil-developpeur-ui)) et la rend interactive grâce à la gestion d'état vue dans le Bloc 3 : `remember`, `rememberSaveable`, State Hoisting, `ViewModel`, `StateFlow` et `collectAsState()`.

## 1. Description de l'application

L'écran affiche toujours l'en-tête du profil, la description, les compétences, les projets et la zone contact. On peut maintenant :

- **rechercher un projet** par son titre, une technologie ou un mot de sa description. La recherche ne tient pas compte des majuscules, et une croix permet d'effacer le texte ;
- **ajouter ou retirer un projet des favoris** avec l'icône cœur de chaque carte. Le cœur est plein quand le projet est favori ;
- **afficher uniquement les favoris** avec la chip « Favoris uniquement » ;
- **voir le nombre de projets affichés** (« Aucun projet affiché », « 1 projet affiché », « 3 projets affichés »…). Ce nombre suit la recherche et le filtre ;
- lire un **message** quand aucun projet ne correspond ;
- **afficher ou masquer les informations de contact** (email, localisation, disponibilité).

Toutes les données restent locales, écrites dans `ProfileData.kt` : pas d'API, pas de base de données, pas de persistance.

## 2. États gérés par l'application

| État | Type | Où il est géré |
|---|---|---|
| Texte de recherche | `String` | `ProfileViewModel` (dans `ProfileUiState`) |
| Filtre « favoris uniquement » | `Boolean` | `ProfileViewModel` (dans `ProfileUiState`) |
| Projets favoris | `Set<Int>` (identifiants) | `ProfileViewModel` (dans `ProfileUiState`) |
| Liste de projets affichée | `List<Project>` | `ProfileViewModel` (dans `ProfileUiState`) |
| Profil affiché (nom, compétences, contact…) | `DeveloperProfile` | `ProfileViewModel` (dans `ProfileUiState`) |
| Informations de contact affichées / masquées | `Boolean` | état local de `ContactSection` |

J'ai choisi un `Set<Int>` pour les favoris : un projet ne peut pas être favori deux fois, et `id in favoriteProjectIds` se lit facilement. Chaque projet a un `id` unique, qui sert aussi de `key` dans la `LazyColumn`.

## 3. État local

> Quel état avez-vous conservé directement dans un composable et pourquoi ?

J'ai gardé dans le composable `ContactSection` l'état **« informations de contact affichées ou masquées »** :

```kotlin
var showContactDetails by rememberSaveable { mutableStateOf(false) }
```

Cet état ne concerne que l'affichage de cette zone :
- aucune autre partie de l'écran n'en a besoin ;
- il ne fait pas partie des données de l'application ;
- il ne change pas les projets affichés.

Le mettre dans le ViewModel alourdirait l'état principal sans rien apporter. J'utilise `rememberSaveable` plutôt que `remember` pour que la zone reste ouverte après une rotation de l'écran.

## 4. State Hoisting

> Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?

`ProfileScreen` ne contient ni `remember` ni ViewModel pour l'état principal. Il reçoit :
- **les valeurs à afficher** : `profile`, `projects`, `searchQuery`, `showOnlyFavorites` et `favoriteProjectIds` ;
- **les actions sous forme de callbacks** : `onSearchQueryChange`, `onToggleFavoriteFilter`, `onFavoriteClick` et `onContactClick`.

Quand l'utilisateur tape une recherche ou clique sur un cœur, l'écran ne modifie rien lui-même : il appelle le callback, et c'est le niveau au-dessus qui décide quoi faire. L'état a été « remonté » (hoisted) hors de l'écran.

L'écran ne sait donc pas d'où viennent ses valeurs. Dans l'application, elles viennent du ViewModel. Dans les previews, je les écris à la main. Les composants plus petits suivent le même principe :
- `ProjectCard` reçoit `isFavorite` et `onFavoriteClick` ;
- `ProjectSearchField` reçoit `query` et `onQueryChange` ;
- `FavoriteFilterChip` reçoit `selected` et `onClick`.

## 5. ViewModel

> Quel est le rôle de votre ViewModel dans cette application ?

`ProfileViewModel` **possède l'état principal de l'écran** et **réagit aux actions de l'utilisateur** :
- il garde le profil, la recherche, le filtre favoris, les favoris et la liste affichée ;
- il expose trois fonctions appelées par l'interface : `onSearchQueryChange`, `onToggleFavoriteFilter` et `onFavoriteClick` ;
- à chaque action, il crée un nouvel état avec `copy`. Il recalcule aussi la liste affichée avec sa fonction privée `computeVisibleProjects`, qui combine la recherche et le filtre favoris.

Il ne dépend d'aucun composable : il ne fait que transformer des données. Comme il survit aux recréations de l'activité, la recherche et les favoris restent en place après une rotation.

Un point auquel j'ai fait attention : cliquer sur un cœur **recalcule aussi la liste**. Si le filtre « favoris uniquement » est actif et que l'on retire un favori, le projet disparaît immédiatement de la liste.

## 6. StateFlow

> Comment l'interface est-elle informée lorsqu'un état change ?

Le ViewModel garde l'état dans un `MutableStateFlow` **privé** (`_uiState`), que lui seul peut modifier. Il expose une version **publique en lecture seule**, `uiState: StateFlow<ProfileUiState>`, obtenue avec `asStateFlow()`.

Un `StateFlow` contient toujours une valeur, l'état actuel, et prévient ceux qui l'observent à chaque nouvelle valeur. Dans `ProfileContainer`, `viewModel.uiState.collectAsState()` transforme ce flux en état Compose.

Quand une action appelle `_uiState.update { ... }`, le `StateFlow` publie le nouvel état. `collectAsState()` le reçoit, puis Compose recompose les parties de l'écran qui utilisent les valeurs modifiées.

```
Écran ──(événement : onFavoriteClick(3))──▶ ViewModel
                                              │ _uiState.update { copy(...) }
                                              ▼
Écran ◀──(nouvelles valeurs)── Container ◀── StateFlow publie le nouvel état
```

## 7. Organisation du code

| Élément | Fichier | Rôle |
|---|---|---|
| `ProfileUiState` | `ProfileViewModel.kt` | Data class qui regroupe tout l'état de l'écran, sans logique |
| `ProfileViewModel` | `ProfileViewModel.kt` | Possède l'état, l'expose en `StateFlow` et traite les actions (recherche, filtre, favoris) |
| `ProfileContainer` | `ProfileContainer.kt` | Récupère le ViewModel, collecte le `StateFlow` et transmet valeurs et callbacks à l'écran |
| `ProfileScreen` | `ProfileScreen.kt` | Écran principal stateless : affiche l'état reçu dans une `LazyColumn` |
| `ProjectCard` | `ProfileScreen.kt` | Carte d'un projet avec son bouton favori (cœur) |
| `ProjectSearchField` | `ProfileScreen.kt` | Champ de recherche, avec un bouton pour effacer |
| `FavoriteFilterChip` | `ProfileScreen.kt` | Chip « Favoris uniquement » |
| `ProjectCountText` | `ProfileScreen.kt` | Nombre de projets affichés, au singulier ou au pluriel |
| `EmptyProjectsMessage` | `ProfileScreen.kt` | Message quand aucun projet ne correspond |
| `ContactSection` | `ProfileScreen.kt` | Zone contact, avec l'état local afficher / masquer |
| `ProfileHeader`, `SkillsSection`, `SkillCard`, `TechnologyChip`… | `ProfileScreen.kt` | Composants d'affichage repris du devoir précédent |
| `Project`, `DeveloperProfile`, `enzoProfile` | `ProfileData.kt` | Modèles et données locales |
| `MainActivity` | `MainActivity.kt` | Affiche `ProfileContainer` dans le thème, sans gérer d'état |

Flux de l'écran :

```
MainActivity → ProfileContainer → ProfileViewModel (StateFlow) → ProfileScreen → ProjectCard
```

## 8. Previews

Les previews utilisent directement `ProfileScreen`, l'écran stateless, sans ViewModel. Chacune montre un état différent :

| Preview | État affiché |
|---|---|
| État initial (clair) | recherche vide, les 5 projets, aucun favori |
| Recherche + favoris (sombre) | recherche « kotlin », filtre favoris activé, plusieurs favoris : 2 projets affichés |
| Aucun résultat | recherche « swift » : le message « aucun projet » s'affiche |
| Autre profil (Camille) | les mêmes composables avec d'autres données |
| `SkillCard`, `ProjectCard` | composants seuls (carte favorite et non favorite) |

## 9. Captures d'écran

| Accueil | Recherche « kotlin » | Filtre « favoris uniquement » | Informations de contact |
|---|---|---|---|
| ![Accueil](docs/capture-accueil.png) | ![Recherche kotlin](docs/capture-recherche.png) | ![Filtre favoris](docs/capture-favoris.png) | ![Informations de contact](docs/capture-contact.png) |

- **Accueil** : le profil, la recherche vide et « 5 projets affichés ».
- **Recherche « kotlin »** : seuls les 2 projets qui utilisent Kotlin restent, et le compteur passe à « 2 projets affichés ».
- **Filtre « favoris uniquement »** : 3 projets ont été mis en favori (cœur plein), puis la chip a été activée : « 3 projets affichés ».
- **Informations de contact** : la zone a été ouverte avec le bouton « Afficher les informations de contact » (état local).

## Lancer le projet

Ouvrir le dossier dans Android Studio, puis lancer la configuration `app` sur un émulateur ou un téléphone (minSdk 26).
