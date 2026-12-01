package br.com.maignardi.indicacoes.platform

import java.math.BigDecimal
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Currency
import java.util.Date
import java.util.Locale
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number

private class AndroidLocaleFormatter : LocaleFormatter {

    private val ptBrLocale: Locale = Locale.forLanguageTag("pt-BR")

    override fun formatCurrency(amountCents: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(ptBrLocale).apply {
            currency = Currency.getInstance("BRL")
        }
        return formatter.format(BigDecimal.valueOf(amountCents, 2))
            .replace('\u00A0', ' ')
    }

    override fun formatGroupDate(date: LocalDate): String {
        val calendar = Calendar.getInstance().apply {
            clear()
            set(date.year, date.month.number - 1, 15)
        }
        val monthName = SimpleDateFormat("MMMM", ptBrLocale)
            .format(calendar.time)
            .uppercase(ptBrLocale)

        return "${date.day} $monthName ${date.year}"
    }

    override fun formatDateTime(instant: Instant, timeZone: TimeZone): String {
        val formatter = DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT,
            ptBrLocale,
        )
        formatter.timeZone = java.util.TimeZone.getTimeZone(timeZone.id)
        return formatter.format(Date(instant.toEpochMilliseconds()))
    }
}

actual fun createLocaleFormatter(): LocaleFormatter = AndroidLocaleFormatter()
