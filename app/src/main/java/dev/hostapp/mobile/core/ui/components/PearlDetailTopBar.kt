package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.theme.PearlTheme

private val DetailTopBarHeight = 56.dp
private val DetailTopBarButtonTouch = 48.dp
private val DetailTopBarButtonVisual = 40.dp

/**
 * Верхний ряд детального экрана по STYLEGUIDE: кнопка «Назад» 40 dp (зона касания 48 dp),
 * по центру код или заголовок, справа необязательное действие «Ещё».
 *
 * [isCode] = true включает моноширинный стиль для кодов и идентификаторов.
 * [trailingIcon] показывается только вместе с [onTrailingClick].
 */
@Composable
fun PearlDetailTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isCode: Boolean = true,
    backContentDescription: String = "Назад",
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String = "Ещё",
    onTrailingClick: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DetailTopBarHeight),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = if (isCode) {
                PearlTheme.mono.monoLabelStrong
            } else {
                MaterialTheme.typography.titleMedium
            },
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 56.dp),
        )
        DetailTopBarIconButton(
            icon = PearlIcons.ArrowLeft,
            contentDescription = backContentDescription,
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        if (trailingIcon != null && onTrailingClick != null) {
            DetailTopBarIconButton(
                icon = trailingIcon,
                contentDescription = trailingContentDescription,
                onClick = onTrailingClick,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun DetailTopBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(DetailTopBarButtonTouch)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(DetailTopBarButtonVisual)
                .clip(CircleShape)
                .background(PearlTheme.colors.card)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
