package dev.hostapp.mobile.feature.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import dev.hostapp.mobile.core.ui.components.PearlForm
import dev.hostapp.mobile.core.ui.components.PearlFormScope
import dev.hostapp.mobile.core.ui.components.PearlSnackbarHost
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/** Общий каркас экранов входа: фон темы, прокрутка, отступы под системные панели и клавиатуру, снэкбар. */
@Composable
fun AuthScaffold(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    content: @Composable PearlFormScope.() -> Unit,
) = AuthScaffold(title, subtitle?.let(::AnnotatedString), modifier, snackbarHostState, content)

@Composable
fun AuthScaffold(
    title: String,
    subtitle: AnnotatedString?,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    content: @Composable PearlFormScope.() -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { PearlSnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PearlTheme.spacing.screenHorizontal)
                .padding(top = PearlTheme.spacing.xxxl, bottom = PearlTheme.spacing.xxl),
            // Заголовок и подзаголовок: 8 dp между ними, 24 dp до формы (см. PearlForm — ритм формы).
            verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(PearlTheme.spacing.lg))
            PearlForm { content() }
        }
    }
}
