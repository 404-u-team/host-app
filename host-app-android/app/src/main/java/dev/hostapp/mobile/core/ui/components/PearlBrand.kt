package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/** Жемчужина бренда: мягкий градиент, белая обводка и блик. */
@Composable
fun PearlMark(modifier: Modifier = Modifier, size: Dp = 30.dp) {
    Canvas(modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF7E7F1),
                    Color(0xFFD6E8F4),
                    Color(0xFFE3F4E8),
                    Color(0xFFF1DDF3),
                ),
                start = Offset.Zero,
                end = Offset(this.size.width, this.size.height),
            ),
            radius = radius,
        )
        drawCircle(color = Color.White, radius = radius, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()))
        drawOval(
            color = Color.White.copy(alpha = 0.82f),
            topLeft = Offset(this.size.width * 0.22f, this.size.height * 0.16f),
            size = androidx.compose.ui.geometry.Size(this.size.width * 0.34f, this.size.height * 0.22f),
        )
    }
}

/** Аватар-капсула 40 dp с инициалами. */
@Composable
fun PearlAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    onClick: (() -> Unit)? = null,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick).semantics { contentDescription = "Профиль" }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PearlTheme.colors.navIndicator)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .then(clickModifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** Круглая иконка-кнопка 40 dp (зона касания 48 dp). */
@Composable
fun PearlIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
) {
    Box(modifier = modifier.size(40.dp)) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PearlTheme.colors.card)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .clickable(onClick = onClick)
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .border(2.dp, PearlTheme.colors.card, CircleShape),
            )
        }
    }
}

/** Верхний ряд корневого экрана: жемчужина, название, уведомления и аватар + заголовок экрана. */
@Composable
fun PearlRootTopBar(
    title: String,
    subtitle: String?,
    initials: String,
    modifier: Modifier = Modifier,
    unread: Boolean = false,
    showNotifications: Boolean = false,
    onNotificationsClick: () -> Unit = {},
    onAvatarClick: (() -> Unit)? = null,
    titleAction: (@Composable () -> Unit)? = null,
) {
    androidx.compose.foundation.layout.Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PearlMark(size = 30.dp)
            Spacer(Modifier.size(10.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.weight(1f))
            if (showNotifications) {
                PearlIconButton(
                    icon = PearlIcons.Bell,
                    contentDescription = "Уведомления",
                    onClick = onNotificationsClick,
                    badge = unread,
                )
                Spacer(Modifier.size(8.dp))
            }
            PearlAvatar(initials = initials, onClick = onAvatarClick, size = 40.dp)
        }
        Spacer(Modifier.height(2.dp))
        if (titleAction == null) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(8.dp))
                titleAction()
            }
        }
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Мягкий лавандовый ореол в верхних 320 dp корневого экрана. */
@Composable
fun PearlHaloBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PearlTheme.colors.haloStart, PearlTheme.colors.haloEnd),
                    ),
                ),
        )
        content()
    }
}

/** Инициалы в две буквы, как в макете: первая буква имени + первая буква фамилии. */
fun initialsOf(name: String, surname: String): String {
    val first = name.trim().firstOrNull()?.uppercaseChar()
    val second = surname.trim().firstOrNull()?.uppercaseChar()
    return buildString {
        if (first != null) append(first)
        if (second != null) append(second)
    }.ifEmpty { "?" }
}
