package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlMark
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

@Composable
fun PearlSkeletonLine(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val shift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shift",
    )
    val c = PearlTheme.colors
    val brush = Brush.linearGradient(
        colors = listOf(c.skeleton, c.skeletonHighlight, c.skeleton),
        start = Offset(shift.value - 300f, 0f),
        end = Offset(shift.value, 0f),
    )
    Box(modifier.clip(RoundedCornerShape(6.dp)).background(brush).height(height))
}

@Composable
fun PearlListSkeleton(
    rows: Int = 5,
    modifier: Modifier = Modifier,
    row: @Composable () -> Unit = { DefaultSkeletonCard() },
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = PearlTheme.spacing.xxl),
        verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.listGap),
        userScrollEnabled = false,
    ) {
        items(rows) { row() }
    }
}

/** Скелетон повторяет раскладку RequestCard: 108 dp, без тени, полосы 6 dp. */
@Composable
fun DefaultSkeletonCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .height(108.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RowWithSpacer(
                start = { PearlSkeletonLine(Modifier.width(110.dp), 12.dp) },
                end = { PearlSkeletonLine(Modifier.width(60.dp), 12.dp) },
            )
            PearlSkeletonLine(Modifier.width(240.dp), 16.dp)
            RowWithSpacer(
                start = { PearlSkeletonLine(Modifier.width(170.dp), 12.dp) },
                end = { PearlSkeletonLine(Modifier.width(60.dp), 12.dp) },
            )
            PearlSkeletonLine(Modifier.width(84.dp), 18.dp)
        }
    }
}

@Composable
private fun RowWithSpacer(
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
        start()
        Spacer(Modifier.weight(1f))
        end()
    }
}

/** Пустой список: жемчужина в кругах, заголовок, текст и необязательная кнопка. */
@Composable
fun PearlEmptyState(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(128.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(128.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            )
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)),
            )
            PearlMark(size = 52.dp)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(24.dp))
            PearlPrimaryButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.widthIn(max = 200.dp),
            )
        }
    }
}

/** Экран ошибки: круг errorContainer с cloud-off, тексты, «Повторить» и ID запроса. */
@Composable
fun PearlErrorState(
    banner: ErrorBanner,
    onRetry: () -> Unit,
    retryLabel: String,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = PearlIcons.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = banner.title ?: "Нет связи с сервером",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = banner.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(22.dp))
        PearlPrimaryButton(
            text = retryLabel,
            onClick = onRetry,
            modifier = Modifier.widthIn(max = 200.dp),
        )
        if (banner.correlationId != null) {
            Spacer(Modifier.height(18.dp))
            Text(
                text = "ID запроса ${banner.correlationId}",
                style = PearlTheme.mono.monoLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { clipboard.setText(AnnotatedString(banner.correlationId)) },
                    )
                    .padding(4.dp),
            )
        }
    }
}
