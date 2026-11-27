package com.example.profilcompose

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// État complet de l'écran profil, regroupé dans un seul objet.
// Il décrit seulement ce que l'écran doit afficher : aucune logique ici.
data class ProfileUiState(
    // Informations fixes du profil (nom, rôle, compétences, contact…)
    val profile: DeveloperProfile,
    // Projets actuellement affichés, après la recherche et le filtre favoris
    val visibleProjects: List<Project> = profile.projects,
    // Texte saisi dans le champ de recherche
    val searchQuery: String = "",
    // true : seuls les projets favoris sont affichés
    val showOnlyFavorites: Boolean = false,
    // Identifiants des projets marqués comme favoris
    val favoriteProjectIds: Set<Int> = emptySet()
)

// ViewModel de l'écran profil : il possède l'état principal de l'écran
// et réagit aux actions de l'utilisateur. Il ne connaît aucun composable.
class ProfileViewModel : ViewModel() {

    private val profile: DeveloperProfile = enzoProfile

    // État modifiable : privé, seul le ViewModel peut le changer
    private val _uiState = MutableStateFlow(ProfileUiState(profile = profile))

    // État en lecture seule : public, l'interface l'observe
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // L'utilisateur tape dans le champ de recherche
    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { state ->
            val newState = state.copy(searchQuery = newQuery)
            newState.copy(visibleProjects = computeVisibleProjects(newState))
        }
    }

    // L'utilisateur active ou désactive le filtre « favoris uniquement »
    fun onToggleFavoriteFilter() {
        _uiState.update { state ->
            val newState = state.copy(showOnlyFavorites = !state.showOnlyFavorites)
            newState.copy(visibleProjects = computeVisibleProjects(newState))
        }
    }

    // L'utilisateur ajoute ou retire un projet des favoris.
    // La liste visible est aussi recalculée : si le filtre favoris est actif,
    // un projet retiré des favoris doit disparaître tout de suite.
    fun onFavoriteClick(projectId: Int) {
        _uiState.update { state ->
            val newFavoriteIds = if (projectId in state.favoriteProjectIds) {
                state.favoriteProjectIds - projectId
            } else {
                state.favoriteProjectIds + projectId
            }
            val newState = state.copy(favoriteProjectIds = newFavoriteIds)
            newState.copy(visibleProjects = computeVisibleProjects(newState))
        }
    }

    // Calcule les projets à afficher à partir d'un état : ne modifie rien,
    // retourne une nouvelle liste. La recherche porte sur le titre,
    // la description et les technologies, sans tenir compte des majuscules.
    private fun computeVisibleProjects(state: ProfileUiState): List<Project> {
        val query = state.searchQuery.trim()
        return profile.projects.filter { project ->
            val matchesSearch = query.isEmpty() ||
                project.title.contains(query, ignoreCase = true) ||
                project.description.contains(query, ignoreCase = true) ||
                project.technologies.any { it.contains(query, ignoreCase = true) }

            val matchesFavorite = !state.showOnlyFavorites || project.id in state.favoriteProjectIds

            matchesSearch && matchesFavorite
        }
    }
}
