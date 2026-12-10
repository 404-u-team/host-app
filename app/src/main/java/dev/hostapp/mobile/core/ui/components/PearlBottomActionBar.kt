package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Нижняя панель действий детального экрана: фон `card`, верхняя граница `outlineVariant`,
 * вторичная кнопка слева и главная справа. Вторичная может быть опасной ([secondaryDanger]).
 *
 * [navigationBarPadding] добавляет отступ под системную навигацию. Отключите его, если панель
 * уже лежит внутри `Scaffold`, который сам обрабатывает WindowInsets.
 */
@Composable
fun PearlBottomActionBar(
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    primaryEnabled: Boolean = true,
    primaryLoading: Boolean = false,
    primaryLoadingText: String = "Сохраняем…",
    secondaryEnabled: Boolean = true,
    secondaryDanger: Boolean = false,
    navigationBarPadding: Boolean = true,
) {
    val spacing = PearlTheme.spacing
    Surface(modifier = modifier.fillMaxWidth(), color = PearlTheme.colors.card) {
        Column(
            modifier = if (navigationBarPadding) {
                Modifier.navigationBarsPadding()
            } else {
                Modifier
            },
        ) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg, vertical = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (secondaryLabel != null && onSecondaryClick != null) {
                    PearlOutlineButton(
                        text = secondaryLabel,
                        onClick = onSecondaryClick,
                        modifier = Modifier.weight(1f),
                        enabled = secondaryEnabled && !primaryLoading,
                        danger = secondaryDanger,
                    )
                }
                PearlPrimaryButton(
                    text = primaryLabel,
                    onClick = onPrimaryClick,
                    modifier = Modifier.weight(1f),
                    enabled = primaryEnabled,
                    loading = primaryLoading,
                    loadingText = primaryLoadingText,
                )
            }
        }
    }
}
