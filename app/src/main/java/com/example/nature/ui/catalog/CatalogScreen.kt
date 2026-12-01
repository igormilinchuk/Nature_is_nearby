package com.example.nature.ui.catalog

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.example.nature.ui.common.formatCount
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nature.R
import com.example.nature.data.LoadError
import com.example.nature.data.Observation
import com.example.nature.data.SearchArea
import com.example.nature.data.TaxonFilter
import com.example.nature.ui.common.ErrorContent
import com.example.nature.ui.common.NatureTopBar
import com.example.nature.ui.common.OutlineIconButton
import com.example.nature.ui.common.StatusMessage
import com.example.nature.ui.previewObservation
import com.example.nature.ui.theme.NatureTheme
import com.example.nature.ui.theme.ThemePreviews
import com.example.nature.ui.theme.spacing

@Composable
fun CatalogRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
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
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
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
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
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
            NatureTopBar(
                title = stringResource(R.string.app_name),
                subtitle = catalogSubtitle(
                    shown = count,
                    total = uiState.counts[uiState.selectedFilter]?.takeIf { searchQuery.isBlank() }
                ),
                actions = {
                    OutlineIconButton(
                        icon = R.drawable.ic_favorite_border,
                        contentDescription = stringResource(R.string.favorites_title),
                        onClick = onFavoritesClick
                    )
                    ThemeToggleButton(isDarkTheme = isDarkTheme, onToggle = onToggleTheme)
                    OutlineIconButton(
                        icon = R.drawable.ic_settings,
                        contentDescription = stringResource(R.string.settings_title),
                        onClick = onSettingsClick
                    )
                }
            )
        }
    ) { innerPadding ->
        val spacing = MaterialTheme.spacing
        // Пошук, групи й рядок з радіусом — перші елементи того самого LazyColumn, що й картки:
        // вони прокручуються разом зі списком і не з'їдають екран в альбомній орієнтації.
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = spacing.large),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "search", contentType = "search") {
                    SearchField(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        onSearch = onSearchSubmit,
                        onClear = onClearSearch
                    )
                }
                item(key = "filters", contentType = "filters") {
                    TaxonFilterRow(
                        options = uiState.filters,
                        selected = uiState.selectedFilter,
                        counts = if (searchQuery.isBlank()) uiState.counts else emptyMap(),
                        onSelect = onFilterSelected
                    )
                }
                item(key = "area", contentType = "area") {
                    SearchAreaInfo(
                        isUserLocation = uiState.searchArea.isUserLocation,
                        message = uiState.locationMessage,
                        isLocating = uiState.isLocating,
                        onLocationClick = onLocationClick
                    )
                }
                val stateModifier = Modifier.fillMaxWidth()
                when (val content = uiState.content) {
                    CatalogContent.Loading -> item(key = "loading", contentType = "state") {
                        Box(
                            modifier = Modifier
                                .fillParentMaxWidth()
                                .padding(vertical = spacing.huge * 2),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is CatalogContent.Error -> item(key = "error", contentType = "state") {
                        ErrorContent(
                            error = content.error,
                            onRetry = onRetry,
                            modifier = stateModifier
                        )
                    }
                    CatalogContent.Empty -> item(key = "empty", contentType = "state") {
                        StatusMessage(
                            icon = R.drawable.ic_eco,
                            title = stringResource(R.string.empty_title),
                            message = stringResource(
                                R.string.empty_message,
                                stringResource(uiState.selectedFilter.label)
                            ),
                            actionLabel = stringResource(R.string.empty_show_all),
                            onAction = onShowAll,
                            modifier = stateModifier
                        )
                    }
                    is CatalogContent.NoSearchResults -> item(key = "no-results", contentType = "state") {
                        StatusMessage(
                            icon = R.drawable.ic_search_off,
                            title = stringResource(R.string.search_empty_title, content.query),
                            message = stringResource(R.string.search_empty_message),
                            actionLabel = stringResource(R.string.search_clear),
                            onAction = onClearSearch,
                            modifier = stateModifier
                        )
                    }
                    is CatalogContent.Success -> items(
                        items = content.observations,
                        key = { observation -> observation.id },
                        contentType = { "observation" }
                    ) { observation ->
                        ObservationCard(
                            observation = observation,
                            showScientificNames = uiState.showScientificNames,
                            isFavorite = observation.id in uiState.favoriteIds,
                            onFavoriteClick = { onFavoriteClick(observation.id) },
                            onClick = { onItemClick(observation.id) },
                            modifier = Modifier.padding(
                                start = spacing.large,
                                end = spacing.large,
                                top = spacing.extraSmall,
                                bottom = spacing.medium
                            )
                        )
                    }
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
    onItemClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(
            start = spacing.large,
            end = spacing.large,
            top = spacing.extraSmall,
            bottom = spacing.large
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.large)
    ) {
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
    val spacing = MaterialTheme.spacing
    val rowState = rememberLazyListState()
    val fadeWidth = spacing.extraLarge
    LazyRow(
        state = rowState,
        modifier = modifier
            .fillMaxWidth()
            .edgeFade(
                fadeStart = rowState.canScrollBackward,
                fadeEnd = rowState.canScrollForward,
                width = fadeWidth
            ),
        contentPadding = PaddingValues(horizontal = spacing.large, vertical = spacing.small),
        horizontalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        items(options, key = { option -> option.name }) { option ->
            val isSelected = option == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(option) },
                label = {
                    val label = stringResource(option.label)
                    Text(
                        text = counts[option]?.let { "$label · ${formatCount(it)}" } ?: label,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                shape = MaterialTheme.shapes.medium,
                // Як Toggle у shadcn: вибране — зелений акцент, решта — приглушені «плашки».
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                    selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                ),
                border = null
            )
        }
    }
}

/**
 * Поле пошуку як Input у shadcn: 40 dp заввишки, тонка рамка, у фокусі — контрастніша.
 * Зроблене на BasicTextField, бо стандартне OutlinedTextField не буває нижчим за 56 dp.
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val spacing = MaterialTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = spacing.large, end = spacing.large, top = spacing.medium),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.onSurface),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
                focusManager.clearFocus()
            }
        ),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .border(
                        width = spacing.border,
                        color = if (isFocused) colors.onSurfaceVariant else colors.outlineVariant,
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(start = spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    tint = if (isFocused) colors.onSurface else colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = spacing.small),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClear, modifier = Modifier.size(40.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.search_clear),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    )
}

/**
 * Підзаголовок каталогу: «30 з 493 717 спостережень», якщо відома загальна кількість
 * для вибраної групи, інакше просто «30 спостережень».
 */
@Composable
private fun catalogSubtitle(shown: Int, total: Int?): String =
    if (total != null && total > shown) {
        pluralStringResource(R.plurals.observations_shown_of, total, shown, formatCount(total))
    } else {
        pluralStringResource(R.plurals.observations_count, shown, shown)
    }

/**
 * М'яке згасання країв ряду, що гортається: показує, що за краєм є ще чипи.
 * Чорний/прозорий тут — не кольори інтерфейсу, а маска прозорості (BlendMode.DstIn).
 */
private fun Modifier.edgeFade(fadeStart: Boolean, fadeEnd: Boolean, width: Dp): Modifier =
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fadePx = width.toPx()
            if (fadeStart) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                        startX = 0f,
                        endX = fadePx
                    ),
                    size = Size(fadePx, size.height),
                    blendMode = BlendMode.DstIn
                )
            }
            if (fadeEnd) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Black, Color.Transparent),
                        startX = size.width - fadePx,
                        endX = size.width
                    ),
                    topLeft = Offset(size.width - fadePx, 0f),
                    size = Size(fadePx, size.height),
                    blendMode = BlendMode.DstIn
                )
            }
        }

/** Кнопка теми: у світлій схемі показує місяць («увімкнути темну»), у темній — сонце. */
@Composable
fun ThemeToggleButton(
    isDarkTheme: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlineIconButton(
        icon = if (isDarkTheme) R.drawable.ic_sun else R.drawable.ic_moon,
        contentDescription = stringResource(
            if (isDarkTheme) R.string.theme_toggle_to_light else R.string.theme_toggle_to_dark
        ),
        onClick = onToggle,
        modifier = modifier
    )
}

/** Рядок з областю пошуку й маленькою кнопкою «Біля мене» (variant="outline", size="sm"). */
@Composable
private fun SearchAreaInfo(
    isUserLocation: Boolean,
    message: LocationMessage?,
    isLocating: Boolean,
    onLocationClick: () -> Unit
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
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = spacing.large, end = spacing.large, bottom = spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (message != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(
            onClick = onLocationClick,
            enabled = !isLocating,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(spacing.border, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            contentPadding = PaddingValues(horizontal = spacing.medium),
            modifier = Modifier.height(32.dp)
        ) {
            if (isLocating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_my_location),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(spacing.extraSmall))
            Text(
                text = stringResource(R.string.action_near_me),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun CatalogPreviewScreen(state: CatalogUiState, query: String) {
    CatalogScreen(
        uiState = state,
        isDarkTheme = isSystemInDarkTheme(),
        onToggleTheme = {},
        searchQuery = query,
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

@ThemePreviews
@Composable
private fun CatalogScreenPreview() {
    NatureTheme {
        CatalogPreviewScreen(
            CatalogUiState(
                content = CatalogContent.Success(listOf(previewObservation)),
                favoriteIds = setOf(previewObservation.id),
                counts = mapOf(TaxonFilter.ALL to 1240, TaxonFilter.MAMMALIA to 86)
            ),
            ""
        )
    }
}

@ThemePreviews
@Composable
private fun CatalogEmptyPreview() {
    NatureTheme {
        CatalogPreviewScreen(
            CatalogUiState(content = CatalogContent.Empty, selectedFilter = TaxonFilter.FUNGI),
            ""
        )
    }
}

@ThemePreviews
@Composable
private fun CatalogNoSearchResultsPreview() {
    NatureTheme {
        CatalogPreviewScreen(
            CatalogUiState(content = CatalogContent.NoSearchResults("єдиноріг")),
            "єдиноріг"
        )
    }
}

@ThemePreviews
@Composable
private fun CatalogErrorPreview() {
    NatureTheme {
        CatalogPreviewScreen(
            CatalogUiState(content = CatalogContent.Error(LoadError.NoNetwork)),
            ""
        )
    }
}
