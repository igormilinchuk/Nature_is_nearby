package com.example.nature.ui.detail

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nature.R
import com.example.nature.data.LoadError
import com.example.nature.data.Observation
import com.example.nature.data.commonName
import com.example.nature.data.scientificName
import com.example.nature.ui.catalog.QualityBadge
import com.example.nature.ui.catalog.formatLocation
import com.example.nature.ui.catalog.iconicTaxonLabel
import com.example.nature.ui.common.ErrorContent
import com.example.nature.ui.common.NatureTopBar
import com.example.nature.ui.common.ObservationPhoto
import com.example.nature.ui.common.OutlineIconButton
import com.example.nature.ui.common.OutlinedPanel
import com.example.nature.ui.common.StatusMessage
import com.example.nature.ui.previewObservation
import com.example.nature.ui.theme.NatureTheme
import com.example.nature.ui.theme.ThemePreviews
import com.example.nature.ui.theme.extraColors
import com.example.nature.ui.theme.spacing

@Composable
fun ObservationDetailRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ObservationDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ObservationDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = viewModel::onRetryClicked,
        onFavoriteClick = viewModel::onToggleFavorite,
        modifier = modifier
    )
}

@Composable
fun ObservationDetailScreen(
    uiState: ObservationDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val observation = uiState.observation

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            NatureTopBar(
                title = stringResource(R.string.detail_title),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (observation != null) {
                        OutlineIconButton(
                            icon = if (uiState.isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border,
                            contentDescription = stringResource(
                                if (uiState.isFavorite) R.string.favorite_remove else R.string.favorite_add
                            ),
                            onClick = onFavoriteClick,
                            tint = if (uiState.isFavorite) {
                                MaterialTheme.extraColors.favorite
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when {
            uiState.isLoading -> Box(
                modifier = contentModifier,
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            uiState.error != null -> ErrorContent(
                error = uiState.error,
                onRetry = onRetry,
                modifier = contentModifier.verticalScroll(rememberScrollState())
            )
            observation == null -> StatusMessage(
                icon = R.drawable.ic_search_off,
                title = stringResource(R.string.detail_not_found_title),
                message = stringResource(R.string.detail_not_found_message, uiState.observationId),
                actionLabel = stringResource(R.string.detail_not_found_action),
                onAction = onBackClick,
                modifier = contentModifier.verticalScroll(rememberScrollState())
            )
            else -> ObservationDetailContent(
                observation = observation,
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun ObservationDetailContent(
    observation: Observation,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val spacing = MaterialTheme.spacing
    val unknown = stringResource(R.string.value_unknown)

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(spacing.large)
    ) {
        // Фото з рамкою. Група — у плитці нижче, тож бейдж на фото не дублюємо.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // В альбомній орієнтації фото не більше ~45 % висоти екрана, щоб під ним було видно назву.
                .height(minOf(240.dp, LocalConfiguration.current.screenHeightDp.dp * 0.45f))
                .clip(MaterialTheme.shapes.large)
                .border(spacing.border, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
        ) {
            ObservationPhoto(
                url = observation.photoUrl,
                contentDescription = observation.commonName,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(spacing.large))
        Text(
            text = observation.commonName ?: stringResource(R.string.unknown_species),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        observation.scientificName?.let { scientificName ->
            Text(
                text = scientificName,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(spacing.small))
        QualityBadge(qualityGrade = observation.qualityGrade)

        Spacer(modifier = Modifier.height(spacing.large))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
            FactTile(
                icon = R.drawable.ic_calendar,
                label = R.string.label_date,
                value = observation.observedOn ?: unknown,
                modifier = Modifier.weight(1f)
            )
            FactTile(
                icon = R.drawable.ic_eco,
                label = R.string.label_taxon_group,
                value = stringResource(iconicTaxonLabel(observation.taxon?.iconicTaxonName)),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(spacing.medium))
        DetailSection(title = R.string.detail_section_observation) {
            DetailRow(R.string.label_species_guess, observation.speciesGuess ?: unknown)
            DetailRow(R.string.label_place, observation.placeGuess ?: unknown)
            DetailRow(R.string.label_location, formatLocation(observation.location) ?: unknown)
            DetailRow(R.string.label_rank, rankLabel(observation.taxon?.rank) ?: unknown)
            DetailRow(R.string.label_observation_id, observation.id.toString())
            observation.taxon?.let { taxon ->
                DetailRow(R.string.label_taxon_id, taxon.id.toString(), showDivider = false)
            }
        }

        observation.description?.let { description ->
            Spacer(modifier = Modifier.height(spacing.medium))
            DetailSection(title = R.string.detail_section_description) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        val observationUri = observation.uri
        val wikipediaUrl = observation.taxon?.wikipediaUrl
        if (observationUri != null || wikipediaUrl != null) {
            Spacer(modifier = Modifier.height(spacing.medium))
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                if (observationUri != null) {
                    LinkButton(
                        text = stringResource(R.string.link_inaturalist),
                        onClick = { uriHandler.openUri(observationUri) }
                    )
                }
                if (wikipediaUrl != null) {
                    LinkButton(
                        text = stringResource(R.string.link_wikipedia),
                        onClick = { uriHandler.openUri(wikipediaUrl) }
                    )
                }
            }
        }
    }
}

/** Кнопка-посилання з рамкою (variant="outline" у shadcn) і значком «відкрити зовні». */
@Composable
private fun LinkButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(MaterialTheme.spacing.border, MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_external_link),
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
}

/** Плитка з одним коротким фактом: іконка, підпис, значення. */
@Composable
private fun FactTile(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    value: String,
    modifier: Modifier = Modifier
) {
    OutlinedPanel(modifier = modifier) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall / 2)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(bottom = MaterialTheme.spacing.extraSmall)
                    .size(18.dp)
            )
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DetailSection(
    @StringRes title: Int,
    content: @Composable () -> Unit
) {
    OutlinedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleSmall
            )
            content()
        }
    }
}

/** Рядок «підпис — значення» з тонкою лінією знизу, як у таблицях shadcn. */
@Composable
private fun DetailRow(
    @StringRes label: Int,
    value: String,
    showDivider: Boolean = true
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(140.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = MaterialTheme.spacing.border,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.small)
            )
        }
    }
}

private fun rankLabel(rank: String?): String? = when (rank) {
    "species" -> "вид"
    "subspecies" -> "підвид"
    "genus" -> "рід"
    else -> rank
}

@ThemePreviews
@Composable
private fun ObservationDetailScreenPreview() {
    NatureTheme {
        ObservationDetailScreen(
            uiState = ObservationDetailUiState(
                observationId = previewObservation.id,
                isLoading = false,
                observation = previewObservation,
                isFavorite = true
            ),
            onBackClick = {},
            onRetry = {},
            onFavoriteClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun ObservationDetailNotFoundPreview() {
    NatureTheme {
        ObservationDetailScreen(
            uiState = ObservationDetailUiState(observationId = 42, isLoading = false),
            onBackClick = {},
            onRetry = {},
            onFavoriteClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun ObservationDetailErrorPreview() {
    NatureTheme {
        ObservationDetailScreen(
            uiState = ObservationDetailUiState(
                observationId = 42,
                isLoading = false,
                error = LoadError.Server(503)
            ),
            onBackClick = {},
            onRetry = {},
            onFavoriteClick = {}
        )
    }
}
