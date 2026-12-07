package dev.hostapp.mobile.feature.auth.ui

import dev.hostapp.mobile.feature.auth.ui.login.minuteWord
import dev.hostapp.mobile.feature.auth.ui.login.rateLimitAnnouncement
import org.junit.Assert.assertEquals
import org.junit.Test

/** Объявление для TalkBack меняется раз в минуту: секунды внутри одной минуты дают один и тот же текст. */
class RateLimitAnnouncementTest {

    @Test fun `секунды внутри одной минуты дают одно объявление`() {
        val texts = (841..900).map { rateLimitAnnouncement(it) }.toSet()
        assertEquals(1, texts.size)
        assertEquals("Слишком много попыток. Повторить можно через 15 минут", texts.single())
    }

    @Test fun `на границе минуты текст меняется`() {
        assertEquals("Слишком много попыток. Повторить можно через 14 минут", rateLimitAnnouncement(840))
        assertEquals("Слишком много попыток. Повторить можно через 1 минуту", rateLimitAnnouncement(60))
        assertEquals("Слишком много попыток. Повторить можно через 1 минуту", rateLimitAnnouncement(1))
    }

    @Test fun `склонение слова минута`() {
        assertEquals("минуту", minuteWord(1))
        assertEquals("минуты", minuteWord(2))
        assertEquals("минуты", minuteWord(4))
        assertEquals("минут", minuteWord(5))
        assertEquals("минут", minuteWord(11))
        assertEquals("минут", minuteWord(14))
        assertEquals("минута".let { "минуту" }, minuteWord(21))
        assertEquals("минуты", minuteWord(22))
        assertEquals("минут", minuteWord(15))
    }
}
