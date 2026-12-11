package dev.hostapp.mobile.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.components.PearlConfirmDialog
import dev.hostapp.mobile.core.ui.components.PearlDialogOverlay
import dev.hostapp.mobile.core.ui.components.PearlHaloBackground
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.components.PearlRootTopBar
import dev.hostapp.mobile.core.ui.components.initialsOf
import dev.hostapp.mobile.core.ui.label
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/** Профиль: имя, логин, роли и выход. Заявки и серверы — на соседних вкладках. */
@Composable
fun MainPlaceholderContent(
    user: UserProfile,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    initialDialogVisible: Boolean = false,
    /** Скриншоты: рисовать диалог в том же окне (суррогат), а не отдельным окном. */
    dialogAsOverlay: Boolean = false,
    /** Внутри MainTabs верхний ряд уже нарисован снаружи. */
    showHeader: Boolean = true,
) {
    var dialogVisible by rememberSaveable { mutableStateOf(initialDialogVisible) }
    val content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .then(if (showHeader) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = PearlTheme.spacing.screenHorizontal),
        ) {
            if (showHeader) {
                PearlRootTopBar(
                    title = "Профиль",
                    subtitle = "Аккаунт и доступ",
                    initials = initialsOf(user.name, user.surname),
                )
            }
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PearlTheme.colors.navIndicator),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initialsOf(user.name, user.surname),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Column(Modifier.padding(start = 14.dp)) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = user.login,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "АККАУНТ",
                style = PearlTheme.mono.overline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PearlShape.card,
                color = PearlTheme.colors.card,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProfileValue(stringResource(R.string.main_login_label), user.login)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    ProfileValue(
                        label = stringResource(R.string.main_role_label),
                        value = user.roles.sortedBy { it.ordinal }.joinToString { it.label() },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            PearlOutlineButton(
                text = stringResource(R.string.main_logout),
                onClick = { dialogVisible = true },
                danger = true,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showHeader) {
        PearlHaloBackground(modifier = modifier.fillMaxSize(), content = content)
    } else {
        Box(modifier = modifier.fillMaxSize(), content = content)
    }
    if (dialogVisible) {
        val onConfirm = {
            dialogVisible = false
            onLogout()
        }
        val onDismiss = { dialogVisible = false }
        if (dialogAsOverlay) {
            PearlDialogOverlay(
                title = stringResource(R.string.logout_dialog_title),
                text = stringResource(R.string.logout_dialog_text),
                confirmLabel = stringResource(R.string.logout_dialog_confirm),
                dismissLabel = stringResource(R.string.logout_dialog_dismiss),
                onConfirm = onConfirm,
                onDismiss = onDismiss,
            )
        } else {
            PearlConfirmDialog(
                title = stringResource(R.string.logout_dialog_title),
                text = stringResource(R.string.logout_dialog_text),
                confirmLabel = stringResource(R.string.logout_dialog_confirm),
                dismissLabel = stringResource(R.string.logout_dialog_dismiss),
                onConfirm = onConfirm,
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun ProfileValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
