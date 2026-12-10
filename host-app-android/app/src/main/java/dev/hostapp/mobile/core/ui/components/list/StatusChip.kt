package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.core.ui.theme.PearlPair
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.RequestStatus

/** Статус = точка + слово: цвет никогда не единственный носитель смысла. */
@Composable
fun StatusBadge(
    status: RequestStatus,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = status.pair()
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.container)
            .heightIn(min = if (compact) 22.dp else 24.dp)
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(colors.content),
        )
        Spacer(Modifier.size(6.dp))
        Text(
            text = status.label(),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
            color = colors.content,
            maxLines = 1,
        )
    }
}

private fun RequestStatus.label(): String = when (this) {
    RequestStatus.CREATED -> RequestStatusLabels.CREATED
    RequestStatus.APPROVED -> RequestStatusLabels.APPROVED
    RequestStatus.REJECTED -> RequestStatusLabels.REJECTED
    RequestStatus.COMPLETED -> RequestStatusLabels.COMPLETED
    RequestStatus.CANCELLED -> RequestStatusLabels.CANCELLED
}

@Composable
private fun RequestStatus.pair(): PearlPair {
    val c = PearlTheme.colors
    return when (this) {
        RequestStatus.CREATED -> c.statusNew
        RequestStatus.APPROVED -> c.statusInProgress // по ТЗ: имя токена statusInProgress не меняем
        RequestStatus.REJECTED -> c.statusRejected
        RequestStatus.COMPLETED -> c.statusDone
        RequestStatus.CANCELLED -> c.statusCancelled
    }
}
