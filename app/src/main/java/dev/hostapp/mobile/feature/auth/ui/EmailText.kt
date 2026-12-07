package dev.hostapp.mobile.feature.auth.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

private const val WORD_JOINER = '\u2060'

/** Email, который не переносится внутри адреса: между символами вставлен word-joiner (U+2060). */
fun unbreakableEmail(email: String): String = email.toCharArray().joinToString(WORD_JOINER.toString())

/**
 * Подзаголовок с email: [template] содержит `%1$s` на месте адреса. Адрес выделяется полужирным и не рвётся переносом.
 */
fun subtitleWithEmail(template: String, email: String): AnnotatedString {
    val marker = "%1\$s"
    val index = template.indexOf(marker)
    if (index < 0) return AnnotatedString(template)
    return buildAnnotatedString {
        append(template.substring(0, index))
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(unbreakableEmail(email)) }
        append(template.substring(index + marker.length))
    }
}
