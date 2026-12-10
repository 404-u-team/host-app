package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Общий каркас формы: элементы идут сверху вниз с ритмом отступов из токенов.
 *
 * Ритм (spacing из tokens.json):
 * - между полями 16 dp от рамки до рамки (`fieldGap`, с учётом верхнего отступа OutlinedTextField ~8 dp);
 * - если под полем подсказка или ошибка, до следующего элемента 8 dp (`sm`) (отступ внутри поля, см. PearlTextField);
 * - перед главной кнопкой 24 dp (`xxl`, «spacing.l» у Дизайнера);
 * - между кнопками 16 dp (`lg`);
 * - до текстовой ссылки 16 dp (`lg`).
 */
@Composable
fun PearlForm(
    modifier: Modifier = Modifier,
    content: @Composable PearlFormScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        PearlFormScope(this).content()
    }
}

/** Промежуток перед элементом формы. */
enum class FormGap { None, Fields, AfterHint, BeforePrimary, BetweenButtons, BeforeLink }

class PearlFormScope internal constructor(private val column: ColumnScope) : ColumnScope by column {

    @Composable
    private fun gap(gap: FormGap) {
        val s = PearlTheme.spacing
        val height = when (gap) {
            FormGap.None -> s.none
            FormGap.Fields -> s.fieldGap
            FormGap.AfterHint -> s.sm
            FormGap.BeforePrimary -> s.xxl
            FormGap.BetweenButtons -> s.lg
            FormGap.BeforeLink -> s.lg
        }
        if (height > s.none) Spacer(Modifier.height(height))
    }

    /** Элемент формы с промежутком [gap] перед ним. Первый элемент обычно с [FormGap.None]. */
    @Composable
    fun item(gap: FormGap = FormGap.Fields, content: @Composable () -> Unit) {
        gap(gap)
        content()
    }
}
