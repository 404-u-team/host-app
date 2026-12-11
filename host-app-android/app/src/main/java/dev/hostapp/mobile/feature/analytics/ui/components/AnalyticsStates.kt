package dev.hostapp.mobile.feature.analytics.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.list.PearlEmptyState
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.components.list.PearlSkeletonLine
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

private const val PERMISSION_TITLE = "Недостаточно прав"
private const val PERMISSION_BODY =
    "Сводка по всем заявкам доступна администратору. Свои заявки смотрите во вкладке «Заявки»."
private const val EMPTY_TITLE = "Пока нечего считать"
private const val EMPTY_BODY =
    "Когда появятся первые заявки, здесь будет сводка: сколько их всего, что в работе и сколько CPU просят в среднем."
private const val ERROR_TITLE = "Не удалось загрузить сводку"
private const val RETRY = "Повторить"

/** 403: сводка недоступна роли. Повторять запрос бессмысленно — ведём в «Заявки». */
@Composable
fun AnalyticsPermission(onOpenRequests: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 24.dp),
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
                imageVector = PearlIcons.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = PERMISSION_TITLE,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = PERMISSION_BODY,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(22.dp))
        PearlPrimaryButton(
            text = "К заявкам",
            onClick = onOpenRequests,
            modifier = Modifier.widthIn(max = 200.dp),
        )
    }
}

/** `total = 0`: пустое состояние без кнопки «Создать заявку» — аналитика read-only. */
@Composable
fun AnalyticsEmpty(modifier: Modifier = Modifier) {
    PearlEmptyState(
        title = EMPTY_TITLE,
        text = EMPTY_BODY,
        modifier = modifier,
    )
}

/** Первая загрузка не удалась: тексты и «Повторить», старые данные не стираются. */
@Composable
fun AnalyticsErrorState(text: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    PearlErrorState(
        banner = ErrorBanner(title = ERROR_TITLE, text = text),
        onRetry = onRetry,
        retryLabel = RETRY,
        modifier = modifier,
    )
}

/**
 * Скелетон первой загрузки: та же сетка, что у данных, — герой 128, четыре плитки
 * по 76 и карточка с четырьмя строками. Шиммер берём у [PearlSkeletonLine].
 */
@Composable
fun AnalyticsSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "Загрузка сводки" },
    ) {
        HeroSkeleton()
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TileSkeleton(Modifier.weight(1f).fillMaxHeight())
            TileSkeleton(Modifier.weight(1f).fillMaxHeight())
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TileSkeleton(Modifier.weight(1f).fillMaxHeight())
            TileSkeleton(Modifier.weight(1f).fillMaxHeight())
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            PearlSkeletonLine(Modifier.width(96.dp), 10.dp)
            Spacer(Modifier.weight(1f))
            PearlSkeletonLine(Modifier.width(58.dp), 10.dp)
        }
        Spacer(Modifier.height(8.dp))
        BreakdownSkeleton()
    }
}

@Composable
private fun HeroSkeleton() {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 128.dp),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PearlSkeletonLine(Modifier.width(70.dp), 10.dp)
            PearlSkeletonLine(Modifier.width(110.dp), 40.dp)
            PearlSkeletonLine(Modifier.width(190.dp), 8.dp)
        }
    }
}

@Composable
private fun TileSkeleton(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 76.dp),
        shape = PearlShape.field,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PearlSkeletonLine(Modifier.width(58.dp), 10.dp)
            PearlSkeletonLine(Modifier.width(46.dp), 22.dp)
            PearlSkeletonLine(Modifier.width(54.dp), 8.dp)
        }
    }
}

@Composable
private fun BreakdownSkeleton() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            repeat(4) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        PearlSkeletonLine(Modifier.fillMaxWidth(0.38f), 10.dp)
                        Spacer(Modifier.weight(1f))
                        PearlSkeletonLine(Modifier.width(40.dp), 10.dp)
                    }
                    PearlSkeletonLine(Modifier.fillMaxWidth(), 3.dp)
                }
            }
        }
    }
}
