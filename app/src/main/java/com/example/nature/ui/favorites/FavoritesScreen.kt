package com.example.nature.ui.favorites

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nature.R
import com.example.nature.data.LoadError
import com.example.nature.ui.catalog.ObservationList
import com.example.nature.ui.common.ErrorContent
import com.example.nature.ui.common.NatureTopBar
import com.example.nature.ui.common.StatusMessage
import com.example.nature.ui.previewObservation
import com.example.nature.ui.theme.NatureTheme
import com.example.nature.ui.theme.ThemePreviews

@Composable
fun FavoritesRoute(
    onItemClick: (Long) -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FavoritesScreen(
        uiState = uiState,
        onItemClick = onItemClick,
        onFavoriteClick = viewModel::onToggleFavorite,
        onRetry = viewModel::onRetryClicked,
        onBrowseCatalog = onBrowseCatalog,
        modifier = modifier
    )
}

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onItemClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onRetry: () -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val count = uiState.favoriteIds.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            NatureTopBar(
                title = stringResource(R.string.favorites_title),
                subtitle = pluralStringResource(R.plurals.observations_count, count, count)
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (val content = uiState.content) {
            FavoritesContent.Loading -> Box(
                modifier = contentModifier,
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            is FavoritesContent.Error -> ErrorContent(
                error = content.error,
                onRetry = onRetry,
                modifier = contentModifier.verticalScroll(rememberScrollState())
            )
            FavoritesContent.Empty -> StatusMessage(
                icon = R.drawable.ic_favorite_border,
                title = stringResource(R.string.favorites_empty_title),
                message = stringResource(R.string.favorites_empty_message),
                actionLabel = stringResource(R.string.favorites_browse_catalog),
                onAction = onBrowseCatalog,
                modifier = contentModifier.verticalScroll(rememberScrollState())
            )
            is FavoritesContent.Success -> ObservationList(
                observations = content.observations,
                showScientificNames = uiState.showScientificNames,
                favoriteIds = uiState.favoriteIds,
                onItemClick = onItemClick,
                onFavoriteClick = onFavoriteClick,
                listState = listState,
                modifier = contentModifier
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FavoritesScreenPreview() {
    NatureTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(
                content = FavoritesContent.Success(listOf(previewObservation)),
                favoriteIds = setOf(previewObservation.id)
            ),
            onItemClick = {},
            onFavoriteClick = {},
            onRetry = {},
            onBrowseCatalog = {}
        )
    }
}

@ThemePreviews
@Composable
private fun FavoritesEmptyPreview() {
    NatureTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(content = FavoritesContent.Empty),
            onItemClick = {},
            onFavoriteClick = {},
            onRetry = {},
            onBrowseCatalog = {}
        )
    }
}

@ThemePreviews
@Composable
private fun FavoritesErrorPreview() {
    NatureTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(
                content = FavoritesContent.Error(LoadError.NoNetwork),
                favoriteIds = setOf(1L, 2L)
            ),
            onItemClick = {},
            onFavoriteClick = {},
            onRetry = {},
            onBrowseCatalog = {}
        )
    }
}
