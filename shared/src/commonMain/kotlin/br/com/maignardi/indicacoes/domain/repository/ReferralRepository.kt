package br.com.maignardi.indicacoes.domain.repository

import br.com.maignardi.indicacoes.domain.model.Referral

interface ReferralRepository {
    suspend fun getReferrals(forceRefresh: Boolean = false): Result<List<Referral>>
    suspend fun getReferralById(id: String): Result<Referral?>
}
