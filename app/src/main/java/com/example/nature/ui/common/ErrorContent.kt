package com.example.nature.ui.common

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.nature.R
import com.example.nature.data.LoadError
import com.example.nature.ui.theme.NatureTheme
import com.example.nature.ui.theme.ThemePreviews

@Composable
fun ErrorContent(
    error: LoadError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = when (error) {
        LoadError.NoNetwork -> stringResource(R.string.error_no_network_title)
        is LoadError.Server -> stringResource(R.string.error_server_title)
        LoadError.BadResponse -> stringResource(R.string.error_bad_response_title)
        LoadError.Unknown -> stringResource(R.string.error_unknown_title)
    }
    val message = when (error) {
        LoadError.NoNetwork -> stringResource(R.string.error_no_network_message)
        is LoadError.Server -> stringResource(R.string.error_server_message, error.code)
        LoadError.BadResponse -> stringResource(R.string.error_bad_response_message)
        LoadError.Unknown -> stringResource(R.string.error_unknown_message)
    }
    val icon = when (error) {
        LoadError.NoNetwork -> R.drawable.ic_cloud_off
        else -> R.drawable.ic_error_outline
    }

    StatusMessage(
        icon = icon,
        title = title,
        message = message,
        actionLabel = stringResource(R.string.action_retry),
        onAction = onRetry,
        isError = true,
        modifier = modifier
    )
}

@ThemePreviews
@Composable
private fun ErrorContentNoNetworkPreview() {
    NatureTheme {
        Surface {
            ErrorContent(error = LoadError.NoNetwork, onRetry = {})
        }
    }
}

@ThemePreviews
@Composable
private fun ErrorContentServerPreview() {
    NatureTheme {
        Surface {
            ErrorContent(error = LoadError.Server(503), onRetry = {})
        }
    }
}
