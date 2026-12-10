package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.servers.domain.Server

/** Карточка заявки обычного списка: код, название, ОС и ресурсы, статус, дата. */
@Composable
fun RequestCard(
    item: Request,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val resources = resourceSummary(item.cpuCores, item.ramGb, item.diskGb)
    val created = displayDate(item.createdAt)
    val updated = displayDate(item.updatedAt)
    val dateLabel = if (updated != created) "$created · изм. $updated" else created
    val description = buildString {
        append(item.externalId)
        append(", ")
        append(item.title)
        append(", ")
        append(item.os)
        append(", ")
        append(resources)
        append(", ")
        append(RequestStatusLabels.of(item.status.name))
        append(", ")
        append(typeLabel(item.type))
        if (item.urgent) {
            append(", срочная")
        }
        append(", создана ")
        append(item.createdAt)
        append(", обновлена ")
        append(item.updatedAt)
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
                    text = item.externalId,
                    style = PearlTheme.mono.monoLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.os} · $resources",
                style = PearlTheme.mono.monoBody,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(status = item.status)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = typeLabel(item.type),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                if (item.urgent) {
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "Срочно",
                        style = PearlTheme.mono.monoLabel,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                    )
                }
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

/** Карточка сервера: плитка с иконкой, hostname, ОС, ресурсы и IP. */
@Composable
fun ServerCard(
    item: Server,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val resources = resourceSummary(item.cpuCores, item.ramGb, item.diskGb)
    val ipSummary = ipSummary(item)
    val description = buildString {
        append(item.hostname)
        append(", ")
        append(item.os ?: "ОС не указана")
        append(", ")
        append(resources)
        append(", IP ")
        append((item.ipv4Addresses + item.ipv6Addresses).joinToString(", ").ifEmpty { "не указан" })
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
                        text = item.hostname,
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
                    text = item.os ?: "ОС не указана",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = resources,
                        style = PearlTheme.mono.monoLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.background) {
                        Text(
                            text = ipSummary,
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

private fun typeLabel(type: RequestType): String = when (type) {
    RequestType.CREATE -> "Создание"
    RequestType.CHANGE -> "Изменение"
    RequestType.CANCEL -> "Отмена"
}

private fun resourceSummary(cpuCores: Int, ramGb: Int, diskGb: Int): String =
    "$cpuCores CPU · $ramGb ГБ RAM · $diskGb ГБ"

private fun ipSummary(server: Server): String {
    val ipv4 = server.ipv4Addresses
    val first = ipv4.firstOrNull() ?: server.ipv6Addresses.firstOrNull() ?: return "IP не указан"
    val rest = if (ipv4.size > 1) " +${ipv4.size - 1}" else ""
    return first + rest
}

/** Домен хранит ISO-строки; карточка показывает дату в привычном виде. */
private fun displayDate(raw: String): String {
    val parts = raw.substringBefore('T').split('-')
    return if (parts.size == 3 && parts.all { it.isNotEmpty() }) {
        "${parts[2]}.${parts[1]}.${parts[0]}"
    } else {
        raw
    }
}
