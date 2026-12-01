package br.com.maignardi.indicacoes.domain.usecase

import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary

class CalculateReferralSummaryUseCase {

    operator fun invoke(referrals: List<Referral>): ReferralSummary {
        val valid = referrals.filter { it.status == ReferralStatus.VALID }
        return ReferralSummary(
            validCount = valid.size,
            validTotalCents = valid.sumOf { it.amountCents },
        )
    }
}
