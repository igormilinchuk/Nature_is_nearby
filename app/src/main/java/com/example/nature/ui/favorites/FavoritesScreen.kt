package com.example.nature.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nature.R
import com.example.nature.ui.catalog.ObservationList
import com.example.nature.ui.common.ErrorContent
import com.example.nature.ui.previewObservation
import com.example.nature.ui.theme.NatureTheme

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

@OptIn(ExperimentalMaterial3Api::class)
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
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.favorites_title),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = pluralStringResource(R.plurals.observations_count, count, count),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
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
                modifier = contentModifier
            )
            FavoritesContent.Empty -> EmptyFavorites(
                onBrowseCatalog = onBrowseCatalog,
                modifier = contentModifier
            )
            is FavoritesContent.Success -> ObservationList(
                observations = content.observations,
                showScientificNames = uiState.showScientificNames,
                favoriteIds = uiState.favoriteIds,
                header = stringResource(R.string.favorites_header),
                onItemClick = onItemClick,
                onFavoriteClick = onFavoriteClick,
                listState = listState,
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun EmptyFavorites(
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_favorite_border),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.favorites_empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.favorites_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBrowseCatalog) {
            Text(stringResource(R.string.favorites_browse_catalog))
        }
    }
}

@Preview(showBackground = true)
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

@Preview(showBackground = true)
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
