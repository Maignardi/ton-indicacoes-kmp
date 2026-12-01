package br.com.maignardi.indicacoes.platform

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

interface LocaleFormatter {
    fun formatCurrency(amountCents: Long): String
    fun formatGroupHeaderDate(date: LocalDate, isToday: Boolean, isYesterday: Boolean): String
    fun formatDateTime(instant: Instant, timeZone: TimeZone): String
}

expect fun createLocaleFormatter(): LocaleFormatter
