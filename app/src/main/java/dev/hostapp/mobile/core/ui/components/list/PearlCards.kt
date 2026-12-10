package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.RequestItem
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.servers.domain.ServerItem

/** Карточка заявки обычного списка: код, название, ресурс, статус, дата. */
@Composable
fun RequestCard(
    item: RequestItem,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val description = buildString {
        append(item.id)
        append(", ")
        append(item.title)
        append(", ")
        append(item.serverName ?: "Без сервера")
        append(", ")
        append(item.author)
        append(", ")
        append(item.createdAt)
        append(", ")
        append(
            when (item.status) {
                RequestStatus.CREATED -> RequestStatusLabels.CREATED
                RequestStatus.APPROVED -> RequestStatusLabels.APPROVED
                RequestStatus.REJECTED -> RequestStatusLabels.REJECTED
                RequestStatus.COMPLETED -> RequestStatusLabels.COMPLETED
                RequestStatus.CANCELLED -> RequestStatusLabels.CANCELLED
            },
        )
    }
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 108.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .semantics(mergeDescendants = true) { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.id,
                    style = PearlTheme.mono.monoLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = item.createdAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.serverName ?: "Без сервера",
                    style = PearlTheme.mono.monoBody,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = item.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(status = item.status)
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = PearlIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
    CardSurface(onClick = onClick, modifier = modifier) { content() }
}

/** Карточка сервера: плитка с иконкой, hostname, ОС, теги и IP. */
@Composable
fun ServerCard(
    item: ServerItem,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val description = buildString {
        append(item.name)
        append(", ")
        append(item.os)
        append(", IP ")
        append(item.address)
        if (item.tags.isNotEmpty()) {
            append(", ")
            append(item.tags.joinToString(", "))
        }
    }
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 102.dp)
                .padding(14.dp)
                .semantics(mergeDescendants = true) { contentDescription = description },
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(PearlShape.tile)
                    .background(
                        Brush.linearGradient(
                            listOf(PearlTheme.colors.navIndicator, MaterialTheme.colorScheme.background),
                        ),
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, PearlShape.tile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = PearlIcons.Server,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        style = PearlTheme.mono.monoTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = PearlIcons.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = item.os,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        item.tags.take(2).forEach { tag -> PearlTagChip(text = tag) }
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.background) {
                        Text(
                            text = item.address,
                            style = PearlTheme.mono.monoLabel,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
    CardSurface(onClick = onClick, modifier = modifier) { content() }
}

@Composable
private fun CardSurface(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = PearlShape.card,
            color = PearlTheme.colors.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            content = content,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = PearlShape.card,
            color = PearlTheme.colors.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            content = content,
        )
    }
}
