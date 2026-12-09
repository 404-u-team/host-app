package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.RequestItem
import dev.hostapp.mobile.feature.servers.domain.ServerItem

@Composable
fun RequestCard(item: RequestItem, onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val content = @Composable {
        Column(Modifier.fillMaxWidth().padding(PearlTheme.spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.id, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                RequestStatusChip(item.status)
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!item.serverName.isNullOrBlank()) {
                Text(item.serverName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text("${item.author} · ${item.createdAt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = PearlTheme.colors.card, tonalElevation = PearlTheme.elevation.level1) { content() }
    } else {
        Surface(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = PearlTheme.colors.card, tonalElevation = PearlTheme.elevation.level1) { content() }
    }
}

@Composable
fun ServerCard(item: ServerItem, onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val content = @Composable {
        Column(Modifier.fillMaxWidth().padding(PearlTheme.spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.xs)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(item.address, style = PearlTheme.mono.monoBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(item.os, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (item.tags.isNotEmpty()) {
                Text(item.tags.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = PearlTheme.colors.card, tonalElevation = PearlTheme.elevation.level1) { content() }
    } else {
        Surface(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = PearlTheme.colors.card, tonalElevation = PearlTheme.elevation.level1) { content() }
    }
}
