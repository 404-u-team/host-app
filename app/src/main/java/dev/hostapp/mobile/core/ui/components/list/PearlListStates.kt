package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.error.ErrorBanner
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
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shift",
    )
    val c = PearlTheme.colors
    val brush = Brush.linearGradient(
        colors = listOf(c.skeleton, c.skeletonHighlight, c.skeleton),
        start = Offset(shift.value - 300f, 0f),
        end = Offset(shift.value, 0f),
    )
    Box(modifier.clip(RoundedCornerShape(8.dp)).background(brush).height(height))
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

@Composable
fun DefaultSkeletonCard(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(PearlTheme.colors.card)
            .padding(PearlTheme.spacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
    ) {
        PearlSkeletonLine(Modifier.fillMaxWidth(0.45f), 14.dp)
        PearlSkeletonLine(Modifier.fillMaxWidth(0.8f), 18.dp)
        PearlSkeletonLine(Modifier.fillMaxWidth(0.6f), 14.dp)
    }
}

@Composable
fun PearlEmptyState(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(PearlTheme.spacing.xxl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = PearlTheme.spacing.sm),
        )
    }
}

@Composable
fun PearlErrorState(
    banner: ErrorBanner,
    onRetry: () -> Unit,
    retryLabel: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(PearlTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PearlErrorBanner(banner = banner, modifier = Modifier.fillMaxWidth())
        PearlOutlineButton(
            text = retryLabel,
            onClick = onRetry,
            modifier = Modifier.padding(top = PearlTheme.spacing.lg).fillMaxWidth(),
        )
    }
}
