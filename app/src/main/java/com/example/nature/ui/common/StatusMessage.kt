package com.example.nature.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nature.R
import com.example.nature.ui.theme.NatureTheme
import com.example.nature.ui.theme.ThemePreviews
import com.example.nature.ui.theme.spacing

/**
 * Спільний вигляд для порожніх станів і помилок (Empty State у shadcn):
 * іконка в квадраті з рамкою, заголовок, пояснення й основна кнопка.
 */
@Composable
fun StatusMessage(
    @DrawableRes icon: Int,
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier.padding(spacing.huge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            border = BorderStroke(spacing.border, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.large))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(spacing.extraSmall))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )
        Spacer(modifier = Modifier.height(spacing.extraLarge))
        Button(
            onClick = onAction,
            shape = MaterialTheme.shapes.medium
        ) {
            Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@ThemePreviews
@Composable
private fun StatusMessagePreview() {
    NatureTheme {
        Surface {
            StatusMessage(
                icon = R.drawable.ic_eco,
                title = "Нічого не знайдено",
                message = "У групі «Гриби» поблизу поки немає спостережень.",
                actionLabel = "Показати всі",
                onAction = {}
            )
        }
    }
}
