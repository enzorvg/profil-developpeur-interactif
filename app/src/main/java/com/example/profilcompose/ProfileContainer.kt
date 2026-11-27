package com.example.profilcompose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

// Container : la connexion entre le ViewModel et Compose.
// 1. il récupère le ViewModel avec viewModel() ;
// 2. il collecte le StateFlow avec collectAsState() ;
// 3. il transmet les valeurs de l'état à l'écran stateless ;
// 4. il transmet les fonctions du ViewModel comme callbacks.
// À chaque nouvel état publié par le ViewModel, uiState change et l'écran se recompose.
@Composable
fun ProfileContainer(
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileScreen(
        profile = uiState.profile,
        projects = uiState.visibleProjects,
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        showOnlyFavorites = uiState.showOnlyFavorites,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        favoriteProjectIds = uiState.favoriteProjectIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        onContactClick = onContactClick,
        modifier = modifier
    )
}
