package dev.hostapp.mobile.feature.auth.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.AnnotatedString
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.ui.components.PearlForm
import dev.hostapp.mobile.core.ui.components.PearlHaloBackground
import dev.hostapp.mobile.core.ui.components.PearlMark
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
        PearlHaloBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = PearlTheme.spacing.screenHorizontal)
                    .padding(top = PearlTheme.spacing.xl, bottom = PearlTheme.spacing.xxl),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PearlMark(size = 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(PearlTheme.spacing.xxl))
                Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                if (subtitle != null) {
                    Spacer(Modifier.height(PearlTheme.spacing.xs))
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(PearlTheme.spacing.xxl))
                PearlForm { content() }
            }
        }
    }
}
