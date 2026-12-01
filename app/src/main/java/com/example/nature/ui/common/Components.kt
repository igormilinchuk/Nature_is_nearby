package com.example.nature.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nature.ui.theme.spacing

/*
 * Невеликі компоненти в дусі shadcn/ui: тонка рамка outlineVariant, радіус 8–12 dp,
 * нейтральні кольори з теми. Ними користуються всі екрани.
 */

/** Верхня панель: заголовок, необов'язковий підзаголовок і лінія-роздільник знизу. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NatureTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            navigationIcon = navigationIcon,
            actions = {
                // Кнопки з рамкою мають зону дотику 48 dp, тож візуальний проміжок між ними вже є.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = MaterialTheme.spacing.extraSmall)
                ) {
                    actions()
                }
            }
        )
        HorizontalDivider(
            thickness = MaterialTheme.spacing.border,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

/** Квадратна кнопка-іконка з рамкою (variant="outline", size="icon" у shadcn). */
@Composable
fun OutlineIconButton(
    @DrawableRes icon: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(MaterialTheme.spacing.border, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                tint = if (tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Маленький бейдж: суцільний, з рамкою чи з іконкою — залежно від переданих кольорів. */
@Composable
fun TagBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    border: BorderStroke? = null,
    @DrawableRes icon: Int? = null
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        contentColor = contentColor,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall / 2
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
        ) {
            if (icon != null) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(text = text, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Картка-контейнер з рамкою (Card у shadcn). */
@Composable
fun OutlinedPanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(MaterialTheme.spacing.border, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}
