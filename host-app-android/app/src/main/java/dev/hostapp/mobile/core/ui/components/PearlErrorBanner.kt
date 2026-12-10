package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/** Плашка ошибки: errorContainer, заголовок, текст, ID запроса и необязательное действие. */
@Composable
fun PearlErrorBanner(
    banner: ErrorBanner,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(PearlShape.tile)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(PearlTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.xs),
    ) {
        if (banner.title != null) {
            Text(banner.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
        }
        Text(banner.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
        if (banner.correlationId != null) {
            Text(
                text = "ID запроса: ${banner.correlationId}",
                style = PearlTheme.mono.monoLabel,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}
