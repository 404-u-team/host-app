// Сгенерировано из tokens.json (source/gen_tokens.py). Не править вручную: меняйте токены.
package dev.hostapp.mobile.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Тема Pearl («Жемчужница»). Dynamic color намеренно не используется: бренд должен
 * выглядеть одинаково на всех устройствах. Не подключайте dynamicLightColorScheme().
 */
@Composable
fun PearlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PearlDarkColorScheme else PearlLightColorScheme
    val extended = if (darkTheme) PearlDarkExtended else PearlLightExtended
    CompositionLocalProvider(
        LocalPearlColors provides extended,
        LocalPearlSpacing provides PearlSpacing(),
        LocalPearlElevation provides PearlElevation(),
        LocalPearlMono provides PearlMono,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PearlTypography,
            shapes = PearlShapes,
            content = content,
        )
    }
}

/** Доступ к расширенным токенам: PearlTheme.colors.statusNew, PearlTheme.spacing.lg, PearlTheme.mono.monoBody. */
object PearlTheme {
    val colors: PearlExtendedColors
        @Composable @ReadOnlyComposable get() = LocalPearlColors.current
    val spacing: PearlSpacing
        @Composable @ReadOnlyComposable get() = LocalPearlSpacing.current
    val elevation: PearlElevation
        @Composable @ReadOnlyComposable get() = LocalPearlElevation.current
    val mono: PearlMonoTypography
        @Composable @ReadOnlyComposable get() = LocalPearlMono.current
}
