package br.com.maignardi.indicacoes.domain.model

import kotlinx.datetime.LocalDate

enum class PeriodFilter {
    CURRENT_MONTH,
    PREVIOUS_MONTH,
    LAST_30_DAYS,
    CUSTOM,
    ALL,
}

data class DateRange(
    val start: LocalDate,
    val end: LocalDate,
) {
    init {
        require(start <= end) { "Start date must not be after end date" }
    }
}

data class ReferralFilter(
    val period: PeriodFilter = PeriodFilter.CURRENT_MONTH,
    val customDateRange: DateRange? = null,
    val statuses: Set<ReferralStatus> = emptySet(),
    val channels: Set<ReferralChannel> = emptySet(),
    val paymentMethods: Set<PaymentMethod> = emptySet(),
) {
    val hasActiveStatusFilter: Boolean
        get() = statuses.isNotEmpty()

    val activeExtraFiltersCount: Int
        get() = channels.size + paymentMethods.size
}
