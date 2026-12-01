package br.com.maignardi.indicacoes.platform

import kotlin.math.abs
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSLocale
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.languageCode
import platform.Foundation.timeZoneWithName

private class IosLocaleFormatter : LocaleFormatter {

    override fun formatCurrency(amountCents: Long): String {
        val formatter = NSNumberFormatter().apply {
            numberStyle = NSNumberFormatterCurrencyStyle
            currencyCode = "BRL"
            locale = NSLocale.currentLocale
        }
        val decimal = NSDecimalNumber.decimalNumberWithMantissa(
            mantissa = abs(amountCents).toULong(),
            exponent = -2,
            isNegative = amountCents < 0L,
        )
        return formatter.stringFromNumber(decimal) ?: "R$ ${amountCents / 100.0}"
    }

    override fun formatGroupHeaderDate(
        date: LocalDate,
        isToday: Boolean,
        isYesterday: Boolean,
    ): String {
        val locale = NSLocale.currentLocale
        val components = NSDateComponents().apply {
            year = date.year.toLong()
            month = date.month.number.toLong()
            day = 1L
        }
        val nsDate = NSCalendar.currentCalendar.dateFromComponents(components)
            ?: return "${date.day}/${date.month.number}/${date.year}"
        val monthName = NSDateFormatter().apply {
            this.locale = locale
            dateFormat = "MMMM"
        }.stringFromDate(nsDate).uppercase()

        val prefix = if (isToday) {
            if (locale.languageCode.equals("pt", ignoreCase = true)) "HOJE, " else "TODAY, "
        } else {
            ""
        }
        return "$prefix${date.day} $monthName ${date.year}"
    }

    override fun formatDateTime(instant: Instant, timeZone: TimeZone): String {
        val formatter = NSDateFormatter().apply {
            locale = NSLocale.currentLocale
            dateStyle = NSDateFormatterMediumStyle
            timeStyle = NSDateFormatterShortStyle
            NSTimeZone.timeZoneWithName(timeZone.id)?.let { this.timeZone = it }
        }
        val nsDate = NSDate.dateWithTimeIntervalSince1970(instant.toEpochMilliseconds() / 1000.0)
        return formatter.stringFromDate(nsDate)
    }
}

actual fun createLocaleFormatter(): LocaleFormatter = IosLocaleFormatter()
