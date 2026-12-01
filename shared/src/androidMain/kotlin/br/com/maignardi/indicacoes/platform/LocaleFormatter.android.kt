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

    override fun formatCurrency(amountCents: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
            currency = Currency.getInstance("BRL")
        }
        return formatter.format(BigDecimal.valueOf(amountCents, 2))
    }

    override fun formatGroupHeaderDate(
        date: LocalDate,
        isToday: Boolean,
        isYesterday: Boolean,
    ): String {
        val locale = Locale.getDefault()
        val calendar = Calendar.getInstance().apply {
            clear()
            set(date.year, date.month.number - 1, 1)
        }
        val monthName = SimpleDateFormat("MMMM", locale)
            .format(calendar.time)
            .uppercase(locale)

        val prefix = if (isToday) {
            if (locale.language.equals("pt", ignoreCase = true)) "HOJE, " else "TODAY, "
        } else {
            ""
        }
        return "$prefix${date.day} $monthName ${date.year}"
    }

    override fun formatDateTime(instant: Instant, timeZone: TimeZone): String {
        val formatter = DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT,
            Locale.getDefault(),
        )
        formatter.timeZone = java.util.TimeZone.getTimeZone(timeZone.id)
        return formatter.format(Date(instant.toEpochMilliseconds()))
    }
}

actual fun createLocaleFormatter(): LocaleFormatter = AndroidLocaleFormatter()
