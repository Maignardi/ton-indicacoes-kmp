package br.com.maignardi.indicacoes.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class LocaleFormatterTest {

    private val formatter = createLocaleFormatter()

    @Test
    fun formatsCurrencyInPtBrRegardlessOfDeviceLocale() {
        assertEquals("R$ 3.660,00", formatter.formatCurrency(366000L))
        assertEquals("R$ 310,00", formatter.formatCurrency(31000L))
        assertEquals("R$ 0,00", formatter.formatCurrency(0L))
    }

    @Test
    fun formatsGroupDateInUppercasePortuguese() {
        assertEquals("12 MARÇO 2026", formatter.formatGroupDate(LocalDate(2026, 3, 12)))
        assertEquals("11 MARÇO 2026", formatter.formatGroupDate(LocalDate(2026, 3, 11)))
        assertEquals("28 FEVEREIRO 2026", formatter.formatGroupDate(LocalDate(2026, 2, 28)))
    }

    @Test
    fun formatsDateTimeUsingInjectedTimeZone() {
        val formatted = formatter.formatDateTime(
            instant = Instant.parse("2026-03-12T14:42:10Z"),
            timeZone = TimeZone.of("America/Sao_Paulo"),
        )
        assertTrue(formatted.contains("12"), "Expected day 12 in '$formatted'")
        assertTrue(formatted.contains("2026"), "Expected year 2026 in '$formatted'")
        assertTrue(formatted.contains("11:42"), "Expected BRT time 11:42 in '$formatted'")
    }
}
