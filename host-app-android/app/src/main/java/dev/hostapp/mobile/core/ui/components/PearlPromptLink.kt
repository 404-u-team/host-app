package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Строка-подсказка со ссылкой, выровненная по левому краю контента (без отступа TextButton).
 * [prompt] — обычный текст (onSurfaceVariant), [link] — ссылка (primary), нажимается только она.
 * Влезает — одна строка, иначе перенос; при переносе ссылка остаётся у левого края. Цель нажатия не меньше 48 dp.
 */
@Composable
fun PearlPromptLink(
    link: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    prompt: String? = null,
    enabled: Boolean = true,
) {
    val spacing = PearlTheme.spacing
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalArrangement = Arrangement.Center,
    ) {
        if (prompt != null) {
            Box(Modifier.heightIn(min = spacing.touchTarget), contentAlignment = Alignment.CenterStart) {
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            modifier = Modifier
                .heightIn(min = spacing.touchTarget)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(vertical = spacing.sm),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = link,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                textAlign = TextAlign.Start,
            )
        }
    }
}
