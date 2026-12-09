package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.core.ui.theme.PearlPair
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.RequestStatus

@Composable
fun RequestStatusChip(status: RequestStatus, modifier: Modifier = Modifier) {
    val colors = status.pair()
    val label = when (status) {
        RequestStatus.CREATED -> RequestStatusLabels.CREATED
        RequestStatus.APPROVED -> RequestStatusLabels.APPROVED
        RequestStatus.REJECTED -> RequestStatusLabels.REJECTED
        RequestStatus.COMPLETED -> RequestStatusLabels.COMPLETED
        RequestStatus.CANCELLED -> RequestStatusLabels.CANCELLED
    }
    Surface(modifier = modifier, shape = MaterialTheme.shapes.small, color = colors.container) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.content,
            modifier = Modifier.padding(horizontal = PearlTheme.spacing.sm, vertical = PearlTheme.spacing.xs),
        )
    }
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
