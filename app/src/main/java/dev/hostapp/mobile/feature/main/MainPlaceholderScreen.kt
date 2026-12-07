package dev.hostapp.mobile.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.components.PearlConfirmDialog
import dev.hostapp.mobile.core.ui.components.PearlDialogOverlay
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.label
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/** Временный главный экран этапа 1: профиль и выход. Заявки и серверы появятся на этапах 2 и 3. */
@Composable
fun MainPlaceholderContent(
    user: UserProfile,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    initialDialogVisible: Boolean = false,
    /** Скриншоты: рисовать диалог в том же окне (суррогат), а не отдельным окном. */
    dialogAsOverlay: Boolean = false,
) {
    var dialogVisible by rememberSaveable { mutableStateOf(initialDialogVisible) }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = PearlTheme.spacing.screenHorizontal)
                .padding(top = PearlTheme.spacing.xxxl, bottom = PearlTheme.spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.md),
        ) {
            Text(user.fullName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            LabeledValue(stringResource(R.string.main_login_label), user.login)
            LabeledValue(stringResource(R.string.main_role_label), user.roles.sortedBy { it.ordinal }.joinToString { it.label() })
            Text(
                stringResource(R.string.main_stage_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PearlOutlineButton(text = stringResource(R.string.main_logout), onClick = { dialogVisible = true })
        }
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
private fun LabeledValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
