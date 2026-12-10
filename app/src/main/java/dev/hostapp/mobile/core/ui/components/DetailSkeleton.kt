package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.list.PearlSkeletonLine
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Скелетон детального экрана: верхний ряд с «Назад» и кодом, заголовок, чипы статуса,
 * плитки конфигурации и две секции-карточки. Использует существующий [PearlSkeletonLine],
 * поэтому шиммер и его поведение совпадают со списками.
 */
@Composable
fun PearlDetailSkeleton(modifier: Modifier = Modifier) {
    val spacing = PearlTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenHorizontal),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PearlSkeletonLine(Modifier.size(40.dp), 40.dp)
            Spacer(Modifier.weight(1f))
            PearlSkeletonLine(Modifier.width(120.dp), 14.dp)
            Spacer(Modifier.weight(1f))
            PearlSkeletonLine(Modifier.size(40.dp), 40.dp)
        }
        Spacer(Modifier.height(spacing.lg))
        PearlSkeletonLine(Modifier.fillMaxWidth(0.72f), 26.dp)
        Spacer(Modifier.height(spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            PearlSkeletonLine(Modifier.width(82.dp), 24.dp)
            PearlSkeletonLine(Modifier.width(70.dp), 24.dp)
            PearlSkeletonLine(Modifier.width(96.dp), 24.dp)
        }
        Spacer(Modifier.height(spacing.xxl))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            repeat(3) {
                PearlSkeletonLine(Modifier.weight(1f).height(70.dp), 70.dp)
            }
        }
        Spacer(Modifier.height(spacing.lg))
        DetailSkeletonSection(lines = 4)
        Spacer(Modifier.height(spacing.lg))
        DetailSkeletonSection(lines = 3)
    }
}

@Composable
private fun DetailSkeletonSection(lines: Int) {
    val spacing = PearlTheme.spacing
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            PearlSkeletonLine(Modifier.width(88.dp), 12.dp)
            repeat(lines) { index ->
                PearlSkeletonLine(
                    modifier = if (index == 0) {
                        Modifier.fillMaxWidth(0.66f)
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    height = 14.dp,
                )
            }
        }
    }
}
