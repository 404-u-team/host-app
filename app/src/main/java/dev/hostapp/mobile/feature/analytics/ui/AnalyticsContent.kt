package dev.hostapp.mobile.feature.analytics.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsBreakdownCard
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsEmpty
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsErrorState
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsHero
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsNote
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsPermission
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsSectionHeader
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsSkeleton
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsTiles
import kotlinx.coroutines.delay

/**
 * Содержимое вкладки «Аналитика» — stateless: всё состояние приходит сверху.
 *
 * Порядок и отступы — STYLEGUIDE §9.2: герой, четыре плитки, три разбивки и сноска.
 * Данные никогда не подменяются локальными вычислениями из списка заявок:
 * пагинация и архив дали бы неверные числа.
 *
 * @param state состояние экрана (данные, загрузка, 403, ошибка)
 * @param onRefresh ручное обновление, данные на экране не стираются
 * @param onRetry повтор первой загрузки
 * @param onOpenRequests переход на вкладку «Заявки» из экрана 403
 */
@Composable
fun AnalyticsContent(
    state: AnalyticsUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenRequests: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.mode) {
        AnalyticsMode.LOADING -> {
            // Скелетон появляется только если запрос идёт дольше 300 мс:
            // быстрый ответ не должен мигать серыми костями.
            var showSkeleton by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(FIRST_LOAD_DELAY_MS)
                showSkeleton = true
            }
            Box(modifier = modifier.fillMaxSize()) {
                if (showSkeleton) {
                    AnalyticsSkeleton(
                        modifier = Modifier
                            .padding(horizontal = PearlTheme.spacing.screenHorizontal)
                            .padding(top = 12.dp),
                    )
                }
            }
        }

        AnalyticsMode.ERROR -> AnalyticsErrorState(
            text = state.firstLoadError?.text ?: "Проверьте соединение и попробуйте ещё раз.",
            onRetry = onRetry,
            modifier = modifier,
        )

        AnalyticsMode.FORBIDDEN -> AnalyticsPermission(
            onOpenRequests = onOpenRequests,
            modifier = modifier,
        )

        AnalyticsMode.EMPTY -> AnalyticsEmpty(modifier = modifier)

        AnalyticsMode.CONTENT -> {
            val summary = state.summary ?: return
            val status = summary.toStatusSection()
            val reference = summary.toReferenceSection(state.referenceNames)
            val priority = summary.toPrioritySection()
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = PearlTheme.spacing.screenHorizontal,
                    end = PearlTheme.spacing.screenHorizontal,
                    top = 12.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                item {
                    AnalyticsHero(total = summary.total)
                    Spacer(Modifier.height(8.dp))
                }
                item {
                    AnalyticsTiles(summary = summary)
                    Spacer(Modifier.height(16.dp))
                }
                breakdownSection(status, summary.total)
                item { Spacer(Modifier.height(24.dp)) }
                breakdownSection(reference, summary.total)
                item { Spacer(Modifier.height(24.dp)) }
                breakdownSection(priority, summary.total)
                item {
                    Spacer(Modifier.height(16.dp))
                    AnalyticsNote()
                }
            }
        }
    }
}

/** Секция разбивки: подпись, карточка и 24 dp до следующей. */
private fun androidx.compose.foundation.lazy.LazyListScope.breakdownSection(
    section: AnalyticsSectionData,
    total: Long,
) {
    item(key = "header-${section.title}") {
        AnalyticsSectionHeader(title = section.title, total = total)
        Spacer(Modifier.height(8.dp))
    }
    item(key = "card-${section.title}") {
        AnalyticsBreakdownCard(
            title = section.title,
            total = total,
            rows = section.rows,
        )
    }
}

private const val FIRST_LOAD_DELAY_MS = 300L
