package br.com.maignardi.indicacoes.domain.usecase

import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralGroup
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

class GroupReferralsByDateUseCase {

    operator fun invoke(
        referrals: List<Referral>,
        referenceDate: LocalDate,
        timeZone: TimeZone,
    ): List<ReferralGroup> {
        if (referrals.isEmpty()) return emptyList()

        val yesterday = referenceDate.minus(DatePeriod(days = 1))
        return referrals
            .sortedByDescending { it.createdAt }
            .groupBy { it.createdAt.toLocalDateTime(timeZone).date }
            .entries
            .sortedByDescending { it.key }
            .map { (date, items) ->
                ReferralGroup(
                    date = date,
                    isToday = date == referenceDate,
                    isYesterday = date == yesterday,
                    items = items,
                )
            }
    }
}
