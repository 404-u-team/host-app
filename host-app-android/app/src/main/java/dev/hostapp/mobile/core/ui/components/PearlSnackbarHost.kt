package dev.hostapp.mobile.core.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Снэкбар темы Pearl: радиус 10 dp (MaterialTheme.shapes.small). */
@Composable
fun PearlSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = state, modifier = modifier) { data ->
        Snackbar(snackbarData = data, shape = MaterialTheme.shapes.small)
    }
}
