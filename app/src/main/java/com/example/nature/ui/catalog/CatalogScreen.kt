package com.example.nature.ui.catalog

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nature.R
import com.example.nature.ui.previewObservation
import com.example.nature.data.Observation
import com.example.nature.data.SearchArea
import com.example.nature.data.TaxonFilter
import com.example.nature.ui.common.ErrorContent
import com.example.nature.ui.theme.NatureTheme

@Composable
fun CatalogRoute(
    onItemClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onLocationPermissionResult(granted)
    }
    CatalogScreen(
        uiState = uiState,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSearchSubmit = viewModel::onSearchSubmit,
        onClearSearch = viewModel::onClearSearch,
        onLocationClick = {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        },
        onFilterSelected = viewModel::onFilterSelected,
        onShowAll = viewModel::onShowAllClicked,
        onRetry = viewModel::onRetryClicked,
        onRefresh = viewModel::onRefresh,
        onItemClick = onItemClick,
        onFavoriteClick = viewModel::onToggleFavorite,
        onSettingsClick = onSettingsClick,
        onFavoritesClick = onFavoritesClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: CatalogUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onClearSearch: () -> Unit,
    onLocationClick: () -> Unit,
    onFilterSelected: (TaxonFilter) -> Unit,
    onShowAll: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onItemClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val count = (uiState.content as? CatalogContent.Success)?.observations?.size ?: 0
    val listState = rememberLazyListState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = pluralStringResource(
                                R.plurals.observations_count,
                                count,
                                count
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    if (uiState.isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(12.dp)
                                .size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = onLocationClick) {
                            Icon(
                                painter = painterResource(R.drawable.ic_my_location),
                                contentDescription = stringResource(R.string.action_search_near_me)
                            )
                        }
                    }
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorite_border),
                            contentDescription = stringResource(R.string.favorites_title)
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onSearch = onSearchSubmit,
                onClear = onClearSearch
            )
            TaxonFilterRow(
                options = uiState.filters,
                selected = uiState.selectedFilter,
                counts = if (searchQuery.isBlank()) uiState.counts else emptyMap(),
                onSelect = onFilterSelected
            )
            SearchAreaInfo(
                isUserLocation = uiState.searchArea.isUserLocation,
                message = uiState.locationMessage
            )

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when (val content = uiState.content) {
                    CatalogContent.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    is CatalogContent.Error -> ErrorContent(
                        error = content.error,
                        onRetry = onRetry,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    )
                    CatalogContent.Empty -> EmptyState(
                        filter = uiState.selectedFilter,
                        onShowAll = onShowAll,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    )
                    is CatalogContent.NoSearchResults -> NoSearchResultsState(
                        query = content.query,
                        onClear = onClearSearch,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    )
                    is CatalogContent.Success -> ObservationList(
                        observations = content.observations,
                        showScientificNames = uiState.showScientificNames,
                        favoriteIds = uiState.favoriteIds,
                        header = stringResource(R.string.catalog_header),
                        onItemClick = onItemClick,
                        onFavoriteClick = onFavoriteClick,
                        listState = listState,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun ObservationList(
    observations: List<Observation>,
    showScientificNames: Boolean,
    favoriteIds: Set<Long>,
    header: String,
    onItemClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header", contentType = "header") {
            Text(
                text = header,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(
            items = observations,
            key = { observation -> observation.id },
            contentType = { "observation" }
        ) { observation ->
            ObservationCard(
                observation = observation,
                showScientificNames = showScientificNames,
                isFavorite = observation.id in favoriteIds,
                onFavoriteClick = { onFavoriteClick(observation.id) },
                onClick = { onItemClick(observation.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxonFilterRow(
    options: List<TaxonFilter>,
    selected: TaxonFilter,
    counts: Map<TaxonFilter, Int>,
    onSelect: (TaxonFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options, key = { option -> option.name }) { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = {
                    val label = stringResource(option.label)
                    Text(counts[option]?.let { "$label · $it" } ?: label)
                }
            )
        }
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
                focusManager.clearFocus()
            }
        )
    )
}

@Composable
private fun NoSearchResultsState(
    query: String,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.search_empty_title, query),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.search_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onClear) {
            Text(stringResource(R.string.search_clear))
        }
    }
}

@Composable
private fun EmptyState(
    filter: TaxonFilter,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_message, stringResource(filter.label)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onShowAll) {
            Text(stringResource(R.string.empty_show_all))
        }
    }
}

@Composable
private fun SearchAreaInfo(
    isUserLocation: Boolean,
    message: LocationMessage?
) {
    val text = when (message) {
        LocationMessage.PERMISSION_DENIED -> stringResource(R.string.location_permission_denied, SearchArea.RADIUS_KM)
        LocationMessage.UNAVAILABLE -> stringResource(R.string.location_unavailable, SearchArea.RADIUS_KM)
        null -> if (isUserLocation) {
            stringResource(R.string.search_area_user, SearchArea.RADIUS_KM)
        } else {
            stringResource(R.string.search_area_default, SearchArea.RADIUS_KM)
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = if (message != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    NatureTheme {
        CatalogScreen(
            uiState = CatalogUiState(content = CatalogContent.Success(listOf(previewObservation))),
            searchQuery = "",
            onSearchQueryChange = {},
            onSearchSubmit = {},
            onClearSearch = {},
            onLocationClick = {},
            onFilterSelected = {},
            onShowAll = {},
            onRetry = {},
            onRefresh = {},
            onItemClick = {},
            onFavoriteClick = {},
            onSettingsClick = {},
            onFavoritesClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TaxonFilterRowPreview() {
    NatureTheme {
        TaxonFilterRow(
            options = TaxonFilter.entries,
            selected = TaxonFilter.AVES,
            counts = mapOf(TaxonFilter.ALL to 1240, TaxonFilter.AVES to 312),
            onSelect = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 320)
@Composable
private fun NoSearchResultsPreview() {
    NatureTheme {
        NoSearchResultsState(query = "єдиноріг", onClear = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 320)
@Composable
private fun EmptyStatePreview() {
    NatureTheme {
        EmptyState(filter = TaxonFilter.FUNGI, onShowAll = {})
    }
}
