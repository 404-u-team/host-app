package dev.hostapp.mobile.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsLongOsNames
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsSummary
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsBreakdownCard
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsEmpty
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsErrorState
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsHero
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsNote
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsPermission
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsSectionHeader
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsSkeleton
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsTiles
import dev.hostapp.mobile.feature.analytics.ui.toPrioritySection
import dev.hostapp.mobile.feature.analytics.ui.toReferenceSection
import dev.hostapp.mobile.feature.analytics.ui.toStatusSection
import org.junit.Test

class AnalyticsComponentsScreenshotTest : ScreenshotTestBase() {

    private val summary = sampleAnalyticsSummary()

    @Test
    fun heroAndTiles() = shot("analytics-hero-tiles") {
        Frame {
            AnalyticsHero(total = summary.total)
            Spacer(Modifier.height(8.dp))
            AnalyticsTiles(summary = summary)
        }
    }

    @Test
    fun breakdown() = shot("analytics-breakdown") {
        Frame {
            AnalyticsSectionHeader(title = "По статусу", total = summary.total)
            Spacer(Modifier.height(8.dp))
            AnalyticsBreakdownCard(
                title = "По статусу",
                total = summary.total,
                rows = summary.toStatusSection().rows,
            )
            Spacer(Modifier.height(24.dp))
            AnalyticsSectionHeader(title = "По операционной системе", total = summary.total)
            Spacer(Modifier.height(8.dp))
            AnalyticsBreakdownCard(
                title = "По операционной системе",
                total = summary.total,
                rows = summary.toReferenceSection(sampleAnalyticsLongOsNames()).rows,
            )
            Spacer(Modifier.height(24.dp))
            AnalyticsSectionHeader(title = "По приоритету", total = summary.total)
            Spacer(Modifier.height(8.dp))
            AnalyticsBreakdownCard(
                title = "По приоритету",
                total = summary.total,
                rows = summary.toPrioritySection().rows,
            )
            Spacer(Modifier.height(16.dp))
            AnalyticsNote()
        }
    }

    @Test
    fun permission() = shot("analytics-permission") {
        Background {
            AnalyticsPermission(onOpenRequests = {})
        }
    }

    @Test
    fun empty() = shot("analytics-empty") {
        Background {
            AnalyticsEmpty()
        }
    }

    @Test
    fun error() = shot("analytics-error") {
        Background {
            AnalyticsErrorState(
                text = "Проверьте соединение и попробуйте ещё раз. " +
                    "Цифры, которые вы уже видели, останутся на экране.",
                onRetry = {},
            )
        }
    }

    @Test
    fun skeleton() = shot("analytics-skeleton") {
        Frame {
            AnalyticsSkeleton()
        }
    }

    @Test
    fun tilesAtFontScale200() = shot("analytics-tiles-fs200") {
        val density = LocalDensity.current.density
        CompositionLocalProvider(LocalDensity provides Density(density = density, fontScale = 2f)) {
            Frame {
                AnalyticsTiles(summary = summary)
            }
        }
    }

    @Composable
    private fun Frame(content: @Composable ColumnScope.() -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            content = content,
        )
    }

    @Composable
    private fun Background(content: @Composable () -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            content()
        }
    }
}
