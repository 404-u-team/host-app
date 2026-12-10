package dev.hostapp.mobile.feature.auth.ui.verify

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun VerifyEmailRoute(
    onBackToLogin: () -> Unit,
    viewModel: VerifyEmailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                VerifyEmailEvent.BackToLogin -> onBackToLogin()
                is VerifyEmailEvent.ShowMessage -> snackbar.showSnackbar(event.text)
            }
        }
    }
    VerifyEmailContent(
        state = state,
        onCodeChange = viewModel::onCodeChange,
        onSubmit = viewModel::submit,
        onResend = viewModel::resend,
        onBack = {
            viewModel.onBackToLogin()
            onBackToLogin()
        },
        snackbarHostState = snackbar,
    )
}
