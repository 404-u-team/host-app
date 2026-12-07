package dev.hostapp.mobile.feature.auth.ui

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailTextTest {
    private val wj = "\u2060"

    @Test fun `между символами email вставлен word-joiner`() {
        assertEquals("a${wj}@${wj}b${wj}.${wj}c", unbreakableEmail("a@b.c"))
    }

    @Test fun `адрес в подзаголовке полужирный и неразрывный, остальной текст обычный`() {
        val result = subtitleWithEmail("Мы отправили код на %1\$s. Введите 6 цифр из письма.", "ivan@example.com")
        assertFalse(result.text.contains("%1\$s"))
        assertTrue(result.text.startsWith("Мы отправили код на i${wj}v"))
        val bold = result.spanStyles.filter { it.item.fontWeight == FontWeight.SemiBold }
        assertEquals(1, bold.size)
        assertEquals(unbreakableEmail("ivan@example.com"), result.text.substring(bold[0].start, bold[0].end))
    }
}
