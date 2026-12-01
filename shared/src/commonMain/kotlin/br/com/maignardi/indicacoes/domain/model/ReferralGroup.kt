package br.com.maignardi.indicacoes.domain.model

import kotlinx.datetime.LocalDate

data class ReferralGroup(
    val date: LocalDate,
    val isToday: Boolean,
    val isYesterday: Boolean,
    val items: List<Referral>,
)

data class ReferralSummary(
    val validCount: Int,
    val validTotalCents: Long,
)
