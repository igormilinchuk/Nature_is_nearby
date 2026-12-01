package com.example.nature.ui.catalog

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nature.R
import com.example.nature.data.Observation
import com.example.nature.data.commonName
import com.example.nature.data.scientificName
import com.example.nature.ui.common.ObservationPhoto
import com.example.nature.ui.common.TagBadge
import com.example.nature.ui.common.shortPlace
import com.example.nature.ui.previewObservation
import com.example.nature.ui.theme.NatureTheme
import com.example.nature.ui.theme.ThemePreviews
import com.example.nature.ui.theme.extraColors
import com.example.nature.ui.theme.spacing

@Composable
fun ObservationCard(
    observation: Observation,
    showScientificNames: Boolean,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(spacing.border, MaterialTheme.colorScheme.outlineVariant)
    ) {
        val commonName = observation.commonName ?: stringResource(R.string.unknown_species)
        val scientificName = observation.scientificName
        val title = if (showScientificNames) scientificName ?: commonName else commonName
        val subtitle = if (showScientificNames) commonName.takeIf { scientificName != null } else scientificName
        Column {
            ObservationImage(observation, isFavorite, onFavoriteClick)
            Column(
                modifier = Modifier.padding(
                    horizontal = spacing.large,
                    vertical = spacing.medium
                )
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontStyle = if (showScientificNames && scientificName != null) FontStyle.Italic else FontStyle.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = if (showScientificNames) FontStyle.Normal else FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.small),
                    horizontalArrangement = Arrangement.spacedBy(spacing.large),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaItem(
                        icon = R.drawable.ic_place,
                        text = shortPlace(observation.placeGuess) ?: stringResource(R.string.value_unknown),
                        contentDescription = stringResource(R.string.label_place),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    MetaItem(
                        icon = R.drawable.ic_calendar,
                        text = observation.observedOn ?: stringResource(R.string.value_unknown),
                        contentDescription = stringResource(R.string.label_date)
                    )
                }
            }
        }
    }
}

@Composable
private fun ObservationImage(
    observation: Observation,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
    ) {
        ObservationPhoto(
            url = observation.photoUrl,
            contentDescription = observation.commonName,
            modifier = Modifier.fillMaxSize()
        )
        TaxonBadge(
            iconicTaxonName = observation.taxon?.iconicTaxonName,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(spacing.medium)
        )
        QualityBadge(
            qualityGrade = observation.qualityGrade,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(spacing.medium)
        )
        FavoriteButton(
            isFavorite = isFavorite,
            onClick = onFavoriteClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(spacing.small)
        )
    }
}

/** Бейдж групи поверх фото: суцільна «плашка» кольору фону, читається на будь-якому знімку. */
@Composable
internal fun TaxonBadge(
    iconicTaxonName: String?,
    modifier: Modifier = Modifier
) {
    TagBadge(
        text = stringResource(iconicTaxonLabel(iconicTaxonName)),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

/** Бейдж якості на суцільній «плашці»: «Підтверджено» — зелений акцент із галочкою, решта — приглушений. */
@Composable
internal fun QualityBadge(
    qualityGrade: String,
    modifier: Modifier = Modifier
) {
    val isResearch = qualityGrade == "research"
    TagBadge(
        text = stringResource(qualityLabel(qualityGrade)),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = if (isResearch) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        border = BorderStroke(MaterialTheme.spacing.border, MaterialTheme.colorScheme.outlineVariant),
        icon = if (isResearch) R.drawable.ic_badge_check else null,
        modifier = modifier
    )
}

/** Квадратна кнопка-сердечко поверх фото. В добірці — заповнене червоне. */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        contentColor = if (isFavorite) {
            MaterialTheme.extraColors.favorite
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(
                    if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
                ),
                contentDescription = stringResource(
                    if (isFavorite) R.string.favorite_remove else R.string.favorite_add
                ),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun MetaItem(
    @DrawableRes icon: Int,
    text: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal fun formatLocation(location: String?): String? =
    location?.split(",")
        ?.mapNotNull { it.trim().toDoubleOrNull() }
        ?.takeIf { it.size == 2 }
        ?.joinToString(", ") { "%.4f".format(java.util.Locale.US, it) }

@StringRes
internal fun iconicTaxonLabel(iconicTaxonName: String?): Int = when (iconicTaxonName) {
    "Mammalia" -> R.string.taxon_mammalia
    "Aves" -> R.string.taxon_aves
    "Reptilia" -> R.string.taxon_reptilia
    "Amphibia" -> R.string.taxon_amphibia
    "Insecta" -> R.string.taxon_insecta
    "Plantae" -> R.string.taxon_plantae
    "Fungi" -> R.string.taxon_fungi
    else -> R.string.taxon_other
}

@StringRes
internal fun qualityLabel(qualityGrade: String): Int = when (qualityGrade) {
    "research" -> R.string.quality_research
    "needs_id" -> R.string.quality_needs_id
    else -> R.string.quality_casual
}

@ThemePreviews
@Composable
private fun ObservationCardPreview() {
    NatureTheme {
        Surface {
            ObservationCard(
                observation = previewObservation,
                showScientificNames = false,
                isFavorite = true,
                onFavoriteClick = {},
                onClick = {},
                modifier = Modifier.padding(MaterialTheme.spacing.large)
            )
        }
    }
}
