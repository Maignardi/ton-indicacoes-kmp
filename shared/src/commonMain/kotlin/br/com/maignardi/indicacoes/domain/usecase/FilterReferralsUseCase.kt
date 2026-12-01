package br.com.maignardi.indicacoes.domain.usecase

import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class FilterReferralsUseCase {

    operator fun invoke(
        referrals: List<Referral>,
        filter: ReferralFilter,
        referenceDate: LocalDate,
        timeZone: TimeZone,
    ): List<Referral> {
        if (referrals.isEmpty()) return emptyList()

        val dateRange = dateRangeFor(
            period = filter.period,
            customDateRange = filter.customDateRange,
            referenceDate = referenceDate,
        )

        return referrals.filter { referral ->
            val matchesStatus = filter.statuses.isEmpty() || referral.status in filter.statuses
            val matchesChannel = filter.channels.isEmpty() || referral.channel in filter.channels
            val matchesPayment = filter.paymentMethods.isEmpty() || referral.paymentMethod in filter.paymentMethods
            val matchesDate = dateRange == null ||
                referral.createdAt.toLocalDateTime(timeZone).date in dateRange

            matchesStatus && matchesChannel && matchesPayment && matchesDate
        }
    }

    private fun dateRangeFor(
        period: PeriodFilter,
        customDateRange: DateRange?,
        referenceDate: LocalDate,
    ): ClosedRange<LocalDate>? {
        val firstOfCurrentMonth = LocalDate(referenceDate.year, referenceDate.month, 1)
        return when (period) {
            PeriodFilter.CURRENT_MONTH -> {
                val lastOfCurrentMonth = firstOfCurrentMonth
                    .plus(DatePeriod(months = 1))
                    .minus(DatePeriod(days = 1))
                firstOfCurrentMonth..lastOfCurrentMonth
            }

            PeriodFilter.PREVIOUS_MONTH -> {
                val firstOfPreviousMonth = firstOfCurrentMonth.minus(DatePeriod(months = 1))
                val lastOfPreviousMonth = firstOfCurrentMonth.minus(DatePeriod(days = 1))
                firstOfPreviousMonth..lastOfPreviousMonth
            }

            PeriodFilter.LAST_30_DAYS -> {
                referenceDate.minus(DatePeriod(days = 29))..referenceDate
            }

            PeriodFilter.CUSTOM -> customDateRange?.let { it.start..it.end }
            PeriodFilter.ALL -> null
        }
    }
}
